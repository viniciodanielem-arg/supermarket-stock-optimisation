package uk.ac.stmarys.cps5001.supermarket.model;

import java.time.LocalDateTime;

public class ReplenishmentRequest {

    private final String requestId;
    private final String storeId;
    private final String productCode;

    private final int requestedQuantity;
    private int fulfilledQuantity;

    private final int stockAtRequest;

    private double expectedDemand;

    private RequestPriority priority;
    private RequestStatus status;

    private final LocalDateTime requestTime;
    private final LocalDateTime deadline;

    public ReplenishmentRequest(String requestId,
                            String storeId,
                            String productCode,
                            int requestedQuantity,
                            int stockAtRequest,
                            double expectedDemand,
                            RequestPriority priority,
                            LocalDateTime requestTime,
                            LocalDateTime deadline) {

        if (requestId == null || requestId.isBlank()) {
            throw new IllegalArgumentException("Invalid request ID.");
        }

        if (storeId == null || storeId.isBlank()) {
            throw new IllegalArgumentException("Invalid store ID.");
        }

        if (productCode == null || productCode.isBlank()) {
            throw new IllegalArgumentException("Invalid product code.");
        }

        if (requestedQuantity <= 0) {
            throw new IllegalArgumentException(
                    "Requested quantity must be positive.");
        }

        if (stockAtRequest < 0) {
            throw new IllegalArgumentException(
                    "Current stock cannot be negative.");
        }

        if (!Double.isFinite(expectedDemand) || expectedDemand < 0) {
            throw new IllegalArgumentException("Invalid expected demand.");
        }

        if (priority == null) {
            throw new IllegalArgumentException("Priority is required.");
        }

        if (requestTime == null || deadline == null) {
            throw new IllegalArgumentException(
                    "Request time and deadline are required.");
        }

        if (deadline.isBefore(requestTime)) {
            throw new IllegalArgumentException(
                    "Deadline cannot be before request time.");
        }

        this.requestId = requestId;
        this.storeId = storeId;
        this.productCode = productCode;
        this.requestedQuantity = requestedQuantity;
        this.stockAtRequest = stockAtRequest;
        this.expectedDemand = expectedDemand;
        this.priority = priority;
        this.requestTime = requestTime;
        this.deadline = deadline;

        this.fulfilledQuantity = 0;
        this.status = RequestStatus.PENDING;
    }

    public String getRequestId() {
        return requestId;
    }

    public String getStoreId() {
        return storeId;
    }

    public String getProductCode() {
        return productCode;
    }

    public int getRequestedQuantity() {
        return requestedQuantity;
    }

    public int getFulfilledQuantity() {
        return fulfilledQuantity;
    }

    public int getRemainingQuantity() {
        return requestedQuantity - fulfilledQuantity;
    }

    public int getStockAtRequest() {
        return stockAtRequest;
    }

    public double getExpectedDemand() {
        return expectedDemand;
    }

    public RequestPriority getPriority() {
        return priority;
    }

    public RequestStatus getStatus() {
        return status;
    }

    public LocalDateTime getRequestTime() {
        return requestTime;
    }

    public LocalDateTime getDeadline() {
        return deadline;
    }

    public void fulfil(int quantity) {

        if (status == RequestStatus.CANCELLED ||
                status == RequestStatus.FULFILLED) {

            throw new IllegalStateException(
                    "Request is no longer active.");
        }

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Fulfilment quantity must be positive.");
        }

        if (quantity > getRemainingQuantity()) {
            throw new IllegalArgumentException(
                    "Quantity exceeds remaining request.");
        }

        fulfilledQuantity += quantity;

        if (fulfilledQuantity == requestedQuantity) {
            status = RequestStatus.FULFILLED;
        } else {
            status = RequestStatus.PARTIALLY_FULFILLED;
        }
    }

    public boolean isActive() {
        return status == RequestStatus.PENDING ||
                status == RequestStatus.PARTIALLY_FULFILLED;
    }

    public void cancel() {

        if (!isActive()) {
            throw new IllegalStateException(
                    "Request is no longer active.");
        }

        status = RequestStatus.CANCELLED;
    }

    public void setPriority(RequestPriority priority) {

        if (!isActive()) {
            throw new IllegalStateException(
                    "Request is no longer active.");
        }

        if (priority == null) {
            throw new IllegalArgumentException("Priority is required.");
        }

        this.priority = priority;
    }

    public void setExpectedDemand(double expectedDemand) {

        if (!isActive()) {
            throw new IllegalStateException(
                    "Request is no longer active.");
        }

        if (!Double.isFinite(expectedDemand) || expectedDemand < 0) {
            throw new IllegalArgumentException("Invalid expected demand.");
        }

        this.expectedDemand = expectedDemand;
    }

}