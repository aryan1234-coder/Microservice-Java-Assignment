package com.koerber.inventory.service;

import com.koerber.inventory.dto.InventoryResponse;
import com.koerber.inventory.dto.InventoryUpdateRequest;
import com.koerber.inventory.entity.InventoryBatch;
import com.koerber.inventory.repository.InventoryRepository;
import com.koerber.inventory.service.impl.InventoryServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class InventoryServiceTest {

    @Mock
    private InventoryRepository repository;

    @InjectMocks
    private InventoryServiceImpl service;

    @Test
    public void testGetInventoryForProduct() {
        Long productId = 1001L;
        InventoryBatch batch = new InventoryBatch();
        batch.setBatchId(1L);
        batch.setProductId(productId);
        batch.setProductName("Laptop");
        batch.setQuantity(100);
        batch.setExpiryDate(LocalDate.of(2026, 6, 25));

        when(repository.findByProductIdOrderByExpiryDateAsc(productId))
                .thenReturn(Arrays.asList(batch));

        InventoryResponse response = service.getInventoryForProduct(productId);

        assertNotNull(response);
        assertEquals(productId, response.getProductId());
        assertEquals("Laptop", response.getProductName());
        assertEquals(1, response.getBatches().size());
        assertEquals(1L, response.getBatches().get(0).getBatchId());
    }

    @Test
    public void testUpdateInventory() {
        InventoryBatch batch = new InventoryBatch();
        batch.setBatchId(1L);
        batch.setQuantity(100);

        InventoryUpdateRequest request = new InventoryUpdateRequest();
        request.setBatchId(1L);
        request.setQuantityChange(-10);

        when(repository.findById(1L)).thenReturn(Optional.of(batch));
        when(repository.save(batch)).thenReturn(batch);

        service.updateInventory(request);

        assertEquals(90, batch.getQuantity());
        verify(repository, times(1)).save(batch);
    }

    @Test
    public void testUpdateInventoryInsufficientStock() {
        InventoryBatch batch = new InventoryBatch();
        batch.setBatchId(1L);
        batch.setQuantity(5);

        InventoryUpdateRequest request = new InventoryUpdateRequest();
        request.setBatchId(1L);
        request.setQuantityChange(-10);

        when(repository.findById(1L)).thenReturn(Optional.of(batch));

        assertThrows(IllegalStateException.class, () -> service.updateInventory(request));
    }
}

