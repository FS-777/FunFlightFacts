const demoFlight = document.querySelector("#demo-flight");
const flightInfo = document.querySelector("#flight-info");
const closeInfo = document.querySelector("#close-info");

// Visa faktarutan när användaren klickar
demoFlight.addEventListener("click", () => {
    flightInfo.hidden = false;
    closeInfo.focus();
});

// Stäng faktarutan...
closeInfo.addEventListener("click", () => {
    flightInfo.hidden = true;
    demoFlight.focus();
});