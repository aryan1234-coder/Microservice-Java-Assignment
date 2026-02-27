package com.koerber.inventory.integration;

import com.koerber.inventory.entity.InventoryBatch;
import com.koerber.inventory.repository.InventoryRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class InventoryIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private InventoryRepository repository;

    @Test
    public void testInventoryDataLoadedFromCSV() {
        List<InventoryBatch> batches = repository.findAll();
        assertFalse(batches.isEmpty(), "Inventory data should be loaded from CSV");
        assertEquals(10, batches.size(), "Should have 10 batches from CSV");
    }

    @Test
    public void testGetInventoryByProductIdOrderedByExpiryDate() throws Exception {
        Long productId = 1005L; // Smartwatch

        mockMvc.perform(get("/api/inventory/{productId}", productId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productId").value(productId))
                .andExpect(jsonPath("$.batches.length()").value(3)) // 3 Smartwatch batches
                .andExpect(jsonPath("$.batches[0].expiryDate").value("2026-03-31")); // earliest expiry
    }
}

