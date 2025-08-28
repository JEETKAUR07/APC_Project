package com.example.railway.controller;

import com.example.railway.entity.Train;
import com.example.railway.service.TrainService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = {"http://localhost:1134", "http://localhost:8080", "http://127.0.0.1:5500"})
@RequestMapping("/api/trains")
public class TrainController {

    private final TrainService trainService;

    public TrainController(TrainService trainService) {
        this.trainService = trainService;
    }

    // ===== CRUD =====

    // Get all trains
    @GetMapping
    public ResponseEntity<List<Train>> list() {
        return ResponseEntity.ok(trainService.list());
    }

    // Get one train
    @GetMapping("/{id}")
    public ResponseEntity<Train> get(@PathVariable Long id) {
        return ResponseEntity.ok(trainService.get(id));
    }

    // Add a new train
    @PostMapping
    public ResponseEntity<Train> add(@RequestBody Train train) {
        return ResponseEntity.ok(trainService.add(train));
    }

    // Update train
    @PutMapping("/{id}")
    public ResponseEntity<Train> update(@PathVariable Long id, @RequestBody Train train) {
        return ResponseEntity.ok(trainService.update(id, train));
    }

    // Delete train
    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        trainService.delete(id);
        return ResponseEntity.ok("Train deleted successfully.");
    }

    // ===== Search helpers =====

    // Search by route
    @GetMapping("/search")
    public ResponseEntity<List<Train>> search(
            @RequestParam String source,
            @RequestParam String destination) {
        return ResponseEntity.ok(trainService.search(source, destination));
    }

    // Search by name
    @GetMapping("/name/{name}")
    public ResponseEntity<List<Train>> searchByName(@PathVariable String name) {
        return ResponseEntity.ok(trainService.searchByName(name));
    }

    // Get only available trains
    @GetMapping("/available")
    public ResponseEntity<List<Train>> availableTrains() {
        return ResponseEntity.ok(trainService.availableTrains());
    }
}
