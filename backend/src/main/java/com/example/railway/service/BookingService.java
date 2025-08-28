package com.example.railway.service;

import com.example.railway.entity.Booking;
import com.example.railway.entity.Passenger;
import com.example.railway.entity.Train;
import com.example.railway.repository.BookingRepository;
import com.example.railway.repository.PassengerRepository;
import com.example.railway.repository.TrainRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final TrainRepository trainRepository;
    private final PassengerRepository passengerRepository;

    public BookingService(BookingRepository bookingRepository,
                          TrainRepository trainRepository,
                          PassengerRepository passengerRepository) {
        this.bookingRepository = bookingRepository;
        this.trainRepository = trainRepository;
        this.passengerRepository = passengerRepository;
    }

    // ===== Queries =====
    public List<Booking> list() {
        return bookingRepository.findAll();
    }

    public List<Booking> waitingList() {
        // get all WAITING bookings across trains (simple approach)
        return bookingRepository.findAll().stream()
                .filter(b -> b.getStatus() == Booking.Status.WAITING)
                .toList();
    }

    // ===== Book by IDs (passenger already exists) =====
    @Transactional
    public Booking bookByIds(Long trainId, Long passengerId) {
        Train train = trainRepository.findById(trainId)
                .orElseThrow(() -> new RuntimeException("Train not found: " + trainId));

        Passenger passenger = passengerRepository.findById(passengerId)
                .orElseThrow(() -> new RuntimeException("Passenger not found: " + passengerId));

        // prevent duplicate booking for same passenger & train
        if (bookingRepository.findByPassengerAndTrain(passenger, train).isPresent()) {
            throw new RuntimeException("Passenger already has a booking for this train.");
        }

        Booking booking = new Booking();
        booking.setTrain(train);
        booking.setPassenger(passenger);

        if (train.getSeatsAvailable() > 0) {
            booking.setStatus(Booking.Status.BOOKED);
            train.setSeatsAvailable(train.getSeatsAvailable() - 1);
            trainRepository.save(train);
        } else {
            booking.setStatus(Booking.Status.WAITING);
        }

        return bookingRepository.save(booking);
    }

    // ===== Book by creating a new passenger (legacy support) =====
    @Transactional
    public Booking bookWithNewPassenger(Long trainId, Passenger passengerPayload) {
        Train train = trainRepository.findById(trainId)
                .orElseThrow(() -> new RuntimeException("Train not found: " + trainId));

        // Save new passenger (cascade also works, but explicit is clearer)
        Passenger passenger = passengerRepository.save(passengerPayload);

        // prevent duplicates (unlikely for new passenger, still safe)
        if (bookingRepository.findByPassengerAndTrain(passenger, train).isPresent()) {
            throw new RuntimeException("Passenger already has a booking for this train.");
        }

        Booking booking = new Booking(train, passenger,
                train.getSeatsAvailable() > 0 ? Booking.Status.BOOKED : Booking.Status.WAITING);

        if (booking.getStatus() == Booking.Status.BOOKED) {
            train.setSeatsAvailable(train.getSeatsAvailable() - 1);
            trainRepository.save(train);
        }

        return bookingRepository.save(booking);
    }

    // ===== Cancel booking (supports promotion) =====
    @Transactional
    public Booking cancel(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found: " + bookingId));

        Train train = booking.getTrain();
        Booking.Status oldStatus = booking.getStatus();     // <-- capture before changing
        booking.setStatus(Booking.Status.CANCELLED);
        bookingRepository.save(booking);

        if (oldStatus == Booking.Status.BOOKED) {
            // promote earliest WAITING if any
            bookingRepository.findFirstByTrainAndStatusOrderByBookingDateAsc(
                            train, Booking.Status.WAITING)
                    .ifPresentOrElse(waiting -> {
                        waiting.setStatus(Booking.Status.BOOKED);
                        bookingRepository.save(waiting);
                    }, () -> {
                        // nobody waiting -> free the seat
                        train.setSeatsAvailable(train.getSeatsAvailable() + 1);
                        trainRepository.save(train);
                    });
        }

        return booking;
    }
}
