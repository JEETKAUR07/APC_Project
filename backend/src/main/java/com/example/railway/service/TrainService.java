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

    // ===== CRUD =====

    // Get all trains
    public List<Train> list() {
        return trainRepository.findAll();
    }

    // Add a train
    public Train add(Train t) {
        return trainRepository.save(t);
    }

    // Get train by ID
    public Train get(Long id) {
        return trainRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Train not found with ID " + id));
    }

    // Update existing train
    public Train update(Long id, Train updatedTrain) {
        Train train = get(id);
        train.setName(updatedTrain.getName());
        train.setSource(updatedTrain.getSource());
        train.setDestination(updatedTrain.getDestination());
        train.setSeatsAvailable(updatedTrain.getSeatsAvailable());
        return trainRepository.save(train);
    }

    // Delete train
    public void delete(Long id) {
        if (!trainRepository.existsById(id)) {
            throw new RuntimeException("Train not found with ID " + id);
        }
        trainRepository.deleteById(id);
    }

    // ===== Search helpers =====

    public List<Train> search(String source, String destination) {
        return trainRepository.findBySourceIgnoreCaseAndDestinationIgnoreCase(source, destination);
    }

    public List<Train> searchByName(String name) {
        return trainRepository.findByNameContainingIgnoreCase(name);
    }

    public List<Train> availableTrains() {
        return trainRepository.findBySeatsAvailableGreaterThan(0);
    }
}
