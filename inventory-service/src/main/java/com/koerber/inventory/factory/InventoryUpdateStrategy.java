package com.koerber.inventory.factory;

import com.koerber.inventory.entity.InventoryBatch;

public interface InventoryUpdateStrategy {
    void apply(InventoryBatch batch, int quantityChange);
}

