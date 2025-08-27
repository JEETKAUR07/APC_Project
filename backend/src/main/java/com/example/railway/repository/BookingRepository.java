package com.example.railway.repository;

import com.example.railway.entity.Booking;
import com.example.railway.entity.Train;
import com.example.railway.entity.Passenger;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    // Find all bookings for a train
    List<Booking> findByTrain(Train train);

    // Find all bookings by passenger
    List<Booking> findByPassenger(Passenger passenger);

    // Find booking for a passenger in a specific train
    Optional<Booking> findByPassengerAndTrain(Passenger passenger, Train train);

    // Find all waiting list bookings for a train
    List<Booking> findByTrainAndStatus(Train train, Booking.Status status);
}
