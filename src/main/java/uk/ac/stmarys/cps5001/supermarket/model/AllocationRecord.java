package uk.ac.stmarys.cps5001.supermarket.model;

import java.time.LocalDateTime;

public class AllocationRecord {

    private final String requestId;
    private final String centreId;
    private final String storeId;
    private final String productCode;
    private final int quantity;
    private final LocalDateTime allocationTime;

    public AllocationRecord(String requestId,
                            String centreId,
                            String storeId,
                            String productCode,
                            int quantity,
                            LocalDateTime allocationTime) {

        if (requestId == null || requestId.isBlank()
                || centreId == null || centreId.isBlank()
                || storeId == null || storeId.isBlank()
                || productCode == null || productCode.isBlank()) {

            throw new IllegalArgumentException(
                    "Invalid allocation identifiers.");
        }

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Allocation quantity must be positive.");
        }

        if (allocationTime == null) {
            throw new IllegalArgumentException(
                    "Allocation time is required.");
        }

        this.requestId = requestId;
        this.centreId = centreId;
        this.storeId = storeId;
        this.productCode = productCode;
        this.quantity = quantity;
        this.allocationTime = allocationTime;
    }

    public String getRequestId() {
        return requestId;
    }

    public String getCentreId() {
        return centreId;
    }

    public String getStoreId() {
        return storeId;
    }

    public String getProductCode() {
        return productCode;
    }

    public int getQuantity() {
        return quantity;
    }

    public LocalDateTime getAllocationTime() {
        return allocationTime;
    }

    @Override
    public String toString() {
        return requestId + ": " + quantity + " units of "
                + productCode + " from " + centreId
                + " to " + storeId;
    }
}