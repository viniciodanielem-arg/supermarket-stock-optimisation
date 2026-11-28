package uk.ac.stmarys.cps5001.supermarket.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import uk.ac.stmarys.cps5001.supermarket.algorithm.AllocationStrategy;
import uk.ac.stmarys.cps5001.supermarket.model.*;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AllocationServiceTest {

    private InventoryService inventory;
    private RequestService requests;
    private AllocationService allocation;

    private Store storeA;
    private Store storeB;

    private DistributionCentre centreA;
    private DistributionCentre centreB;

    private LocalDateTime currentTime;

    @BeforeEach
    void setUp() {

        inventory = new InventoryService();
        requests = new RequestService(inventory);
        allocation = new AllocationService(inventory, requests);

        Supplier supplier = new Supplier(
                "SUP001",
                "Test Supplier",
                "supplier@example.com");

        Product milk = new Product(
                "P001", "Milk", "Dairy", supplier);

        Product bread = new Product(
                "P002", "Bread", "Bakery", supplier);

        inventory.addProduct(milk);
        inventory.addProduct(bread);

        storeA = new Store("S001", "Store A");
        storeB = new Store("S002", "Store B");

        centreA = new DistributionCentre("DC001", "Centre A");
        centreB = new DistributionCentre("DC002", "Centre B");

        inventory.addStore(storeA);
        inventory.addStore(storeB);

        inventory.addDistributionCentre(centreA);
        inventory.addDistributionCentre(centreB);

        currentTime = LocalDateTime.of(
                2026, 11, 26, 9, 0);
    }

    private ReplenishmentRequest registerRequest(
            String requestId,
            String storeId,
            String productCode,
            int quantity,
            RequestPriority priority,
            int minutesAfterStart) {

        LocalDateTime requestTime = currentTime.plusMinutes(minutesAfterStart);

        Store store = inventory.findStore(storeId);

        ReplenishmentRequest request = new ReplenishmentRequest(
                requestId,
                storeId,
                productCode,
                quantity,
                store.getStock(productCode),
                quantity,
                priority,
                requestTime,
                requestTime.plusHours(12));

        requests.registerRequest(request);

        return request;
    }

    @Test
    void fulfilsRequestFromSingleCentre() {

        inventory.updateDistributionCentreStock(
                "DC001", "P001", 100);

        ReplenishmentRequest request = registerRequest(
                "REQ001", "S001", "P001",
                60, RequestPriority.HIGH, 0);

        assertEquals(60, allocation.allocateRequest(
                "REQ001", currentTime));

        assertEquals(40, centreA.getStock("P001"));
        assertEquals(60, storeA.getStock("P001"));
        assertEquals(RequestStatus.FULFILLED, request.getStatus());
        assertEquals(0, requests.getPendingRequestCount());
    }

    @Test
    void fulfilsRequestAcrossMultipleCentres() {

        inventory.updateDistributionCentreStock(
                "DC001", "P001", 60);

        inventory.updateDistributionCentreStock(
                "DC002", "P001", 50);

        ReplenishmentRequest request = registerRequest(
                "REQ001", "S001", "P001",
                100, RequestPriority.HIGH, 0);

        assertEquals(100, allocation.allocateRequest(
                "REQ001", currentTime));

        assertEquals(0, centreA.getStock("P001"));
        assertEquals(10, centreB.getStock("P001"));
        assertEquals(100, storeA.getStock("P001"));
        assertEquals(RequestStatus.FULFILLED, request.getStatus());
        assertEquals(2, allocation.getAllocationHistory().size());
    }

    @Test
    void selectsCentreWithMostStockFirst() {

        inventory.updateDistributionCentreStock(
                "DC001", "P001", 30);

        inventory.updateDistributionCentreStock(
                "DC002", "P001", 100);

        registerRequest(
                "REQ001", "S001", "P001",
                60, RequestPriority.HIGH, 0);

        allocation.allocateRequest("REQ001", currentTime);

        assertEquals(30, centreA.getStock("P001"));
        assertEquals(40, centreB.getStock("P001"));

        assertEquals("DC002",
                allocation.getAllocationHistory()
                        .get(0).getCentreId());
    }

    @Test
    void resolvesEqualCentreStockById() {

        inventory.updateDistributionCentreStock(
                "DC001", "P001", 100);

        inventory.updateDistributionCentreStock(
                "DC002", "P001", 100);

        registerRequest(
                "REQ001", "S001", "P001",
                50, RequestPriority.HIGH, 0);

        allocation.allocateRequest("REQ001", currentTime);

        assertEquals("DC001",
                allocation.getAllocationHistory()
                        .get(0).getCentreId());
    }

    @Test
    void partiallyFulfilsRequestWhenStockIsInsufficient() {

        inventory.updateDistributionCentreStock(
                "DC001", "P001", 40);

        ReplenishmentRequest request = registerRequest(
                "REQ001", "S001", "P001",
                100, RequestPriority.HIGH, 0);

        assertEquals(40, allocation.allocateRequest(
                "REQ001", currentTime));

        assertEquals(60, request.getRemainingQuantity());

        assertEquals(
                RequestStatus.PARTIALLY_FULFILLED,
                request.getStatus());

        assertEquals(1, requests.getPendingRequestCount());
    }

    @Test
    void leavesRequestPendingWhenNoStockExists() {

        ReplenishmentRequest request = registerRequest(
                "REQ001", "S001", "P001",
                100, RequestPriority.HIGH, 0);

        assertEquals(0, allocation.allocateRequest(
                "REQ001", currentTime));

        assertEquals(RequestStatus.PENDING, request.getStatus());
        assertEquals(100, request.getRemainingQuantity());
        assertTrue(allocation.getAllocationHistory().isEmpty());
    }

    @Test
    void completesPartialRequestAfterDelivery() {

        inventory.updateDistributionCentreStock(
                "DC001", "P001", 40);

        ReplenishmentRequest request = registerRequest(
                "REQ001", "S001", "P001",
                100, RequestPriority.HIGH, 0);

        allocation.allocateRequest("REQ001", currentTime);

        inventory.receiveDelivery("DC001", "P001", 60);

        assertEquals(60, allocation.allocateRequest(
                "REQ001", currentTime.plusHours(1)));

        assertEquals(100, storeA.getStock("P001"));
        assertEquals(RequestStatus.FULFILLED, request.getStatus());
    }

    @Test
    void conservesTotalStockDuringAllocation() {

        inventory.updateDistributionCentreStock(
                "DC001", "P001", 80);

        inventory.updateDistributionCentreStock(
                "DC002", "P001", 70);

        inventory.updateStoreStock("S001", "P001", 20);

        registerRequest(
                "REQ001", "S001", "P001",
                100, RequestPriority.HIGH, 0);

        allocation.allocateRequest("REQ001", currentTime);

        int totalStock = centreA.getStock("P001")
                + centreB.getStock("P001")
                + storeA.getStock("P001")
                + storeB.getStock("P001");

        assertEquals(170, totalStock);
    }

    @Test
    void updatesAvailabilityIndexAfterAllocation() {

        inventory.updateDistributionCentreStock(
                "DC001", "P001", 50);

        registerRequest(
                "REQ001", "S001", "P001",
                50, RequestPriority.HIGH, 0);

        allocation.allocateRequest("REQ001", currentTime);

        assertTrue(
                inventory.findCentresWithProduct("P001").isEmpty());
    }

    @Test
    void doesNotAllocateCancelledRequest() {

        inventory.updateDistributionCentreStock(
                "DC001", "P001", 100);

        registerRequest(
                "REQ001", "S001", "P001",
                50, RequestPriority.HIGH, 0);

        requests.cancelRequest("REQ001");

        assertEquals(0, allocation.allocateRequest(
                "REQ001", currentTime));

        assertEquals(100, centreA.getStock("P001"));
    }

    @Test
    void doesNotAllocateFulfilledRequestAgain() {

        inventory.updateDistributionCentreStock(
                "DC001", "P001", 100);

        registerRequest(
                "REQ001", "S001", "P001",
                50, RequestPriority.HIGH, 0);

        allocation.allocateRequest("REQ001", currentTime);

        assertEquals(0, allocation.allocateRequest(
                "REQ001", currentTime));

        assertEquals(50, storeA.getStock("P001"));
    }

    @Test
    void cancelsRequestForRemovedProduct() {

        ReplenishmentRequest request = registerRequest(
                "REQ001", "S001", "P001",
                50, RequestPriority.HIGH, 0);

        inventory.removeProduct("P001");

        assertEquals(0, allocation.allocateRequest(
                "REQ001", currentTime));

        assertEquals(RequestStatus.CANCELLED, request.getStatus());
    }

    @Test
    void fcfsPrioritisesEarlierRequest() {

        inventory.updateDistributionCentreStock(
                "DC001", "P001", 100);

        registerRequest(
                "REQ001", "S001", "P001",
                100, RequestPriority.LOW, 0);

        registerRequest(
                "REQ002", "S002", "P001",
                100, RequestPriority.URGENT, 10);

        assertEquals(100L, allocation.allocatePendingRequests(
                AllocationStrategy.FIRST_COME_FIRST_SERVED,
                currentTime.plusMinutes(10)));

        assertEquals(100, storeA.getStock("P001"));
        assertEquals(0, storeB.getStock("P001"));
    }

    @Test
    void staticPriorityPrioritisesUrgentRequest() {

        inventory.updateDistributionCentreStock(
                "DC001", "P001", 100);

        registerRequest(
                "REQ001", "S001", "P001",
                100, RequestPriority.LOW, 0);

        registerRequest(
                "REQ002", "S002", "P001",
                100, RequestPriority.URGENT, 10);

        assertEquals(100L, allocation.allocatePendingRequests(
                AllocationStrategy.STATIC_PRIORITY,
                currentTime.plusMinutes(10)));

        assertEquals(0, storeA.getStock("P001"));
        assertEquals(100, storeB.getStock("P001"));
    }

    @Test
    void adaptivePriorityConsidersLiveStockShortages() {

        inventory.updateDistributionCentreStock(
                "DC001", "P001", 100);

        inventory.updateStoreRequirement(
                "S001", "P001", 100);

        inventory.updateStoreRequirement(
                "S002", "P001", 100);

        inventory.updateStoreStock("S001", "P001", 100);

        registerRequest(
                "REQ001", "S001", "P001",
                100, RequestPriority.HIGH, 0);

        registerRequest(
                "REQ002", "S002", "P001",
                100, RequestPriority.MEDIUM, 0);

        allocation.allocatePendingRequests(
                AllocationStrategy.ADAPTIVE_PRIORITY,
                currentTime);

        assertEquals(100, storeA.getStock("P001"));
        assertEquals(100, storeB.getStock("P001"));

        assertEquals("REQ002",
                allocation.getAllocationHistory()
                        .get(0).getRequestId());
    }

    @Test
    void adaptivePriorityRecalculatesAffectedRequests() {

        inventory.updateDistributionCentreStock(
                "DC001", "P001", 200);

        inventory.updateStoreRequirement(
                "S001", "P001", 100);

        inventory.updateStoreRequirement(
                "S002", "P001", 100);

        registerRequest(
                "REQ001", "S001", "P001",
                100, RequestPriority.URGENT, 0);

        registerRequest(
                "REQ002", "S001", "P001",
                100, RequestPriority.HIGH, 0);

        registerRequest(
                "REQ003", "S002", "P001",
                100, RequestPriority.MEDIUM, 0);

        allocation.allocatePendingRequests(
                AllocationStrategy.ADAPTIVE_PRIORITY,
                currentTime);

        List<AllocationRecord> history = allocation.getAllocationHistory();

        assertEquals(2, history.size());

        assertEquals("REQ001", history.get(0).getRequestId());
        assertEquals("REQ003", history.get(1).getRequestId());

        assertEquals(100, storeA.getStock("P001"));
        assertEquals(100, storeB.getStock("P001"));

        assertEquals(RequestStatus.PENDING,
                requests.findRequest("REQ002").getStatus());
    }

    @Test
    void unavailableProductDoesNotBlockOtherRequests() {

        inventory.updateDistributionCentreStock(
                "DC001", "P002", 100);

        ReplenishmentRequest milkRequest = registerRequest(
                "REQ001", "S001", "P001",
                100, RequestPriority.URGENT, 0);

        ReplenishmentRequest breadRequest = registerRequest(
                "REQ002", "S002", "P002",
                100, RequestPriority.LOW, 0);

        allocation.allocatePendingRequests(
                AllocationStrategy.ADAPTIVE_PRIORITY,
                currentTime);

        assertEquals(RequestStatus.PENDING,
                milkRequest.getStatus());

        assertEquals(RequestStatus.FULFILLED,
                breadRequest.getStatus());
    }

    @Test
    void emptyBatchAllocatesNothing() {

        for (AllocationStrategy strategy : AllocationStrategy.values()) {

            assertEquals(0L, allocation.allocatePendingRequests(
                    strategy, currentTime));
        }
    }

    @Test
    void recordsCorrectAllocationDetails() {

        inventory.updateDistributionCentreStock(
                "DC001", "P001", 100);

        registerRequest(
                "REQ001", "S001", "P001",
                50, RequestPriority.HIGH, 0);

        allocation.allocateRequest("REQ001", currentTime);

        AllocationRecord record = allocation.getAllocationHistory().get(0);

        assertEquals("REQ001", record.getRequestId());
        assertEquals("DC001", record.getCentreId());
        assertEquals("S001", record.getStoreId());
        assertEquals("P001", record.getProductCode());
        assertEquals(50, record.getQuantity());
        assertEquals(currentTime, record.getAllocationTime());
    }

    @Test
void historicalDemandInfluencesAdaptiveAllocation() {

    DemandService demand = new DemandService(inventory);

    allocation = new AllocationService(
            inventory, requests, demand);

    inventory.updateDistributionCentreStock(
            "DC001", "P001", 100);

    inventory.updateStoreStock("S001", "P001", 50);
    inventory.updateStoreStock("S002", "P001", 50);

    inventory.updateStoreRequirement("S001", "P001", 100);
    inventory.updateStoreRequirement("S002", "P001", 100);

    for (int i = 1; i <= 7; i++) {

        demand.recordDemand(new DemandRecord(
                "S002",
                "P001",
                currentTime.toLocalDate().minusDays(i),
                300));
    }

    ReplenishmentRequest first = registerRequest(
            "REQ001", "S001", "P001",
            100, RequestPriority.HIGH, 0);

    ReplenishmentRequest second = registerRequest(
            "REQ002", "S002", "P001",
            100, RequestPriority.HIGH, 0);

    allocation.allocatePendingRequests(
            AllocationStrategy.ADAPTIVE_PRIORITY,
            currentTime);

    assertEquals(RequestStatus.PENDING, first.getStatus());

    assertEquals(RequestStatus.FULFILLED, second.getStatus());

    assertEquals("REQ002",
            allocation.getAllocationHistory()
                    .get(0).getRequestId());

    assertEquals(100.0,
            second.getExpectedDemand(), 0.000001);
}
}
