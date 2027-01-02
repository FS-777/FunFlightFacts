package funflightfacts.controller;

import com.google.gson.Gson;
import funflightfacts.Main;
import funflightfacts.model.ComboInfo;
import funflightfacts.model.Summary;
import io.javalin.Javalin;
import io.javalin.http.Context;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Objects;
import java.util.Properties;

import static java.time.temporal.ChronoUnit.SECONDS;

public class Controller {
    private  Properties config;
    private Javalin app;
    private final HttpClient client = HttpClient.newHttpClient();
    private Gson gson;

    public Controller() {
        try {
            initializeProperties();
        } catch (IOException e){
            e.printStackTrace();
        }

        gson = new Gson();

        app = Javalin.create(config -> {
            config.routes.get("/", ctx -> ctx.result("Hello World"));
            config.routes.get("/somethingFlights", this::getSomethingFlight);
            config.routes.get("/search", this::getSearchedWikipediaArticle);
            config.routes.get("/flightInfo", this::getDestinationAndAircraftInfo);
        }).start(5000);
    }

    private void getSomethingFlight(Context ctx) throws IOException, InterruptedException {
        ctx.html("HELLO FLIGHT CHECKER");

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://fr24api.flightradar24.com/api/live/flight-positions/full?bounds=50.682%2C46.218%2C14.422%2C22.243"))
                .header("Accept", "application/json")
                .header("Accept-Version", "v1")
                .header("Authorization", "Bearer "+ config.getProperty("flightradar24.api.key"))
                .GET()
                .timeout(Duration.of(10, SECONDS))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        ctx.status(response.statusCode()).contentType("application/json").result(response.body());
    }

    /**
     * Calls getWikiPediaSummary and presents the result as a summary (Title and Extract).
     * Probably won't need.
     * @param ctx
     * @throws IOException
     * @throws InterruptedException
     */
    private void getSearchedWikipediaArticle(Context ctx) throws IOException, InterruptedException {
        String query = ctx.queryParam("article");

        Summary summary = getWikipediaSummary(ctx, query);
        if (summary != null) {
            ctx.contentType("application/json").result(gson.toJson(summary));
        }
    }

    /**
     * Calls Wikipedia for a summary of an article.
     * Uses Summary-class, which only has title and extract.
     * @param ctx
     * @param query Article name
     * @return Returns JSON-object with Summary attributes, or null.
     * @throws IOException
     * @throws InterruptedException
     */
    private Summary getWikipediaSummary(Context ctx, String query) throws IOException, InterruptedException {
        if (query == null || query.isBlank()) {
            ctx.status(400).result("parameter is missing");
            return null;
        }

        String url = "https://en.wikipedia.org/api/rest_v1/page/summary/"
                + URLEncoder.encode(query, StandardCharsets.UTF_8);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Accept", "application/json")
                .setHeader("User-Agent", "funflightfacts/1.0 (benjamin.torsson@gmail.com)")
                .timeout(Duration.of(10, SECONDS))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        ctx.status(response.statusCode()).contentType("application/json").result(response.body());

        if (response.statusCode() != 200){
            ctx.status(500).result("From Wikipedia: " + response.statusCode()+ "\nProbably nonexistent article");
            return null;
        }

        return gson.fromJson(response.body(), Summary.class);
    }

    /**
     * Calls getWikiPediaSummary for aircraft and destination.
     * Sets context to a JSON-object with ComboInfo-class.
     * @param ctx
     * @throws IOException
     * @throws InterruptedException
     */
    private void getDestinationAndAircraftInfo(Context ctx) throws IOException, InterruptedException{
        Summary aircraft = getWikipediaSummary(ctx, ctx.queryParam("aircraft"));
        if (aircraft == null) return;

        Summary dest = getWikipediaSummary(ctx, ctx.queryParam("dest"));
        if (dest == null) return;

        aircraft.setExtractToCompact();
        dest.setExtractToCompact();

        ctx.contentType("application/json").result(gson.toJson(new ComboInfo(aircraft, dest)));
    }

    /**
     * Reads config file.
     * @throws IOException
     */
    private void initializeProperties() throws IOException {
        config = new Properties();
        try (
                InputStream in = Main.class.getResourceAsStream("/config.properties")) {
            config.load(in);
        }
    }
}
