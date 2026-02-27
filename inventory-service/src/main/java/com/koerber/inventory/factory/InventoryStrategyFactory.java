package com.koerber.inventory.factory;

import org.springframework.stereotype.Component;

@Component
public class InventoryStrategyFactory {
    public InventoryUpdateStrategy getStrategy(String strategyType) {
        if (strategyType == null || strategyType.equalsIgnoreCase("FEFO")) {
            return new FEFOInventoryStrategy();
        }
        throw new IllegalArgumentException("Unknown strategy: " + strategyType);
    }
}

