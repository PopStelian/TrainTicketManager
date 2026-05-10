package service;

import model.Booking;
import model.JourneyOption;
import model.Route;
import model.Train;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface ITrainTicketService {
    List<Route> getRoutes();

    List<Train> getTrains();

    Optional<Route> findRoute(String id);

    Optional<Train> findTrain(String id);

    List<Booking> getBookingsForTrain(String trainId);

    Route addRoute(String id, String name, List<String> stations, List<Integer> segmentMinutes);

    Route updateRoute(String id, String name, List<String> stations, List<Integer> segmentMinutes);

    boolean removeRoute(String id);

    Train addTrain(String id, String routeId, LocalTime departureTime, int capacity);

    Train updateTrain(String id, String routeId, LocalTime departureTime, int capacity);

    boolean removeTrain(String id);

    Booking bookTickets(String trainId, String customerName, String email, int seats);

    List<JourneyOption> findJourneys(String from, String to, LocalTime earliest);

    Train delayTrain(String trainId, int extraMinutes);
}

