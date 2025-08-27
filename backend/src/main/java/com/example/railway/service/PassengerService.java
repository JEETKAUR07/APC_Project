package com.example.railway.service;

import com.example.railway.entity.Passenger;
import com.example.railway.repository.PassengerRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PassengerService {

    private final PassengerRepository passengerRepository;

    public PassengerService(PassengerRepository passengerRepository) {
        this.passengerRepository = passengerRepository;
    }

    // Get all passengers
    public List<Passenger> list() {
        return passengerRepository.findAll();
    }

    // Add new passenger (avoid duplicates)
    public Passenger add(Passenger p) {
        Optional<Passenger> existing = passengerRepository.findAll().stream()
                .filter(pass -> pass.getName().equalsIgnoreCase(p.getName())
                        && pass.getAge() == p.getAge()
                        && pass.getGender().equalsIgnoreCase(p.getGender()))
                .findFirst();

        return existing.orElseGet(() -> passengerRepository.save(p));
    }

    // Get passenger by id (throws exception if not found)
    public Passenger get(Long id) {
        return passengerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Passenger not found with ID " + id));
    }

    // Search by name
    public List<Passenger> searchByName(String name) {
        return passengerRepository.findByNameContainingIgnoreCase(name);
    }

    // Search by gender
    public List<Passenger> searchByGender(String gender) {
        return passengerRepository.findByGender(gender);
    }
}
