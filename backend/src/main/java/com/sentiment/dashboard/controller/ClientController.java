package com.sentiment.dashboard.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.sentiment.dashboard.model.User;
import com.sentiment.dashboard.service.ClientService;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class ClientController {

    @Autowired
    private ClientService clientService;

    // Get All Clients
    @GetMapping("/clients")
    public List<User> getAllClients() {

        return clientService.getAllClients();
    }

    // Delete Client
    @DeleteMapping("/clients/{id}")
    public String deleteClient(
            @PathVariable String id) {

        clientService.deleteClient(id);

        return "Client Deleted Successfully";
    }

    // Disable Client
    @PutMapping("/clients/{id}/disable")
    public String disableClient(
            @PathVariable String id) {

        clientService.disableClient(id);

        return "Client Disabled Successfully";
    }

    // Enable Client
    @PutMapping("/clients/{id}/enable")
    public String enableClient(
            @PathVariable String id) {

        clientService.enableClient(id);

        return "Client Enabled Successfully";
    }

    // View Client Profile
    @GetMapping("/clients/{id}")
    public User getClientById(
            @PathVariable String id) {

        return clientService.getClientById(id);
    }
}
