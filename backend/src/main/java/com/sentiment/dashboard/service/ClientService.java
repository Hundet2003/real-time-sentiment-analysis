package com.sentiment.dashboard.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.sentiment.dashboard.enums.Role;
import com.sentiment.dashboard.model.User;
import com.sentiment.dashboard.repository.UserRepository;

@Service
public class ClientService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Get All Clients
    public List<User> getAllClients() {
        return userRepository.findByRole(Role.CLIENT);
    }

    // Get Client By ID
    public User getClientById(String id) {

        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Client not found"));
    }

    // Delete Client
    public void deleteClient(String id) {
        userRepository.deleteById(id);
    }

    // Disable Client
    public void disableClient(String id) {

        User client = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Client not found"));

        client.setActive(false);
        client.setUpdatedAt(LocalDateTime.now());

        userRepository.save(client);
    }

    // Enable Client
    public void enableClient(String id) {

        User client = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Client not found"));

        client.setActive(true);
        client.setUpdatedAt(LocalDateTime.now());

        userRepository.save(client);
    }
}
