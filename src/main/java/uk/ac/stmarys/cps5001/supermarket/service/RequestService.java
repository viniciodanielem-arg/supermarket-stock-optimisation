package uk.ac.stmarys.cps5001.supermarket.service;

import uk.ac.stmarys.cps5001.supermarket.model.*;

import java.util.*;

public class RequestService {

    private final InventoryService inventoryService;

    private final Map<String, ReplenishmentRequest> requests;

    private final PriorityQueue<ReplenishmentRequest> pendingRequests;

    public RequestService(InventoryService inventoryService) {

        if (inventoryService == null) {
            throw new IllegalArgumentException(
                    "Inventory service is required.");
        }

        this.inventoryService = inventoryService;

        this.requests = new HashMap<>();

        this.pendingRequests = new PriorityQueue<>(
                this::compareRequests);
    }

    private int compareRequests(ReplenishmentRequest first,
                                ReplenishmentRequest second) {

        int priorityComparison = Integer.compare(
                second.getPriority().getWeight(),
                first.getPriority().getWeight());

        if (priorityComparison != 0) {
            return priorityComparison;
        }

        int deadlineComparison = first.getDeadline()
                .compareTo(second.getDeadline());

        if (deadlineComparison != 0) {
            return deadlineComparison;
        }

        int timeComparison = first.getRequestTime()
                .compareTo(second.getRequestTime());

        if (timeComparison != 0) {
            return timeComparison;
        }

        return first.getRequestId()
                .compareTo(second.getRequestId());
    }

    public boolean registerRequest(ReplenishmentRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Request cannot be null.");
        }

        if (requests.containsKey(request.getRequestId())) {
            return false;
        }

        if (inventoryService.findStore(request.getStoreId()) == null) {
            throw new IllegalArgumentException(
                    "Store does not exist.");
        }

        if (inventoryService.findProduct(request.getProductCode()) == null) {
            throw new IllegalArgumentException(
                    "Product does not exist.");
        }

        if (request.getStatus() != RequestStatus.PENDING) {
            throw new IllegalArgumentException(
                    "New requests must be pending.");
        }

        requests.put(request.getRequestId(), request);

        pendingRequests.offer(request);

        return true;
    }

    public ReplenishmentRequest findRequest(String requestId) {
        return requests.get(requestId);
    }

    public Collection<ReplenishmentRequest> getRequests() {
        return Collections.unmodifiableCollection(requests.values());
    }

    public ReplenishmentRequest peekNextRequest() {
        return pendingRequests.peek();
    }

    public int getPendingRequestCount() {
        return pendingRequests.size();
    }
}