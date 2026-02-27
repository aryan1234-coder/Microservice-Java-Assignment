package com.koerber.inventory.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.koerber.inventory.dto.InventoryResponse;
import com.koerber.inventory.dto.InventoryUpdateRequest;
import com.koerber.inventory.service.InventoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.util.Arrays;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
public class InventoryControllerTest {

    private MockMvc mockMvc;

    @Mock
    private InventoryService service;

    private ObjectMapper objectMapper;

    @BeforeEach
    public void setup() {
        this.mockMvc = MockMvcBuilders.standaloneSetup(new InventoryController(service)).build();
        this.objectMapper = new ObjectMapper();
    }

    @Test
    public void testGetInventory() throws Exception {
        Long productId = 1001L;
        InventoryResponse response = new InventoryResponse();
        response.setProductId(productId);
        response.setProductName("Laptop");
        InventoryResponse.Batch batch = new InventoryResponse.Batch();
        batch.setBatchId(1L);
        batch.setQuantity(68);
        batch.setExpiryDate(LocalDate.of(2026, 6, 25));
        response.setBatches(Arrays.asList(batch));

        when(service.getInventoryForProduct(productId)).thenReturn(response);

        mockMvc.perform(get("/api/inventory/{productId}", productId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productId").value(productId))
                .andExpect(jsonPath("$.productName").value("Laptop"))
                .andExpect(jsonPath("$.batches[0].batchId").value(1));
    }

    @Test
    public void testUpdateInventory() throws Exception {
        InventoryUpdateRequest request = new InventoryUpdateRequest();
        request.setBatchId(1L);
        request.setQuantityChange(-10);

        mockMvc.perform(post("/api/inventory/update")
                .contentType("application/json")
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }
}
