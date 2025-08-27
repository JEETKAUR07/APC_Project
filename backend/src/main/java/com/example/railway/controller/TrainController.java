package com.example.railway.controller;

import com.example.railway.entity.Train;
import com.example.railway.service.TrainService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trains")
public class TrainController {

    private final TrainService trainService;

    public TrainController(TrainService trainService) {
        this.trainService = trainService;
    }

    // ✅ Get all trains
    @GetMapping
    public ResponseEntity<List<Train>> list() {
        return ResponseEntity.ok(trainService.list());
    }

    // ✅ Add a new train
    @PostMapping
    public ResponseEntity<Train> add(@RequestBody Train t) {
        return ResponseEntity.ok(trainService.add(t));
    }

    // ✅ Get train by id
    @GetMapping("/{id}")
    public ResponseEntity<Train> get(@PathVariable Long id) {
        Train train = trainService.get(id);
        if (train == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(train);
    }

    // ✅ Train schedule endpoint
    @GetMapping("/schedule")
    public ResponseEntity<List<Train>> getSchedule() {
        return ResponseEntity.ok(trainService.list());
    }
}
