package com.koerber.inventory.dto;

public class InventoryUpdateRequest {
    private Long productId;
    private Long batchId;
    private Integer quantityChange; // negative to decrement

    public InventoryUpdateRequest(){}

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

