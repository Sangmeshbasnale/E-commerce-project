package com.ecommerce.inventoryservice.listener;

import com.ecommerce.orderservice.event.OrderPlacedEvent;
import com.ecommerce.inventoryservice.repository.InventoryRepository;
import com.ecommerce.inventoryservice.entity.Inventory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class OrderPlacedEventListener {

    private static final Logger log = LoggerFactory.getLogger(OrderPlacedEventListener.class);
    private final InventoryRepository inventoryRepository;

    public OrderPlacedEventListener(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    @KafkaListener(topics = "order-placed-topic", groupId = "inventory-group")
    @Transactional
    public void handleOrderPlacedEvent(OrderPlacedEvent event) {
        log.info("Received OrderPlacedEvent from Kafka for Order ID: {}", event.getOrderId());
        
        Inventory inventory = inventoryRepository.findByProductSku(event.getProductSku())
                .orElseThrow(() -> new RuntimeException("SKU not found in inventory: " + event.getProductSku()));

        if (inventory.getQuantity() >= event.getQuantity()) {
            inventory.setQuantity(inventory.getQuantity() - event.getQuantity());
            inventoryRepository.save(inventory);
            log.info("Inventory successfully decremented by {} for SKU {}. New Quantity: {}", 
                     event.getQuantity(), event.getProductSku(), inventory.getQuantity());
        } else {
            log.error("Insufficient stock for SKU {}. Required: {}, Available: {}", 
                      event.getProductSku(), event.getQuantity(), inventory.getQuantity());
            // In a production system, this would trigger an out-of-stock compensation event/Saga
        }
    }
}
