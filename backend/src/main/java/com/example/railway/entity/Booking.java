package com.example.railway.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "train_id", nullable = false)
    private Train train;

    @ManyToOne(cascade = CascadeType.PERSIST) // create passenger if new
    @JoinColumn(name = "passenger_id", nullable = false)
    private Passenger passenger;

    @Enumerated(EnumType.STRING)
    private Status status; // BOOKED, CANCELLED, WAITING

    private LocalDateTime bookingDate;

    // Enum for status
    public enum Status {
        BOOKED, WAITING, CANCELLED
    }

    public Booking() {
        this.bookingDate = LocalDateTime.now();
    }

    public Booking(Train train, Passenger passenger, Status status) {
        this.train = train;
        this.passenger = passenger;
        this.status = status;
        this.bookingDate = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Train getTrain() { return train; }
    public void setTrain(Train train) { this.train = train; }

    public Passenger getPassenger() { return passenger; }
    public void setPassenger(Passenger passenger) { this.passenger = passenger; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public LocalDateTime getBookingDate() { return bookingDate; }
    public void setBookingDate(LocalDateTime bookingDate) { this.bookingDate = bookingDate; }
}
