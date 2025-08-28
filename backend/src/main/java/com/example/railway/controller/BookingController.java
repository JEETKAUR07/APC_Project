package com.example.railway.controller;

import com.example.railway.dto.BookingRequest;
import com.example.railway.entity.Booking;
import com.example.railway.entity.Passenger;
import com.example.railway.service.BookingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = {"http://localhost:1134", "http://localhost:8080", "http://127.0.0.1:5500"})
@RequestMapping("/api")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    // ===== List all bookings =====
    @GetMapping("/bookings")
    public ResponseEntity<List<Booking>> list() {
        return ResponseEntity.ok(bookingService.list());
    }

    // ===== NEW: Book with passengerId + trainId (matches your app.js) =====
    @PostMapping("/bookings")
    public ResponseEntity<?> bookByIds(@RequestBody BookingRequest req) {
        try {
            Booking booking = bookingService.bookByIds(req.getTrainId(), req.getPassengerId());
            return ResponseEntity.ok(booking);
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    // ===== Legacy: Book with a new Passenger payload =====
    @PostMapping("/bookings/book/{trainId}")
    public ResponseEntity<?> bookWithPassenger(@PathVariable Long trainId, @RequestBody Passenger passenger) {
        try {
            return ResponseEntity.ok(bookingService.bookWithNewPassenger(trainId, passenger));
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    // ===== NEW: DELETE cancel (matches your app.js) =====
    @DeleteMapping("/bookings/{bookingId}")
    public ResponseEntity<?> deleteCancel(@PathVariable Long bookingId) {
        try {
            return ResponseEntity.ok(bookingService.cancel(bookingId));
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    // ===== Legacy: POST cancel =====
    @PostMapping("/bookings/cancel/{bookingId}")
    public ResponseEntity<?> postCancel(@PathVariable Long bookingId) {
        try {
            return ResponseEntity.ok(bookingService.cancel(bookingId));
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    // ===== Waiting list helpers =====
    @GetMapping("/bookings/waitinglist")
    public ResponseEntity<List<Booking>> waitingList() {
        return ResponseEntity.ok(bookingService.waitingList());
    }

    // Convenience route to match your current JS: /api/waitinglist
    @GetMapping("/waitinglist")
    public ResponseEntity<List<Booking>> waitingListAlias() {
        return ResponseEntity.ok(bookingService.waitingList());
    }
}
