package com.example.order_service.service;


import com.example.order_service.client.CustomerClient;
import com.example.order_service.dto.CustomerDTO;
import com.example.order_service.dto.OrderRequestDTO;
import com.example.order_service.dto.OrderResponseDTO;
import com.example.order_service.entity.Order;
import com.example.order_service.exception.ResourceNotFoundException;
import com.example.order_service.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository repository;
    private final CustomerClient customerClient;

    public OrderResponseDTO create(OrderRequestDTO dto) {

        // Validate customer exists
        CustomerDTO customer = customerClient.getCustomerById(dto.getCustomerId());

        Order order = Order.builder()
                .productName(dto.getProductName())
                .quantity(dto.getQuantity())
                .price(dto.getPrice())
                .customerId(dto.getCustomerId())
                .build();

        Order saved = repository.save(order);

        return buildResponse(saved, customer);
    }

    public OrderResponseDTO getById(Long id) {

        Order order = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));

        CustomerDTO customer = customerClient.getCustomerById(order.getCustomerId());

        return buildResponse(order, customer);
    }

    public List<OrderResponseDTO> getByCustomerId(Long customerId) {

        CustomerDTO customer = customerClient.getCustomerById(customerId);

        return repository.findByCustomerId(customerId)
                .stream()
                .map(order -> buildResponse(order, customer))
                .toList();
    }

    private OrderResponseDTO buildResponse(Order order, CustomerDTO customer) {

        return OrderResponseDTO.builder()
                .orderId(order.getId())
                .productName(order.getProductName())
                .quantity(order.getQuantity())
                .price(order.getPrice())
                .customer(customer)
                .build();
    }
}