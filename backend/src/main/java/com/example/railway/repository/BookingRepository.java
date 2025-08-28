package com.example.railway.repository;

import com.example.railway.entity.Booking;
import com.example.railway.entity.Train;
import com.example.railway.entity.Passenger;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    // Existing
    List<Booking> findByTrain(Train train);
    List<Booking> findByPassenger(Passenger passenger);
    Optional<Booking> findByPassengerAndTrain(Passenger passenger, Train train);
    List<Booking> findByTrainAndStatus(Train train, Booking.Status status);

    // NEW: earliest person on waiting list for a train
    Optional<Booking> findFirstByTrainAndStatusOrderByBookingDateAsc(Train train, Booking.Status status);
}
