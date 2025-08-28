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

    @GetMapping
    public ResponseEntity<List<Train>> list() {
        return ResponseEntity.ok(trainService.list());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Train> get(@PathVariable Long id) {
        return ResponseEntity.ok(trainService.get(id));
    }

    @PostMapping
    public ResponseEntity<Train> add(@RequestBody Train train) {
        return ResponseEntity.ok(trainService.add(train));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Train> update(@PathVariable Long id, @RequestBody Train train) {
        return ResponseEntity.ok(trainService.update(id, train));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        trainService.delete(id);
        return ResponseEntity.ok("Train deleted successfully.");
    }

    // ===== Search helpers =====

    @GetMapping("/search")
    public ResponseEntity<List<Train>> search(
            @RequestParam String source,
            @RequestParam String destination) {
        return ResponseEntity.ok(trainService.search(source, destination));
    }

    @GetMapping("/name/{name}")
    public ResponseEntity<List<Train>> searchByName(@PathVariable String name) {
        return ResponseEntity.ok(trainService.searchByName(name));
    }

    @GetMapping("/available")
    public ResponseEntity<List<Train>> availableTrains() {
        return ResponseEntity.ok(trainService.availableTrains());
    }

    // ===== Booking =====

    // ✅ Book a seat
    @PostMapping("/{id}/book")
    public ResponseEntity<Train> bookSeat(@PathVariable Long id) {
        return ResponseEntity.ok(trainService.bookSeat(id));
    }
}
