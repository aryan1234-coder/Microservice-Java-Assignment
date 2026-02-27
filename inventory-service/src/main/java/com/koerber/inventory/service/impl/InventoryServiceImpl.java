package com.koerber.inventory.service.impl;

import com.koerber.inventory.dto.InventoryResponse;
import com.koerber.inventory.dto.InventoryUpdateRequest;
import com.koerber.inventory.dto.InventoryUpdateResponse;
import com.koerber.inventory.entity.InventoryBatch;
import com.koerber.inventory.repository.InventoryRepository;
import com.koerber.inventory.service.InventoryService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class InventoryServiceImpl implements InventoryService {

    private final InventoryRepository repository;

    public InventoryServiceImpl(InventoryRepository repository) {
        this.repository = repository;
    }

    @Override
    public InventoryResponse getInventoryForProduct(Long productId) {
        List<InventoryBatch> batches = repository.findByProductIdOrderByExpiryDateAsc(productId);
        InventoryResponse resp = new InventoryResponse();
        resp.setProductId(productId);
        if (!batches.isEmpty()) resp.setProductName(batches.get(0).getProductName());
        List<InventoryResponse.Batch> out = batches.stream().map(b -> {
            InventoryResponse.Batch bt = new InventoryResponse.Batch();
            bt.setBatchId(b.getBatchId());
            bt.setQuantity(b.getQuantity());
            bt.setExpiryDate(b.getExpiryDate());
            return bt;
        }).collect(Collectors.toList());
        resp.setBatches(out);
        return resp;
    }

    @Override
    public InventoryUpdateResponse updateInventory(InventoryUpdateRequest request) {
        InventoryBatch batch = repository.findById(request.getBatchId())
                .orElseThrow(() -> new IllegalArgumentException("Batch not found: " + request.getBatchId()));

        int oldQuantity = batch.getQuantity();
        int newQuantity = oldQuantity + request.getQuantityChange();

        if (newQuantity < 0) {
            throw new IllegalStateException("Insufficient inventory for batch: " + request.getBatchId());
        }

        batch.setQuantity(newQuantity);
        repository.save(batch);

        // Build and return response with updated inventory details
        InventoryUpdateResponse response = new InventoryUpdateResponse();
        response.setBatchId(batch.getBatchId());
        response.setProductId(batch.getProductId());
        response.setQuantityChanged(request.getQuantityChange());
        response.setNewQuantity(newQuantity);
        response.setStatus("SUCCESS");
        response.setMessage("Inventory updated successfully. Batch " + batch.getBatchId() +
                           " quantity changed from " + oldQuantity + " to " + newQuantity);

        return response;
    }
}

