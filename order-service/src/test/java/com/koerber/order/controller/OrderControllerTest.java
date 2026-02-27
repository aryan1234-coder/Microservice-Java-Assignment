package com.koerber.order.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.koerber.order.dto.OrderRequest;
import com.koerber.order.dto.OrderResponse;
import com.koerber.order.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
public class OrderControllerTest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @Mock
    private OrderService service;

    @BeforeEach
    public void setup() {
        this.mockMvc = MockMvcBuilders.standaloneSetup(new OrderController(service)).build();
        this.objectMapper = new ObjectMapper();
    }

    @Test
    public void testPlaceOrder() throws Exception {
        OrderRequest request = new OrderRequest();
        request.setProductId(1002L);
        request.setQuantity(3);

        OrderResponse response = new OrderResponse();
        response.setOrderId(5012L);
        response.setProductId(1002L);
        response.setProductName("Smartphone");
        response.setQuantity(3);
        response.setStatus("PLACED");
        response.setReservedFromBatchIds(Arrays.asList(3L));
        response.setMessage("Order placed. Inventory reserved.");

        when(service.placeOrder(any(OrderRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/order")
                .contentType("application/json")
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderId").value(5012))
                .andExpect(jsonPath("$.productId").value(1002))
                .andExpect(jsonPath("$.quantity").value(3))
                .andExpect(jsonPath("$.status").value("PLACED"));
    }
}
