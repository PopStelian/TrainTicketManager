package model;

import java.util.List;

public class Route {
    private final String id;
    private final String name;
    private final List<String> stations;
    private final List<Integer> segmentMinutes;

    public Route(String id, String name, List<String> stations, List<Integer> segmentMinutes) {
        if (stations == null || stations.size() < 2) {
            throw new IllegalArgumentException("A route must have at least two stations.");
        }
        if (segmentMinutes == null || segmentMinutes.size() != stations.size() - 1) {
            throw new IllegalArgumentException("Number of minutes must be one less than number of stations.");
        }

        this.id = id;
        this.name = name;
        this.stations = List.copyOf(stations);
        this.segmentMinutes = List.copyOf(segmentMinutes);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<String> getStations() {
        return stations;
    }

    public List<Integer> getSegmentMinutes() {
        return segmentMinutes;
    }

    public int indexOfStation(String station) {
        for (int i = 0; i < stations.size(); i++) {
            if (stations.get(i).equalsIgnoreCase(station)) {
                return i;
            }
        }
        return -1;
    }

    public int travelMinutesTo(int stationIndex) {
        int total = 0;
        for (int i = 0; i < stationIndex; i++) {
            total += segmentMinutes.get(i);
        }
        return total;
    }

    public String describe() {
        StringBuilder builder = new StringBuilder();
        builder.append(id).append(" | ").append(name).append(" | ");
        for (int i = 0; i < stations.size(); i++) {
            builder.append(stations.get(i));
            if (i < stations.size() - 1) {
                builder.append(" -> ").append(segmentMinutes.get(i)).append(" min -> ");
            }
        }
        return builder.toString();
    }
}

