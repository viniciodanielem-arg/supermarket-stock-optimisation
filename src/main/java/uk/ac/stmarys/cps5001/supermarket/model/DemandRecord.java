package uk.ac.stmarys.cps5001.supermarket.model;

import java.time.LocalDate;

public record DemandRecord(
        String storeId,
        String productCode,
        LocalDate date,
        int quantity) {

    public DemandRecord {

        if (storeId == null || storeId.isBlank()) {
            throw new IllegalArgumentException(
                    "Store ID is required.");
        }

        if (productCode == null || productCode.isBlank()) {
            throw new IllegalArgumentException(
                    "Product code is required.");
        }

        if (date == null) {
            throw new IllegalArgumentException(
                    "Demand date is required.");
        }

        if (quantity < 0) {
            throw new IllegalArgumentException(
                    "Demand quantity cannot be negative.");
        }
    }
}
