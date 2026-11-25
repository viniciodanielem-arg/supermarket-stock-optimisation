package uk.ac.stmarys.cps5001.supermarket.model;

import java.util.HashMap;
import java.util.Map;
import java.util.Collections;

public abstract class StockLocation {

    private final String locationId;
    private final String name;
    private final Map<String, Integer> stock;

    public StockLocation(String locationId, String name) {

        if (locationId == null || locationId.isBlank()) {
            throw new IllegalArgumentException(
                    "Location ID cannot be empty.");
        }

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Location name cannot be empty.");
        }

        this.locationId = locationId;
        this.name = name;
        this.stock = new HashMap<>();
    }

    public String getLocationId() {
        return locationId;
    }

    public String getName() {
        return name;
    }

    public int getStock(String productCode) {
        return stock.getOrDefault(productCode, 0);
    }

    /**
     * Sets the stock quantity for a product.
     *
     * For registered locations, stock updates should be performed
     * through InventoryService to maintain index consistency.
     */

    public void setStock(String productCode, int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Stock cannot be negative.");
        }

        stock.put(productCode, quantity);
    }

    public void addStock(String productCode, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive.");
        }

        int currentStock = getStock(productCode);
        setStock(productCode, Math.addExact(currentStock, quantity));
    }

    public boolean removeStock(String productCode, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive.");
        }

        int currentStock = getStock(productCode);

        if (currentStock < quantity) {
            return false;
        }

        setStock(productCode, currentStock - quantity);
        return true;
    }

    public boolean hasStock(String productCode) {
        return getStock(productCode) > 0;
    }

    public void removeProduct(String productCode) {
        stock.remove(productCode);
    }

    public Map<String, Integer> getInventory() {
        return Collections.unmodifiableMap(stock);
    }

    @Override
    public String toString() {
        return locationId + " - " + name;
    }
}

