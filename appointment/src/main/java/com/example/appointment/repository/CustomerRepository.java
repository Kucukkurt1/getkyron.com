package com.example.appointment.repository;

import com.example.appointment.domain.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    List<Customer> findByNameStartingWithIgnoreCase(String name);
    List<Customer> findByPhoneNumberStartingWith(String phoneNumber);
    
    @Query("SELECT c FROM Customer c WHERE LOWER(c.name) LIKE LOWER(CONCAT(:query, '%')) OR c.phoneNumber LIKE CONCAT(:query, '%')")
    List<Customer> searchByNameOrPhone(@Param("query") String query);
}












