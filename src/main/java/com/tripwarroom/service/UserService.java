package com.tripwarroom.service;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.tripwarroom.dto.LoginRequest;
import com.tripwarroom.dto.RegisterRequest;
import com.tripwarroom.entity.User;
import com.tripwarroom.exception.EmailAlreadyExistsException;
import com.tripwarroom.exception.InvalidCredentialsException;
import com.tripwarroom.repository.UserRepository;

import reactor.core.publisher.Mono;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public Mono<User> registerUser(RegisterRequest request) {

        return userRepository.existsByEmail(request.getEmail())
                .flatMap(exists -> {

                    if (exists) {
                        return Mono.error(new EmailAlreadyExistsException(
                                "Email already registered"));
                    }

                    User user = new User();
                    user.setName(request.getName());
                    user.setEmail(request.getEmail());
                    user.setPassword(passwordEncoder.encode(request.getPassword()));
                    user.setRole("VIEWER");
                    user.setCreatedAt(LocalDateTime.now());

                    return userRepository.save(user);
                });
    }

    public Mono<User> loginUser(LoginRequest request) {

        return userRepository.findByEmail(request.getEmail())
                .filter(user -> passwordEncoder.matches(
                        request.getPassword(), user.getPassword()))
                .switchIfEmpty(Mono.error(
                        new InvalidCredentialsException("Invalid email or password")));
    }
}
