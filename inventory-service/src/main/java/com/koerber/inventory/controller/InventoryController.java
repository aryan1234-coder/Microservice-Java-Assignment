package com.koerber.inventory.controller;

import com.koerber.inventory.dto.InventoryResponse;
import com.koerber.inventory.dto.InventoryUpdateRequest;
import com.koerber.inventory.dto.InventoryUpdateResponse;
import com.koerber.inventory.service.InventoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService service;

    public InventoryController(InventoryService service) {
        this.service = service;
    }

    @GetMapping("/{productId}")
    public ResponseEntity<InventoryResponse> getInventory(@PathVariable Long productId) {
        return ResponseEntity.ok(service.getInventoryForProduct(productId));
    }

    @PostMapping("/update")
    public ResponseEntity<InventoryUpdateResponse> updateInventory(@RequestBody InventoryUpdateRequest request) {
        InventoryUpdateResponse response = service.updateInventory(request);
        return ResponseEntity.ok(response);
    }
}

