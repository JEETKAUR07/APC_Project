package com.example.railway.controller;

import com.example.railway.entity.Passenger;
import com.example.railway.service.PassengerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/passengers")
public class PassengerController {

    private final PassengerService passengerService;

    public PassengerController(PassengerService passengerService) {
        this.passengerService = passengerService;
    }

    // ✅ Get all passengers
    @GetMapping
    public ResponseEntity<List<Passenger>> list() {
        return ResponseEntity.ok(passengerService.list());
    }

    // ✅ Add new passenger
    @PostMapping
    public ResponseEntity<Passenger> add(@RequestBody Passenger p) {
        return ResponseEntity.ok(passengerService.add(p));
    }

    // ✅ Get passenger by id
    @GetMapping("/{id}")
    public ResponseEntity<Passenger> get(@PathVariable Long id) {
        Passenger passenger = passengerService.get(id);
        if (passenger == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(passenger);
    }
}
