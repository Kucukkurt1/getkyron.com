package com.example.appointment.controller;

import com.example.appointment.domain.entity.Customer;
import com.example.appointment.service.CustomerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerApiController {

    private final CustomerService customerService;

    public CustomerApiController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping("/search")
    public ResponseEntity<List<Customer>> searchCustomers(@RequestParam(required = false) String query) {
        List<Customer> customers;
        if (query == null || query.trim().isEmpty()) {
            // Return first 20 customers if no query
            customers = customerService.findAll().stream().limit(20).toList();
        } else {
            String trimmedQuery = query.trim();
            // Check if query is a number (ID search)
            try {
                Long id = Long.parseLong(trimmedQuery);
                Customer customer = customerService.findByIdOrNull(id);
                if (customer != null) {
                    customers = List.of(customer);
                } else {
                    customers = List.of();
                }
            } catch (NumberFormatException e) {
                // Not a number, search by name or phone - searches ENTIRE database
                customers = customerService.searchByNameOrPhone(trimmedQuery);
            }
        }
        return ResponseEntity.ok(customers);
    }
}

