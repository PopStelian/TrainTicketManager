package model;

import java.time.LocalTime;

public class Train {
    private final String id;
    private final String routeId;
    private final LocalTime departureTime;
    private final int capacity;
    private final int delayMinutes;

    public Train(String id, String routeId, LocalTime departureTime, int capacity) {
        this(id, routeId, departureTime, capacity, 0);
    }

    public Train(String id, String routeId, LocalTime departureTime, int capacity, int delayMinutes) {
        this.id = id;
        this.routeId = routeId;
        this.departureTime = departureTime;
        this.capacity = capacity;
        this.delayMinutes = delayMinutes;
    }

    public String getId() {
        return id;
    }

    public String getRouteId() {
        return routeId;
    }

    public LocalTime getDepartureTime() {
        return departureTime;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getDelayMinutes() {
        return delayMinutes;
    }

    public LocalTime timeAt(Route route, int stationIndex) {
        return departureTime.plusMinutes(delayMinutes).plusMinutes(route.travelMinutesTo(stationIndex));
    }

    public Train withDelay(int extraMinutes) {
        return new Train(id, routeId, departureTime, capacity, delayMinutes + extraMinutes);
    }

    public Train withUpdatedData(String newRouteId, LocalTime newDepartureTime, int newCapacity) {
        return new Train(id, newRouteId, newDepartureTime, newCapacity, delayMinutes);
    }
}

