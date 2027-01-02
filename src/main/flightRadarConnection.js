const baseURL = "https://fr24api.flightradar24.com/api/";

async function getAllFlightData(coordinates){
    const url = baseURL + "live/flight-positions/full?bounds=" + coordinates;

    const options = {
        method: 'get',

        headers: {
            "Accept": "application/json",
            "Accept-Version": "v1",
            "Authorization": "Bearer <token>"
        }

    };

    const response = await fetch(url, options);
    const data = await response.json();
}

