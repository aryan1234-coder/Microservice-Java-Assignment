package com.koerber.order.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class InventoryClient {

    @Value("${inventory.service.url}")
    private String inventoryServiceUrl;

    private final RestTemplate restTemplate;

    public InventoryClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public InventoryUpdateResponseDto reserveInventory(Long batchId, Integer quantity) {
        String url = inventoryServiceUrl + "/api/inventory/update";
        InventoryUpdateDto updateDto = new InventoryUpdateDto();
        updateDto.setBatchId(batchId);
        updateDto.setQuantityChange(-quantity); // negative to decrement
        updateDto.setProductId(null); // not needed for update
        try {
            InventoryUpdateResponseDto response = restTemplate.postForObject(url, updateDto, InventoryUpdateResponseDto.class);
            return response;
        } catch (Exception e) {
            throw new RuntimeException("Failed to reserve inventory from batch " + batchId + ": " + e.getMessage(), e);
        }
    }

    public static class InventoryUpdateDto {
        private Long productId;
        private Long batchId;
        private Integer quantityChange;

        public Long getProductId() {
            return productId;
        }

        public void setProductId(Long productId) {
            this.productId = productId;
        }

        public Long getBatchId() {
            return batchId;
        }

        public void setBatchId(Long batchId) {
            this.batchId = batchId;
        }

        public Integer getQuantityChange() {
            return quantityChange;
        }

        public void setQuantityChange(Integer quantityChange) {
            this.quantityChange = quantityChange;
        }
    }

    public static class InventoryUpdateResponseDto {
        private Long batchId;
        private Long productId;
        private Integer newQuantity;
        private Integer quantityChanged;
        private String status;
        private String message;

        public Long getBatchId() {
            return batchId;
        }

        public void setBatchId(Long batchId) {
            this.batchId = batchId;
        }

        public Long getProductId() {
            return productId;
        }

        public void setProductId(Long productId) {
            this.productId = productId;
        }

        public Integer getNewQuantity() {
            return newQuantity;
        }

        public void setNewQuantity(Integer newQuantity) {
            this.newQuantity = newQuantity;
        }

        public Integer getQuantityChanged() {
            return quantityChanged;
        }

        public void setQuantityChanged(Integer quantityChanged) {
            this.quantityChanged = quantityChanged;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }
}

