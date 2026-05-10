package service;

import model.Booking;
import model.JourneyOption;
import model.Route;
import model.Train;
import repository.BookingRepository;
import repository.IBookingRepository;
import repository.IRouteRepository;
import repository.ITrainRepository;
import repository.RouteRepository;
import repository.TrainRepository;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public class TrainTicketService implements ITrainTicketService {
    private static final int TRANSFER_BUFFER_MINUTES = 10;
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    private final IRouteRepository routeRepository;
    private final ITrainRepository trainRepository;
    private final IBookingRepository bookingRepository;
    private final NotificationService notificationService;

    public TrainTicketService(IRouteRepository routeRepository,
                              ITrainRepository trainRepository,
                              IBookingRepository bookingRepository,
                              NotificationService notificationService) {
        this.routeRepository = routeRepository;
        this.trainRepository = trainRepository;
        this.bookingRepository = bookingRepository;
        this.notificationService = notificationService;
    }

    public static TrainTicketService createDefault() {
        TrainTicketService service = new TrainTicketService(
                new RouteRepository(),
                new TrainRepository(),
                new BookingRepository(),
                new NotificationService());
        service.seedSampleData();
        return service;
    }

    public List<Route> getRoutes() {
        return routeRepository.findAll();
    }

    public List<Train> getTrains() {
        return trainRepository.findAll();
    }

    public Optional<Route> findRoute(String id) {
        return routeRepository.findById(id);
    }

    public Optional<Train> findTrain(String id) {
        return trainRepository.findById(id);
    }

    public List<Booking> getBookingsForTrain(String trainId) {
        return bookingRepository.findByTrainId(trainId);
    }

    public Route addRoute(String id, String name, List<String> stations, List<Integer> segmentMinutes) {
        if (routeRepository.existsById(id)) {
            throw new IllegalArgumentException("A route with this ID already exists.");
        }

        Route route = new Route(id, name, stations, segmentMinutes);
        routeRepository.save(route);
        return route;
    }

    public Route updateRoute(String id, String name, List<String> stations, List<Integer> segmentMinutes) {
        if (!routeRepository.existsById(id)) {
            throw new IllegalArgumentException("Route not found.");
        }

        Route route = new Route(id, name, stations, segmentMinutes);
        routeRepository.save(route);
        return route;
    }

    public boolean removeRoute(String id) {
        if (!routeRepository.existsById(id)) {
            return false;
        }

        List<Train> trains = trainRepository.findByRouteId(id);
        for (Train train : trains) {
            removeTrain(train.getId());
        }

        routeRepository.deleteById(id);
        return true;
    }

    public Train addTrain(String id, String routeId, LocalTime departureTime, int capacity) {
        if (trainRepository.existsById(id)) {
            throw new IllegalArgumentException("A train with this ID already exists.");
        }
        if (!routeRepository.existsById(routeId)) {
            throw new IllegalArgumentException("Route not found.");
        }
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be positive.");
        }

        Train train = new Train(id, routeId, departureTime, capacity);
        trainRepository.save(train);
        return train;
    }

    public Train updateTrain(String id, String routeId, LocalTime departureTime, int capacity) {
        Train existing = trainRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Train not found."));
        if (!routeRepository.existsById(routeId)) {
            throw new IllegalArgumentException("Route not found.");
        }
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be positive.");
        }

        Train updated = existing.withUpdatedData(routeId, departureTime, capacity);
        trainRepository.save(updated);
        return updated;
    }

    public boolean removeTrain(String id) {
        if (!trainRepository.existsById(id)) {
            return false;
        }

        bookingRepository.deleteByTrainId(id);
        trainRepository.deleteById(id);
        return true;
    }

    public Booking bookTickets(String trainId, String customerName, String email, int seats) {
        if (seats <= 0) {
            throw new IllegalArgumentException("Number of tickets must be greater than zero.");
        }

        Train train = trainRepository.findById(trainId)
                .orElseThrow(() -> new IllegalArgumentException("Train not found."));
        Route route = routeRepository.findById(train.getRouteId())
                .orElseThrow(() -> new IllegalStateException("The train has a non-existent route."));

        int bookedSeats = bookingRepository.findByTrainId(trainId).stream().mapToInt(Booking::getSeats).sum();
        int availableSeats = train.getCapacity() - bookedSeats;
        if (seats > availableSeats) {
            throw new IllegalStateException("Not enough seats. Available: " + availableSeats);
        }

        Booking booking = new Booking(
                generateBookingId(),
                trainId,
                customerName,
                email,
                seats,
                LocalDateTime.now());
        bookingRepository.save(booking);
        notificationService.sendBookingConfirmation(booking, train, route);
        return booking;
    }

    public List<JourneyOption> findJourneys(String from, String to, LocalTime earliest) {
        List<JourneyOption> result = new ArrayList<>();

        for (Train train : trainRepository.findAll()) {
            Route route = routeRepository.findById(train.getRouteId()).orElse(null);
            if (route == null) {
                continue;
            }

            buildDirectJourney(train, route, from, to, earliest).ifPresent(result::add);
        }

        List<Train> trains = trainRepository.findAll();
        for (Train first : trains) {
            Route firstRoute = routeRepository.findById(first.getRouteId()).orElse(null);
            if (firstRoute == null) {
                continue;
            }

            for (Train second : trains) {
                if (Objects.equals(first.getId(), second.getId())) {
                    continue;
                }

                Route secondRoute = routeRepository.findById(second.getRouteId()).orElse(null);
                if (secondRoute == null) {
                    continue;
                }

                buildTransferJourney(first, firstRoute, second, secondRoute, from, to, earliest).ifPresent(result::add);
            }
        }

        result.sort(Comparator.comparing(JourneyOption::getDeparture).thenComparing(JourneyOption::getArrival));
        return result;
    }

    public Train delayTrain(String trainId, int extraMinutes) {
        if (extraMinutes <= 0) {
            throw new IllegalArgumentException("Delay must be positive.");
        }

        Train train = trainRepository.findById(trainId)
                .orElseThrow(() -> new IllegalArgumentException("Train not found."));
        Train updated = train.withDelay(extraMinutes);
        trainRepository.save(updated);

        Route route = routeRepository.findById(updated.getRouteId()).orElse(null);
        notificationService.sendDelayNotification(trainId, updated.getDelayMinutes(), bookingRepository.findByTrainId(trainId), route);
        return updated;
    }

    private void seedSampleData() {
        routeRepository.save(new Route("R1", "Cluj-Napoca - Turda - Alba Iulia - Sibiu - Brasov",
                List.of("Cluj-Napoca", "Turda", "Alba Iulia", "Sibiu", "Brasov"),
                List.of(25, 35, 50, 70)));
        routeRepository.save(new Route("R2", "Timisoara - Arad - Deva - Sibiu",
                List.of("Timisoara", "Arad", "Deva", "Sibiu"),
                List.of(35, 40, 55)));
        routeRepository.save(new Route("R3", "Iasi - Bacau - Focsani - Buzau - Bucuresti",
                List.of("Iasi", "Bacau", "Focsani", "Buzau", "Bucuresti"),
                List.of(60, 55, 50, 45)));
        routeRepository.save(new Route("R4", "Bucuresti - Ploiesti - Brasov",
                List.of("Bucuresti", "Ploiesti", "Brasov"),
                List.of(50, 90)));
        routeRepository.save(new Route("R5", "Craiova - Pitesti - Bucuresti - Constanta",
                List.of("Craiova", "Pitesti", "Bucuresti", "Constanta"),
                List.of(70, 65, 150)));
        routeRepository.save(new Route("R6", "Oradea - Cluj-Napoca - Targu Mures - Brasov",
                List.of("Oradea", "Cluj-Napoca", "Targu Mures", "Brasov"),
                List.of(90, 80, 95)));

        trainRepository.save(new Train("T100", "R1", LocalTime.of(6, 30), 120));
        trainRepository.save(new Train("T101", "R1", LocalTime.of(13, 15), 95));
        trainRepository.save(new Train("T200", "R2", LocalTime.of(7, 10), 110));
        trainRepository.save(new Train("T300", "R3", LocalTime.of(8, 0), 140));
        trainRepository.save(new Train("T301", "R3", LocalTime.of(16, 20), 100));
        trainRepository.save(new Train("T400", "R4", LocalTime.of(15, 30), 130));
        trainRepository.save(new Train("T500", "R5", LocalTime.of(5, 45), 150));
        trainRepository.save(new Train("T501", "R5", LocalTime.of(15, 0), 90));
        trainRepository.save(new Train("T600", "R6", LocalTime.of(6, 50), 105));
        trainRepository.save(new Train("T601", "R6", LocalTime.of(18, 10), 85));
    }

    private Optional<JourneyOption> buildDirectJourney(Train train, Route route, String from, String to, LocalTime earliest) {
        int startIndex = route.indexOfStation(from);
        int endIndex = route.indexOfStation(to);
        if (startIndex < 0 || endIndex < 0 || startIndex >= endIndex) {
            return Optional.empty();
        }

        LocalTime departure = train.timeAt(route, startIndex);
        LocalTime arrival = train.timeAt(route, endIndex);
        if (departure.isBefore(earliest)) {
            return Optional.empty();
        }

        String text = String.format(Locale.ROOT,
                "Direct: %s on train %s, %s -> %s, departs %s, arrives %s",
                route.getName(),
                train.getId(),
                from,
                to,
                departure.format(TIME_FORMAT),
                arrival.format(TIME_FORMAT));
        return Optional.of(new JourneyOption(departure, arrival, text));
    }

    private Optional<JourneyOption> buildTransferJourney(Train first, Route firstRoute, Train second, Route secondRoute,
                                                         String from, String to, LocalTime earliest) {
        int startIndex = firstRoute.indexOfStation(from);
        if (startIndex < 0) {
            return Optional.empty();
        }

        for (String transferStation : firstRoute.getStations()) {
            if (transferStation.equalsIgnoreCase(from)) {
                continue;
            }

            int transferIndexFirst = firstRoute.indexOfStation(transferStation);
            int transferIndexSecond = secondRoute.indexOfStation(transferStation);
            int destinationIndex = secondRoute.indexOfStation(to);

            if (transferIndexFirst < 0 || transferIndexSecond < 0 || destinationIndex < 0) {
                continue;
            }
            if (transferIndexFirst <= startIndex || transferIndexSecond >= destinationIndex) {
                continue;
            }

            LocalTime firstDeparture = first.timeAt(firstRoute, startIndex);
            LocalTime arrivalAtTransfer = first.timeAt(firstRoute, transferIndexFirst);
            LocalTime secondDeparture = second.timeAt(secondRoute, transferIndexSecond);
            LocalTime arrivalAtDestination = second.timeAt(secondRoute, destinationIndex);

            if (firstDeparture.isBefore(earliest)) {
                continue;
            }
            if (secondDeparture.isBefore(arrivalAtTransfer.plusMinutes(TRANSFER_BUFFER_MINUTES))) {
                continue;
            }

            String text = String.format(Locale.ROOT,
                    "Transfer at %s: %s on %s until %s, then %s on %s until %s",
                    transferStation,
                    first.getId(),
                    firstRoute.getName(),
                    arrivalAtTransfer.format(TIME_FORMAT),
                    second.getId(),
                    secondRoute.getName(),
                    arrivalAtDestination.format(TIME_FORMAT));
            return Optional.of(new JourneyOption(firstDeparture, arrivalAtDestination, text));
        }

        return Optional.empty();
    }

    private String generateBookingId() {
        return "B-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
    }
}

