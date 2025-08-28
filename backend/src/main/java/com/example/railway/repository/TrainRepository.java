package com.example.railway.repository;

import com.example.railway.entity.Train;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TrainRepository extends JpaRepository<Train, Long> {

    // Search trains by route
    List<Train> findBySourceAndDestination(String source, String destination);

    // Find trains that still have seats
    List<Train> findBySeatsAvailableGreaterThan(int seats);

    // Case-insensitive name search
    List<Train> findByNameContainingIgnoreCase(String name);

    // Optional: search by route ignoring case
    List<Train> findBySourceIgnoreCaseAndDestinationIgnoreCase(String source, String destination);
}
