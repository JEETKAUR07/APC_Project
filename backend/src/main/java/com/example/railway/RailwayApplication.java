package com.example.railway;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import com.example.railway.entity.Train;
import com.example.railway.repository.TrainRepository;

@SpringBootApplication
public class RailwayApplication {
    public static void main(String[] args) {
        SpringApplication.run(RailwayApplication.class, args);
    }

    // ✅ Preload trains on startup
    @Bean
    CommandLineRunner initDatabase(TrainRepository trainRepository) {
        return args -> {
            if (trainRepository.count() == 0) {
                trainRepository.save(new Train("Shatabdi Express", "Delhi", "Agra", 20));
                trainRepository.save(new Train("Rajdhani Express", "Mumbai", "Delhi", 15));
                trainRepository.save(new Train("Duronto Express", "Kolkata", "Delhi", 10));
                trainRepository.save(new Train("Express", "Rajpura", "Loharu", 5));
            }
        };
    }
}
