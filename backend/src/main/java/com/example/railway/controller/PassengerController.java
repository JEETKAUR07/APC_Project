package com.example.railway.controller;

import com.example.railway.entity.Passenger;
import com.example.railway.service.PassengerService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/passengers")
@CrossOrigin(origins = "http://localhost:5500") // allow frontend
public class PassengerController {

    private final PassengerService passengerService;

    public PassengerController(PassengerService passengerService) {
        this.passengerService = passengerService;
    }

    @GetMapping
    public List<Passenger> list() {
        return passengerService.list();
    }

    @PostMapping
    public Passenger add(@RequestBody Passenger p) {
        return passengerService.add(p);
    }

    @GetMapping("/{id}")
    public Passenger get(@PathVariable Long id) {
        return passengerService.get(id);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        passengerService.delete(id);
    }
}
