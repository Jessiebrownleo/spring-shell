package com.example.shell.repository;

import com.example.shell.domain.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer,Long> {
    Optional<Customer> findByEmail(String email);

    Page<Customer> findByLastNameContainingIgnoreCase(String lastName,
                                                      Pageable pageable);
}
