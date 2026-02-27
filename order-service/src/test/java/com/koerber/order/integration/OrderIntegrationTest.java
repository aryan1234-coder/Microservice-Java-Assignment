package com.koerber.order.integration;

import com.koerber.order.entity.Order;
import com.koerber.order.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class OrderIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private OrderRepository repository;

    @Test
    public void testOrderDataLoadedFromCSV() {
        List<Order> orders = repository.findAll();
        assertFalse(orders.isEmpty(), "Order data should be loaded from CSV");
        assertEquals(10, orders.size(), "Should have 10 orders from CSV");
    }

    @Test
    public void testPlaceOrderEndpoint() throws Exception {
        String orderJson = "{\"productId\": 1002, \"quantity\": 5}";

        mockMvc.perform(post("/api/order")
                .contentType("application/json")
                .content(orderJson))
                .andExpect(status().isOk());
    }
}

