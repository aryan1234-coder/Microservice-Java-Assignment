package com.koerber.inventory.factory;

import com.koerber.inventory.entity.InventoryBatch;

public class FEFOInventoryStrategy implements InventoryUpdateStrategy {
    @Override
    public void apply(InventoryBatch batch, int quantityChange) {
        int newQty = batch.getQuantity() + quantityChange;
        if (newQty < 0) {
            throw new IllegalStateException("Insufficient inventory");
        }
        batch.setQuantity(newQty);
    }
}

