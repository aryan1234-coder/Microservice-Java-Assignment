package com.koerber.inventory.dto;

public class InventoryUpdateResponse {
    private Long batchId;
    private Long productId;
    private Integer newQuantity;
    private Integer quantityChanged;
    private String status;
    private String message;

    public InventoryUpdateResponse() {}

    public InventoryUpdateResponse(Long batchId, Long productId, Integer newQuantity, Integer quantityChanged) {
        this.batchId = batchId;
        this.productId = productId;
        this.newQuantity = newQuantity;
        this.quantityChanged = quantityChanged;
        this.status = "SUCCESS";
        this.message = "Inventory updated successfully";
    }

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

