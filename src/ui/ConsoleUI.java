package ui;

import model.Booking;
import model.JourneyOption;
import model.Route;
import model.Train;
import service.ITrainTicketService;

import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class ConsoleUI implements IConsoleUI {
    private static final java.time.format.DateTimeFormatter TIME_FORMAT = java.time.format.DateTimeFormatter.ofPattern("HH:mm");

    private final ITrainTicketService service;
    private final Scanner scanner = new Scanner(System.in);

    public ConsoleUI(ITrainTicketService service) {
        this.service = service;
    }

    public void start() {
        while (true) {
            System.out.println();
            System.out.println("=== Train Ticketing App ===");
            System.out.println("1. List routes");
            System.out.println("2. List trains");
            System.out.println("3. Book tickets");
            System.out.println("4. Search journeys");
            System.out.println("5. Admin");
            System.out.println("0. Exit");

            int choice = readInt("Choose an option: ");
            switch (choice) {
                case 1 -> printRoutes();
                case 2 -> printTrains();
                case 3 -> bookTickets();
                case 4 -> searchJourneys();
                case 5 -> adminMenu();
                case 0 -> {
                    System.out.println("Goodbye.");
                    return;
                }
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private void printRoutes() {
        List<Route> routes = service.getRoutes();
        if (routes.isEmpty()) {
            System.out.println("No routes available.");
            return;
        }

        for (Route route : routes) {
            System.out.println(route.describe());
        }
    }

    private void printTrains() {
        List<Train> trains = service.getTrains();
        if (trains.isEmpty()) {
            System.out.println("No trains available.");
            return;
        }

        for (Train train : trains) {
            String routeName = service.findRoute(train.getRouteId())
                    .map(Route::getName)
                    .orElse("route missing");
            int bookedSeats = service.getBookingsForTrain(train.getId()).stream().mapToInt(Booking::getSeats).sum();
            LocalTime actualDeparture = train.getDepartureTime().plusMinutes(train.getDelayMinutes());
            System.out.printf(Locale.ROOT,
                    "%s | route %s | departure %s | delay %d min | seats %d/%d%n",
                    train.getId(),
                    routeName,
                    actualDeparture.format(TIME_FORMAT),
                    train.getDelayMinutes(),
                    bookedSeats,
                    train.getCapacity());
        }
    }

    private void bookTickets() {
        String trainId = readText("Train ID: ");
        String customerName = readText("Customer name: ");
        String email = readText("Customer email: ");
        int seats = readInt("Number of tickets: ");

        try {
            Booking booking = service.bookTickets(trainId, customerName, email, seats);
            System.out.println("Booking saved: " + booking.getId());
        } catch (RuntimeException ex) {
            System.out.println(ex.getMessage());
        }
    }

    private void searchJourneys() {
        String from = readText("Departure station: ");
        String to = readText("Arrival station: ");
        LocalTime earliest = readTime("Earliest departure time (HH:mm): ");

        List<JourneyOption> options = service.findJourneys(from, to, earliest);
        if (options.isEmpty()) {
            System.out.println("No valid connection found between the requested stations.");
            return;
        }

        System.out.println("Found options:");
        for (JourneyOption option : options) {
            System.out.println(option.display());
        }
    }

    private void adminMenu() {
        while (true) {
            System.out.println();
            System.out.println("--- Admin ---");
            System.out.println("1. Add route");
            System.out.println("2. Edit route");
            System.out.println("3. Delete route");
            System.out.println("4. Add train");
            System.out.println("5. Edit train");
            System.out.println("6. Delete train");
            System.out.println("7. Show bookings for train");
            System.out.println("8. Mark train delay");
            System.out.println("0. Back");

            int choice = readInt("Choose an option: ");
            switch (choice) {
                case 1 -> addRoute();
                case 2 -> modifyRoute();
                case 3 -> removeRoute();
                case 4 -> addTrain();
                case 5 -> modifyTrain();
                case 6 -> removeTrain();
                case 7 -> showTrainBookings();
                case 8 -> addDelay();
                case 0 -> {
                    return;
                }
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private void addRoute() {
        String id = readText("Route ID: ");
        String name = readText("Route name: ");
        List<String> stations = readStationList("Stations (comma separated): ");
        List<Integer> durations = readMinutesList("Minutes between stations (comma separated): ", stations.size() - 1);

        try {
            service.addRoute(id, name, stations, durations);
            System.out.println("Route added.");
        } catch (RuntimeException ex) {
            System.out.println(ex.getMessage());
        }
    }

    private void modifyRoute() {
        String id = readText("Route ID to edit: ");
        String name = readText("New name: ");
        List<String> stations = readStationList("New stations (comma separated): ");
        List<Integer> durations = readMinutesList("New minutes between stations (comma separated): ", stations.size() - 1);

        try {
            service.updateRoute(id, name, stations, durations);
            System.out.println("Route updated.");
        } catch (RuntimeException ex) {
            System.out.println(ex.getMessage());
        }
    }

    private void removeRoute() {
        String id = readText("Route ID to delete: ");
        boolean removed = service.removeRoute(id);
        System.out.println(removed ? "Route deleted." : "Route not found.");
    }

    private void addTrain() {
        String id = readText("Train ID: ");
        String routeId = readText("Route ID: ");
        LocalTime departureTime = readTime("Departure time (HH:mm): ");
        int capacity = readInt("Capacity: ");

        try {
            service.addTrain(id, routeId, departureTime, capacity);
            System.out.println("Train added.");
        } catch (RuntimeException ex) {
            System.out.println(ex.getMessage());
        }
    }

    private void modifyTrain() {
        String id = readText("Train ID to edit: ");
        String routeId = readText("New route ID: ");
        LocalTime departureTime = readTime("New departure time (HH:mm): ");
        int capacity = readInt("New capacity: ");

        try {
            service.updateTrain(id, routeId, departureTime, capacity);
            System.out.println("Train updated.");
        } catch (RuntimeException ex) {
            System.out.println(ex.getMessage());
        }
    }

    private void removeTrain() {
        String id = readText("Train ID to delete: ");
        boolean removed = service.removeTrain(id);
        System.out.println(removed ? "Train deleted." : "Train not found.");
    }

    private void showTrainBookings() {
        String trainId = readText("Train ID: ");
        List<Booking> bookings = service.getBookingsForTrain(trainId);
        if (bookings.isEmpty()) {
            System.out.println("No bookings for this train.");
            return;
        }

        for (Booking booking : bookings) {
            System.out.printf(Locale.ROOT,
                    "%s | %s | %s | tickets %d | at %s%n",
                    booking.getId(),
                    booking.getCustomerName(),
                    booking.getEmail(),
                    booking.getSeats(),
                    booking.getCreatedAt());
        }
    }

    private void addDelay() {
        String trainId = readText("Train ID: ");
        int minutes = readInt("Delay minutes: ");

        try {
            service.delayTrain(trainId, minutes);
            System.out.println("Delay updated.");
        } catch (RuntimeException ex) {
            System.out.println(ex.getMessage());
        }
    }

    private List<String> readStationList(String prompt) {
        String raw = readText(prompt);
        if (raw.isBlank()) {
            return List.of();
        }

        List<String> stations = new ArrayList<>();
        for (String part : raw.split(",")) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty()) {
                stations.add(trimmed);
            }
        }
        return stations;
    }

    private List<Integer> readMinutesList(String prompt, int expectedCount) {
        String raw = readText(prompt);
        if (expectedCount < 0) {
            return List.of();
        }
        if (raw.isBlank()) {
            return List.of();
        }

        String[] parts = raw.split(",");
        if (parts.length != expectedCount) {
            System.out.printf("You must provide exactly %d values.%n", expectedCount);
            return List.of();
        }

        List<Integer> values = new ArrayList<>();
        for (String part : parts) {
            try {
                int value = Integer.parseInt(part.trim());
                if (value <= 0) {
                    System.out.println("Minutes must be positive.");
                    return List.of();
                }
                values.add(value);
            } catch (NumberFormatException ex) {
                System.out.println("Please enter integer values.");
                return List.of();
            }
        }
        return values;
    }

    private String readText(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private int readInt(String prompt) {
        while (true) {
            String raw = readText(prompt);
            try {
                return Integer.parseInt(raw);
            } catch (NumberFormatException ex) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private LocalTime readTime(String prompt) {
        while (true) {
            String raw = readText(prompt);
            try {
                return LocalTime.parse(raw, TIME_FORMAT);
            } catch (DateTimeParseException ex) {
                System.out.println("Invalid format. Use HH:mm.");
            }
        }
    }
}