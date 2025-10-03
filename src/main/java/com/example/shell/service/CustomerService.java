package com.example.shell.service;

import com.example.shell.domain.Customer;
import com.example.shell.repository.CustomerRepository;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class CustomerService {
    private final CustomerRepository repo;
    private final Validator validator;
    @Transactional
    public Customer create(String firstName, String lastName, String email) {
        Customer c = new Customer();
        c.setFirstName(firstName);
        c.setLastName(lastName);
        c.setEmail(email);

        validate(c);

        try {
            return repo.save(c);
        } catch (DataIntegrityViolationException e) {
            // surface unique email constraint nicely for shell UX
            throw new IllegalArgumentException("Email already exists: " + email, e);
        }
    }

    @Transactional(readOnly = true)
    public Page<Customer> list(int page, int size, String sortBy, boolean desc) {
        Sort sort = desc ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return repo.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Customer getByEmail(String email) {
        return repo.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("No customer with email: " + email));
    }

    @Transactional
    public Customer updateEmail(Long id, String newEmail) {
        Customer c = repo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("No customer with id: " + id));
        c.setEmail(newEmail);
        validate(c);
        try {
            return repo.save(c);
        } catch (DataIntegrityViolationException e) {
            throw new IllegalArgumentException("Email already exists: " + newEmail, e);
        }
    }

    @Transactional
    public void delete(Long id) {
        if (!repo.existsById(id)) {
            throw new IllegalArgumentException("No customer with id: " + id);
        }
        repo.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Page<Customer> searchByLastName(String q, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return repo.findByLastNameContainingIgnoreCase(q, pageable);
    }

    private void validate(Customer c) {
        Set<ConstraintViolation<Customer>> violations = validator.validate(c);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }
    }
}
