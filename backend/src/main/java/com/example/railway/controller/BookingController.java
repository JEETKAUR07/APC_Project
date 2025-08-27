package com.example.railway.controller;

import com.example.railway.entity.Booking;
import com.example.railway.entity.Passenger;
import com.example.railway.service.BookingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    // ✅ Get all bookings
    @GetMapping
    public ResponseEntity<List<Booking>> list() {
        return ResponseEntity.ok(bookingService.list());
    }

    // ✅ Book a ticket
    @PostMapping("/book/{trainId}")
    public ResponseEntity<?> book(@PathVariable Long trainId, @RequestBody Passenger passenger) {
        try {
            return ResponseEntity.ok(bookingService.book(trainId, passenger));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // ✅ Cancel a booking
    @PostMapping("/cancel/{bookingId}")
    public ResponseEntity<?> cancel(@PathVariable Long bookingId) {
        try {
            return ResponseEntity.ok(bookingService.cancel(bookingId));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
