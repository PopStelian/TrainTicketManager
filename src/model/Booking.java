package model;

import java.time.LocalDateTime;

public class Booking {
    private final String id;
    private final String trainId;
    private final String customerName;
    private final String email;
    private final int seats;
    private final LocalDateTime createdAt;

    public Booking(String id, String trainId, String customerName, String email, int seats, LocalDateTime createdAt) {
        this.id = id;
        this.trainId = trainId;
        this.customerName = customerName;
        this.email = email;
        this.seats = seats;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public String getTrainId() {
        return trainId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getEmail() {
        return email;
    }

    public int getSeats() {
        return seats;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}

