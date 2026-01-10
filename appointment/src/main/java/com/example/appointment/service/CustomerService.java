package com.example.appointment.service;

import com.example.appointment.domain.entity.Customer;
import com.example.appointment.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public Customer saveCustomer(Customer customer) {
        return customerRepository.save(customer);
    }

    public Customer findById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found with id: " + id));
    }
    
    public Customer findByIdOrNull(Long id) {
        return customerRepository.findById(id).orElse(null);
    }

    public List<Customer> findAll() {
        return customerRepository.findAll();
    }

    public List<Customer> searchByNameOrPhone(String query) {
        if (query == null || query.trim().isEmpty()) {
            return findAll();
        }
        return customerRepository.searchByNameOrPhone(query.trim());
    }

    public Customer createCustomer(String name, String email, String phoneNumber, String address) {
        Customer customer = new Customer();
        customer.setName(name);
        customer.setEmail(email);
        customer.setPhoneNumber(phoneNumber);
        customer.setAddress(address);
        return customerRepository.save(customer);
    }
}

