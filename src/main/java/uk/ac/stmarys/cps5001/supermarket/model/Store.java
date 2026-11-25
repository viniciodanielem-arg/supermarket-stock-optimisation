
package uk.ac.stmarys.cps5001.supermarket.model;

import java.util.HashMap;
import java.util.Map;
import java.util.Collections;

public class Store extends StockLocation {

    private final Map<String, Integer> stockRequirements;

    public Store(String locationId, String name) {
        super(locationId, name);
        this.stockRequirements = new HashMap<>();
    }

    public void setStockRequirement(String productCode, int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException(
                    "Stock requirement cannot be negative.");
        }

        stockRequirements.put(productCode, quantity);
    }

    public int getStockRequirement(String productCode) {
        return stockRequirements.getOrDefault(productCode, 0);
    }

    public int getStockShortage(String productCode) {
        int required = getStockRequirement(productCode);
        int available = getStock(productCode);

        return Math.max(0, required - available);
    }

    public Map<String, Integer> getStockRequirements() {
        return Collections.unmodifiableMap(stockRequirements);
    }

    @Override
    public void removeProduct(String productCode) {
        super.removeProduct(productCode);
        stockRequirements.remove(productCode);
    }
}


