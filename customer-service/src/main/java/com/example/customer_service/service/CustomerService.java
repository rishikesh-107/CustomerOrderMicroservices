package com.example.customer_service.service;


import com.example.customer_service.dto.CustomerDTO;
import com.example.customer_service.entity.Customer;
import com.example.customer_service.exception.DuplicateResourceException;
import com.example.customer_service.exception.ResourceNotFoundException;
import com.example.customer_service.mapper.CustomerMapper;
import com.example.customer_service.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository repository;
    private final CustomerMapper mapper;

    public CustomerDTO create(CustomerDTO dto) {

        repository.findByEmail(dto.getEmail())
                .ifPresent(c -> {
                    throw new DuplicateResourceException("Email already exists");
                });

        Customer saved = repository.save(mapper.toEntity(dto));
        return mapper.toDTO(saved);
    }

    public CustomerDTO getById(Long id) {

        Customer customer = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));

        return mapper.toDTO(customer);
    }

    public List<CustomerDTO> getAll() {
        return repository.findAll()
                .stream()
                .map(mapper::toDTO)
                .toList();
    }

    public CustomerDTO update(Long id, CustomerDTO dto) {

        Customer existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        existing.setName(dto.getName());
        existing.setEmail(dto.getEmail());
        existing.setPhone(dto.getPhone());

        return mapper.toDTO(repository.save(existing));
    }

    public void delete(Long id) {

        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Customer not found");
        }

        repository.deleteById(id);
    }
}