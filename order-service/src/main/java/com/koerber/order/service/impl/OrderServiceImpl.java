package com.koerber.order.service.impl;

import com.koerber.order.client.InventoryClient;
import com.koerber.order.dto.OrderRequest;
import com.koerber.order.dto.OrderResponse;
import com.koerber.order.entity.Order;
import com.koerber.order.repository.OrderRepository;
import com.koerber.order.service.OrderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final InventoryClient inventoryClient;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public OrderServiceImpl(OrderRepository orderRepository, InventoryClient inventoryClient, RestTemplate restTemplate) {
        this.orderRepository = orderRepository;
        this.inventoryClient = inventoryClient;
        this.restTemplate = restTemplate;
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public OrderResponse placeOrder(OrderRequest request) {
        String inventoryUrl = "http://localhost:8081/api/inventory/" + request.getProductId();

        Long batchId = null;
        String productName = null;

        try {
            // Fetch inventory details from Inventory Service
            Map<String, Object> inventoryResp = restTemplate.getForObject(inventoryUrl, Map.class);

            if (inventoryResp == null || !inventoryResp.containsKey("batches")) {
                throw new RuntimeException("No inventory available for product: " + request.getProductId());
            }

            // Get product name from inventory response
            productName = (String) inventoryResp.get("productName");

            // Get batches list
            List<Map<String, Object>> batches = (List<Map<String, Object>>) inventoryResp.get("batches");

            if (batches == null || batches.isEmpty()) {
                throw new RuntimeException("No batches available for product: " + request.getProductId());
            }

            // Find FEFO batch (earliest expiry date with sufficient quantity)
            Map<String, Object> selectedBatch = null;
            LocalDate earliestExpiry = null;

            for (Map<String, Object> batch : batches) {
                Integer batchQuantity = ((Number) batch.get("quantity")).intValue();

                // Check if batch has sufficient quantity
                if (batchQuantity >= request.getQuantity()) {
                    Object expiryObj = batch.get("expiryDate");
                    LocalDate expiryDate = null;

                    // Parse expiry date
                    if (expiryObj instanceof String) {
                        expiryDate = LocalDate.parse((String) expiryObj);
                    }

                    // Select batch with earliest expiry (FEFO)
                    if (earliestExpiry == null || (expiryDate != null && expiryDate.isBefore(earliestExpiry))) {
                        earliestExpiry = expiryDate;
                        selectedBatch = batch;
                    }
                }
            }

            if (selectedBatch == null) {
                throw new RuntimeException("Insufficient inventory for product: " + request.getProductId());
            }

            // Extract batch ID
            batchId = ((Number) selectedBatch.get("batchId")).longValue();

            // Reserve inventory (decrement quantity from batch)
            inventoryClient.reserveInventory(batchId, request.getQuantity());

        } catch (Exception e) {
            throw new RuntimeException("Failed to reserve inventory: " + e.getMessage(), e);
        }

        // Create and save order
        Order order = new Order();
        order.setProductId(request.getProductId());
        order.setProductName(productName);
        order.setQuantity(request.getQuantity());
        order.setStatus("PLACED");
        order.setOrderDate(LocalDate.now());

        Order saved = orderRepository.save(order);

        // Build response
        OrderResponse response = new OrderResponse();
        response.setOrderId(saved.getOrderId());
        response.setProductId(saved.getProductId());
        response.setProductName(saved.getProductName());
        response.setQuantity(saved.getQuantity());
        response.setStatus(saved.getStatus());
        response.setReservedFromBatchIds(new ArrayList<>(List.of(batchId)));
        response.setMessage("Order placed. Inventory reserved.");

        return response;
    }
}

