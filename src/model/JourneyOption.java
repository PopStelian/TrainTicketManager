package model;

import java.time.LocalTime;
import java.util.Locale;

public class JourneyOption {
    private final LocalTime departure;
    private final LocalTime arrival;
    private final String description;

    public JourneyOption(LocalTime departure, LocalTime arrival, String description) {
        this.departure = departure;
        this.arrival = arrival;
        this.description = description;
    }

    public LocalTime getDeparture() {
        return departure;
    }

    public LocalTime getArrival() {
        return arrival;
    }

    public String getDescription() {
        return description;
    }

    public String display() {
        return String.format(Locale.ROOT, "%s | departs %s | arrives %s", description, departure, arrival);
    }
}

