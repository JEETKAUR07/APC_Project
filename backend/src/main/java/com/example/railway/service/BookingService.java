package com.example.railway.service;

import com.example.railway.entity.Booking;
import com.example.railway.entity.Passenger;
import com.example.railway.entity.Train;
import com.example.railway.repository.BookingRepository;
import com.example.railway.repository.PassengerRepository;
import com.example.railway.repository.TrainRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final TrainRepository trainRepository;
    private final PassengerRepository passengerRepository;

    // In-memory waiting list (per train)
    private final Map<Long, Queue<Passenger>> waitingListMap = new HashMap<>();

    public BookingService(BookingRepository bookingRepository,
                          TrainRepository trainRepository,
                          PassengerRepository passengerRepository) {
        this.bookingRepository = bookingRepository;
        this.trainRepository = trainRepository;
        this.passengerRepository = passengerRepository;
    }

    // Get all bookings
    public List<Booking> list() {
        return bookingRepository.findAll();
    }

    // Book a ticket
    @Transactional
    public Booking book(Long trainId, Passenger passenger) {
        Train train = trainRepository.findById(trainId)
                .orElseThrow(() -> new RuntimeException("Train not found"));

        Passenger savedPassenger = passengerRepository.save(passenger);
        Booking booking = new Booking();
        booking.setPassenger(savedPassenger);
        booking.setTrain(train);

        if (train.getSeatsAvailable() > 0) {
            booking.setStatus(Booking.Status.BOOKED);
            train.setSeatsAvailable(train.getSeatsAvailable() - 1);
            trainRepository.save(train);
        } else {
            booking.setStatus(Booking.Status.WAITING);
            waitingListMap.computeIfAbsent(trainId, k -> new LinkedList<>()).add(savedPassenger);
        }

        return bookingRepository.save(booking);
    }

    // Cancel a booking
    @Transactional
    public Booking cancel(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        Train train = booking.getTrain();

        // Mark as cancelled
        booking.setStatus(Booking.Status.CANCELLED);

        // If this was a confirmed seat, free it up
        if (booking.getStatus() == Booking.Status.BOOKED) {
            Queue<Passenger> queue = waitingListMap.getOrDefault(train.getId(), new LinkedList<>());

            if (!queue.isEmpty()) {
                // Promote first in waiting list
                Passenger promoted = queue.poll();
                Booking promotedBooking = bookingRepository.findAll().stream()
                        .filter(b -> b.getPassenger().getId().equals(promoted.getId()) && 
                                     b.getTrain().getId().equals(train.getId()) && 
                                     b.getStatus() == Booking.Status.WAITING)
                        .findFirst()
                        .orElse(null);

                if (promotedBooking != null) {
                    promotedBooking.setStatus(Booking.Status.BOOKED);
                    bookingRepository.save(promotedBooking);
                }
            } else {
                // No waiting, just free seat
                train.setSeatsAvailable(train.getSeatsAvailable() + 1);
                trainRepository.save(train);
            }
        }

        return bookingRepository.save(booking);
    }
}
