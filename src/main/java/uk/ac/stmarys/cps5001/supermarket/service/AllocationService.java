package uk.ac.stmarys.cps5001.supermarket.service;

import uk.ac.stmarys.cps5001.supermarket.model.*;
import uk.ac.stmarys.cps5001.supermarket.algorithm.MergeSort;
import uk.ac.stmarys.cps5001.supermarket.algorithm.AllocationStrategy;
import uk.ac.stmarys.cps5001.supermarket.algorithm.RequestRanking;
import uk.ac.stmarys.cps5001.supermarket.algorithm.AdaptivePriorityScorer;
import uk.ac.stmarys.cps5001.supermarket.algorithm.ScoredRequest;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.*;

public class AllocationService {

    private final InventoryService inventoryService;
    private final RequestService requestService;
    private final DemandService demandService;

    private final List<AllocationRecord> allocationHistory;

    public AllocationService(
            InventoryService inventoryService,
            RequestService requestService) {

        this(inventoryService, requestService, null);
    }

    public AllocationService(
            InventoryService inventoryService,
            RequestService requestService,
            DemandService demandService) {

        if (inventoryService == null || requestService == null) {

            throw new IllegalArgumentException(
                    "Inventory and request services are required.");
        }

        this.inventoryService = inventoryService;
        this.requestService = requestService;
        this.demandService = demandService;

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

    public long allocatePendingRequests(
            AllocationStrategy strategy,
            LocalDateTime allocationTime) {

        if (strategy == null) {
            throw new IllegalArgumentException(
                    "Allocation strategy is required.");
        }

        if (allocationTime == null) {
            throw new IllegalArgumentException(
                    "Allocation time is required.");
        }

        List<ReplenishmentRequest> activeRequests = requestService.getActiveRequests();

        List<ReplenishmentRequest> rankedRequests;

        switch (strategy) {

            case FIRST_COME_FIRST_SERVED:

                rankedRequests = MergeSort.sort(
                        activeRequests,
                        RequestRanking::compareFCFS);

                break;

            case STATIC_PRIORITY:

                rankedRequests = MergeSort.sort(
                        activeRequests,
                        RequestRanking::compareStaticPriority);

                break;

            case ADAPTIVE_PRIORITY:

                return allocateAdaptively(allocationTime);

            default:

                throw new IllegalArgumentException(
                        "Unknown allocation strategy.");
        }

        long totalAllocated = 0;

        for (ReplenishmentRequest request : rankedRequests) {

            totalAllocated += allocateRequest(
                    request.getRequestId(),
                    allocationTime);
        }

        return totalAllocated;
    }

    private long allocateAdaptively(LocalDateTime allocationTime) {

        PriorityQueue<ScoredRequest> rankedRequests = new PriorityQueue<>((first, second) -> {

            int comparison = Double.compare(
                    second.score(), first.score());

            if (comparison != 0) {
                return comparison;
            }

            return RequestRanking.compareStaticPriority(
                    first.request(), second.request());
        });

        Map<StoreProductKey, List<ReplenishmentRequest>> affectedRequests = new HashMap<>();

        Map<String, Long> versions = new HashMap<>();

        Set<String> attemptedRequests = new HashSet<>();

        // Initialise the queue and request index
        for (ReplenishmentRequest request : requestService.getActiveRequests()) {

            Store store = inventoryService.findStore(
                    request.getStoreId());

            if (store == null || inventoryService.findProduct(
                    request.getProductCode()) == null) {

                requestService.cancelRequest(request.getRequestId());
                continue;
            }

            StoreProductKey key = new StoreProductKey(
                    request.getStoreId(),
                    request.getProductCode());

            affectedRequests.computeIfAbsent(
                    key, k -> new ArrayList<>()).add(request);

            addScoredRequest(
                    request, store, allocationTime,
                    rankedRequests, versions);
        }

        long totalAllocated = 0;

        // Process requests in adaptive priority order
        while (!rankedRequests.isEmpty()) {

            ScoredRequest entry = rankedRequests.poll();

            ReplenishmentRequest request = entry.request();

            String requestId = request.getRequestId();

            // Ignore outdated queue entries
            if (entry.version() != versions.get(requestId)) {
                continue;
            }

            // Attempt each request only once per batch
            if (!request.isActive()
                    || !attemptedRequests.add(requestId)) {

                continue;
            }

            int allocated = allocateRequest(
                    requestId, allocationTime);

            totalAllocated += allocated;

            if (allocated == 0) {
                continue;
            }

            // Recalculate only requests affected by the transfer
            StoreProductKey key = new StoreProductKey(
                    request.getStoreId(),
                    request.getProductCode());

            Store store = inventoryService.findStore(
                    request.getStoreId());

            for (ReplenishmentRequest affected : affectedRequests.get(key)) {

                if (affected.isActive()
                        && !attemptedRequests.contains(
                                affected.getRequestId())) {

                    addScoredRequest(
                            affected, store, allocationTime,
                            rankedRequests, versions);
                }
            }
        }

        return totalAllocated;
    }

    private void addScoredRequest(
            ReplenishmentRequest request,
            Store store,
            LocalDateTime allocationTime,
            PriorityQueue<ScoredRequest> rankedRequests,
            Map<String, Long> versions) {

        String requestId = request.getRequestId();

        long version = versions.getOrDefault(
                requestId, 0L) + 1;

        versions.put(requestId, version);

        double score = AdaptivePriorityScorer.calculateScore(
                request,
                store,
                allocationTime,
                calculateEffectiveDemand(request, allocationTime));

        rankedRequests.offer(new ScoredRequest(
                request, score, version));
    }

    private double calculateEffectiveDemand(
            ReplenishmentRequest request,
            LocalDateTime currentTime) {

        double expectedDemand = request.getExpectedDemand();

        if (demandService == null) {
            return expectedDemand;
        }

        LocalDate endDate =
                currentTime.toLocalDate().minusDays(1);

        LocalDate startDate = endDate.minusDays(6);

        DemandStatistics statistics =
                demandService.getDemandStatistics(
                        request.getStoreId(),
                        request.getProductCode(),
                        startDate,
                        endDate);

        if (statistics.observationCount() < 3) {
            return expectedDemand;
        }

        return Math.max(
                expectedDemand,
                statistics.averageDemand());
    }
}
