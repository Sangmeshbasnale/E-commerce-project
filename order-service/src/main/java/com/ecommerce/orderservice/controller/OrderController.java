package com.ecommerce.orderservice.controller;

import com.ecommerce.orderservice.entity.Order;
import com.ecommerce.orderservice.event.OrderPlacedEvent;
import com.ecommerce.orderservice.publisher.OrderEventPublisher;
import com.ecommerce.orderservice.repository.OrderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderRepository orderRepository;
    private final OrderEventPublisher orderEventPublisher;

    public OrderController(OrderRepository orderRepository, OrderEventPublisher orderEventPublisher) {
        this.orderRepository = orderRepository;
        this.orderEventPublisher = orderEventPublisher;
    }

    @PostMapping
    public ResponseEntity<Order> placeOrder(
            @RequestBody Order orderRequest,
            @RequestHeader(value = "X-Auth-User-Id", required = false) String userId) {
        
        // Populate order metadata
        orderRequest.setOrderNumber(UUID.randomUUID().toString());
        orderRequest.setUserId(userId != null ? userId : "anonymous");
        
        Order savedOrder = orderRepository.save(orderRequest);

        // Publish OrderPlacedEvent to Kafka for asynchronous inventory check
        OrderPlacedEvent event = new OrderPlacedEvent(
                savedOrder.getId(),
                savedOrder.getProductSku(),
                savedOrder.getQuantity()
        );
        orderEventPublisher.publishOrderPlacedEvent(event);

        return new ResponseEntity<>(savedOrder, HttpStatus.CREATED);
    }
}
