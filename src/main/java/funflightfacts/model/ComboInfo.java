package funflightfacts.model;

public class ComboInfo {
    String aircraftTitle;
    String destTitle;
    String aircraftSummary;
    String destSummary;

    public ComboInfo(Summary aircraft, Summary dest) {
        aircraftTitle = aircraft.title;
        aircraftSummary = aircraft.extract;
        destTitle = dest.title;
        destSummary = dest.extract;
    }
}
