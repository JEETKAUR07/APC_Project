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

    // Get all trains
    public List<Train> list() {
        return trainRepository.findAll();
    }

    // Add new train
    public Train add(Train t) {
        return trainRepository.save(t);
    }

    // Get train by id (throws exception if not found)
    public Train get(Long id) {
        return trainRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Train not found with ID " + id));
    }

    // Update train details
    public Train update(Long id, Train updatedTrain) {
        Train train = get(id); // throws exception if not found
        train.setName(updatedTrain.getName());
        train.setSource(updatedTrain.getSource());
        train.setDestination(updatedTrain.getDestination());
        train.setSeatsAvailable(updatedTrain.getSeatsAvailable());
        return trainRepository.save(train);
    }

    // Delete train by id
    public void delete(Long id) {
        if (!trainRepository.existsById(id)) {
            throw new RuntimeException("Train not found with ID " + id);
        }
        trainRepository.deleteById(id);
    }

    // Search trains by source and destination
    public List<Train> search(String source, String destination) {
        return trainRepository.findBySourceAndDestination(source, destination);
    }
}
