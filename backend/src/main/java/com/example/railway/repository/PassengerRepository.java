package com.example.railway.repository;

import com.example.railway.entity.Passenger;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PassengerRepository extends JpaRepository<Passenger, Long> {

    // Find passengers by name
    List<Passenger> findByName(String name);

    // Find passengers by age
    List<Passenger> findByAge(int age);

    // Find passengers by gender
    List<Passenger> findByGender(String gender);

    // Case-insensitive search
    List<Passenger> findByNameContainingIgnoreCase(String name);
}
