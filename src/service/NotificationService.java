package service;

import model.Booking;
import model.Route;
import model.Train;

import java.util.List;
import java.util.Locale;

public class NotificationService {
    public void sendBookingConfirmation(Booking booking, Train train, Route route) {
        System.out.println();
        System.out.println("--- Confirmation email ---");
        System.out.printf(Locale.ROOT,
                "To: %s%nSubject: Booking confirmation %s%nMessage: Your booking for train %s on route %s has been recorded. Tickets: %d.%n",
                booking.getEmail(),
                booking.getId(),
                train.getId(),
                route.getName(),
                booking.getSeats());
        System.out.println("---------------------------");
    }

    public void sendDelayNotification(String trainId, int totalDelay, List<Booking> bookings, Route route) {
        if (bookings.isEmpty()) {
            System.out.printf(Locale.ROOT, "No passengers to notify for train %s.%n", trainId);
            return;
        }

        for (Booking booking : bookings) {
            System.out.println();
            System.out.println("--- Delay email ---");
            System.out.printf(Locale.ROOT,
                    "To: %s%nSubject: Train delay %s%nMessage: Train %s on route %s has a delay of %d minutes.%n",
                    booking.getEmail(),
                    trainId,
                    trainId,
                    route == null ? "unknown route" : route.getName(),
                    totalDelay);
            System.out.println("---------------------------");
        }
    }
}