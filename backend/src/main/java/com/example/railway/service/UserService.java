package com.example.railway.service;

import com.example.railway.entity.User;
import com.example.railway.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.regex.Pattern;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;

    public User registerUser(User user) throws Exception {
        if (!isValidEmail(user.getEmail())) {
            throw new Exception("Invalid email format");
        }
        if (!isValidPassword(user.getPassword())) {
            throw new Exception("Password must have uppercase, lowercase, number, and symbol.");
        }
        return userRepository.save(user);
    }

    public User loginUser(String email, String password) throws Exception {
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isPresent() && userOpt.get().getPassword().equals(password)) {
            return userOpt.get();
        } else {
            throw new Exception("Invalid email or password");
        }
    }

    private boolean isValidEmail(String email) {
        return Pattern.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$", email);
    }

    private boolean isValidPassword(String password) {
        return password.length() >= 8 &&
                password.matches(".*[A-Z].*") &&
                password.matches(".*[a-z].*") &&
                password.matches(".*\\d.*") &&
                password.matches(".*[!@#$%^&()+\\-=\\[\\]{};':\"\\\\|,.<>/?].*");
    }
}
