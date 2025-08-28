package com.example.railway.service;

import com.example.railway.entity.Train;
import com.example.railway.repository.TrainRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TrainService {

    private final TrainRepository trainRepository;

    public TrainService(TrainRepository trainRepository) {
        this.trainRepository = trainRepository;
    }

    // List all trains
    public List<Train> list() {
        return trainRepository.findAll();
    }

    // Get train by id
    public Train get(Long id) {
        return trainRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Train not found with id: " + id));
    }

    // Add new train
    public Train add(Train train) {
        return trainRepository.save(train);
    }

    // Update train
    public Train update(Long id, Train updatedTrain) {
        return trainRepository.findById(id).map(train -> {
            train.setName(updatedTrain.getName());
            train.setSource(updatedTrain.getSource());
            train.setDestination(updatedTrain.getDestination());
            train.setSeatsAvailable(updatedTrain.getSeatsAvailable());
            return trainRepository.save(train);
        }).orElseThrow(() -> new RuntimeException("Train not found with id: " + id));
    }

    // Delete train
    public void delete(Long id) {
        trainRepository.deleteById(id);
    }

    // Search by route
    public List<Train> search(String source, String destination) {
        return trainRepository.findBySourceIgnoreCaseAndDestinationIgnoreCase(source, destination);
    }

    // Search by name
    public List<Train> searchByName(String name) {
        return trainRepository.findByNameContainingIgnoreCase(name);
    }

    // Get trains with available seats
    public List<Train> availableTrains() {
        return trainRepository.findBySeatsAvailableGreaterThan(0);
    }

    // ✅ Book a seat (reduce seats by 1)
    public Train bookSeat(Long id) {
        Train train = trainRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Train not found with id: " + id));

        if (train.getSeatsAvailable() <= 0) {
            throw new RuntimeException("No seats available for this train!");
        }

        train.setSeatsAvailable(train.getSeatsAvailable() - 1);
        return trainRepository.save(train);
    }
}
