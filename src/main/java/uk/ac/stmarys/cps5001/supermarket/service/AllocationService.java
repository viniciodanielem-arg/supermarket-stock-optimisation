package uk.ac.stmarys.cps5001.supermarket.service;

import uk.ac.stmarys.cps5001.supermarket.model.*;
import uk.ac.stmarys.cps5001.supermarket.algorithm.MergeSort;

import java.time.LocalDateTime;
import java.util.*;

public class AllocationService {

    private final InventoryService inventoryService;
    private final RequestService requestService;

    private final List<AllocationRecord> allocationHistory;

    public AllocationService(InventoryService inventoryService,
            RequestService requestService) {

        if (inventoryService == null || requestService == null) {
            throw new IllegalArgumentException(
                    "Inventory and request services are required.");
        }

        this.inventoryService = inventoryService;
        this.requestService = requestService;

        this.allocationHistory = new ArrayList<>();
    }

    public List<AllocationRecord> getAllocationHistory() {
        return Collections.unmodifiableList(allocationHistory);
    }

    private List<DistributionCentre> rankCentres(String productCode) {

        List<DistributionCentre> centres = inventoryService.findCentresWithProduct(productCode);

        return MergeSort.sort(centres, (first, second) -> {

            int stockComparison = Integer.compare(
                    second.getStock(productCode),
                    first.getStock(productCode));

            if (stockComparison != 0) {
                return stockComparison;
            }

            return first.getLocationId()
                    .compareTo(second.getLocationId());
        });
    }

    public int allocateRequest(String requestId,
            LocalDateTime allocationTime) {

        if (allocationTime == null) {
            throw new IllegalArgumentException(
                    "Allocation time is required.");
        }

        ReplenishmentRequest request = requestService.findRequest(requestId);

        if (request == null || !request.isActive()) {
            return 0;
        }

        String productCode = request.getProductCode();
        String storeId = request.getStoreId();

        if (inventoryService.findStore(storeId) == null
                || inventoryService.findProduct(productCode) == null) {

            requestService.cancelRequest(requestId);

            return 0;
        }

        List<DistributionCentre> centres = rankCentres(productCode);

        int totalAllocated = 0;

        for (DistributionCentre centre : centres) {

            int remaining = request.getRemainingQuantity();

            if (remaining == 0) {
                break;
            }

            int available = centre.getStock(productCode);

            int quantity = Math.min(remaining, available);

            if (quantity <= 0) {
                continue;
            }

            boolean transferred = inventoryService.transferStock(
                    centre.getLocationId(),
                    storeId,
                    productCode,
                    quantity);

            if (transferred) {

                requestService.fulfilRequest(requestId, quantity);

                allocationHistory.add(new AllocationRecord(
                        requestId,
                        centre.getLocationId(),
                        storeId,
                        productCode,
                        quantity,
                        allocationTime));

                totalAllocated += quantity;
            }
        }

        return totalAllocated;
    }
}
