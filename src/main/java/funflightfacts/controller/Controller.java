package funflightfacts.controller;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import funflightfacts.Main;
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
import java.util.Properties;

import static java.time.temporal.ChronoUnit.SECONDS;

public class Controller {
    private static Properties config;
    private Javalin app;
    private static final HttpClient client = HttpClient.newHttpClient();
    private static GsonBuilder gsonBuilder;
    private static Gson gson;

    public Controller() {
        try {
            initializeProperties();
        } catch (IOException e){
            e.printStackTrace();
        }

        gsonBuilder = new GsonBuilder();
        gson = new Gson();

        app = Javalin.create(config -> {
            config.routes.get("/", ctx -> ctx.result("Hello World"));
            config.routes.get("/somethingFlights", Controller::getSomethingFlight);
            config.routes.get("/search", Controller::getSearchedWikipediaArticle);
        }).start(5000);
    }

    private static void getSomethingFlight(Context ctx) throws IOException, InterruptedException {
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

    private static void getSearchedWikipediaArticle(Context ctx) throws IOException, InterruptedException {
        String query = ctx.queryParam("article");
        if (query == null || query.isBlank()) {
            ctx.status(400).result("parameter 'article' is missing");
            return;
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
            ctx.status(500).result("From Wikipedia: " + response.statusCode());
            return;
        }

        Summary summary = gson.fromJson(response.body(), Summary.class);
        if (summary == null) {
            ctx.status(404).result("No matches");
            return;
        }
        ctx.contentType("application/json").result(gson.toJson(summary));
    }

    private void initializeProperties() throws IOException {
        config = new Properties();
        try (
                InputStream in = Main.class.getResourceAsStream("/config.properties")) {
            config.load(in);
        }
        String apiKey = config.getProperty("flightradar24.api.key");
        System.out.println(apiKey);
    }


}
