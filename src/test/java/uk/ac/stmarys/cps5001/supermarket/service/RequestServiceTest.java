package uk.ac.stmarys.cps5001.supermarket.service;

import uk.ac.stmarys.cps5001.supermarket.model.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class RequestServiceTest {

        private InventoryService inventory;
        private RequestService requestService;

        private LocalDateTime requestTime;

        @BeforeEach
        void setUp() {

                inventory = new InventoryService();

                Supplier supplier = new Supplier(
                                "SUP001", "Test Supplier", "test@example.com");

                Product milk = new Product(
                                "P001", "Milk", "Dairy", supplier);

                Store store = new Store("S001", "London Store");

                inventory.addProduct(milk);
                inventory.addStore(store);

                requestService = new RequestService(inventory);

                requestTime = LocalDateTime.of(2026, 11, 26, 9, 0);
        }

        private ReplenishmentRequest createRequest(
                        String requestId,
                        RequestPriority priority,
                        int deadlineHours) {

                return new ReplenishmentRequest(
                                requestId,
                                "S001",
                                "P001",
                                100,
                                20,
                                80.0,
                                priority,
                                requestTime,
                                requestTime.plusHours(deadlineHours));
        }

        @Test
        void testRegisterRequest() {

                ReplenishmentRequest request = createRequest("REQ001", RequestPriority.HIGH, 4);

                assertTrue(requestService.registerRequest(request));

                assertEquals(request,
                                requestService.findRequest("REQ001"));

                assertEquals(1,
                                requestService.getPendingRequestCount());

                assertEquals(RequestStatus.PENDING, request.getStatus());
        }

        @Test
        void testDuplicateRequest() {

                ReplenishmentRequest first = createRequest("REQ001", RequestPriority.HIGH, 4);

                ReplenishmentRequest second = createRequest("REQ001", RequestPriority.LOW, 6);

                assertTrue(requestService.registerRequest(first));
                assertFalse(requestService.registerRequest(second));

                assertEquals(1,
                                requestService.getPendingRequestCount());

                assertEquals(first,
                                requestService.findRequest("REQ001"));
        }

        @Test
        void testUnknownStore() {

                ReplenishmentRequest request = new ReplenishmentRequest(
                                "REQ001", "UNKNOWN", "P001",
                                100, 20, 80.0, RequestPriority.HIGH,
                                requestTime, requestTime.plusHours(4));

                assertThrows(IllegalArgumentException.class,
                                () -> requestService.registerRequest(request));

                assertEquals(0, requestService.getPendingRequestCount());
                assertNull(requestService.findRequest("REQ001"));
        }

        @Test
        void testUnknownProduct() {

                ReplenishmentRequest request = new ReplenishmentRequest(
                                "REQ001", "S001", "UNKNOWN",
                                100, 20, 80.0, RequestPriority.HIGH,
                                requestTime, requestTime.plusHours(4));

                assertThrows(IllegalArgumentException.class,
                                () -> requestService.registerRequest(request));

                assertEquals(0, requestService.getPendingRequestCount());
                assertNull(requestService.findRequest("REQ001"));
        }

        @Test
        void testEmptyQueue() {

                assertNull(requestService.peekNextRequest());
                assertEquals(0, requestService.getPendingRequestCount());
        }

        @Test
        void testHighestPriorityFirst() {

                ReplenishmentRequest low = createRequest("REQ001", RequestPriority.LOW, 2);

                ReplenishmentRequest urgent = createRequest("REQ002", RequestPriority.URGENT, 6);

                ReplenishmentRequest high = createRequest("REQ003", RequestPriority.HIGH, 4);

                requestService.registerRequest(low);
                requestService.registerRequest(urgent);
                requestService.registerRequest(high);

                assertEquals(urgent, requestService.peekNextRequest());
        }

        @Test
        void testEarliestDeadlineFirst() {

                ReplenishmentRequest later = createRequest("REQ001", RequestPriority.HIGH, 6);

                ReplenishmentRequest earlier = createRequest("REQ002", RequestPriority.HIGH, 2);

                requestService.registerRequest(later);
                requestService.registerRequest(earlier);

                assertEquals(earlier, requestService.peekNextRequest());
        }

        @Test
        void testEarliestRequestTimeFirst() {

                LocalDateTime deadline = requestTime.plusHours(6);

                ReplenishmentRequest later = new ReplenishmentRequest(
                                "REQ001", "S001", "P001",
                                100, 20, 80.0, RequestPriority.HIGH,
                                requestTime.plusHours(1), deadline);

                ReplenishmentRequest earlier = new ReplenishmentRequest(
                                "REQ002", "S001", "P001",
                                100, 20, 80.0, RequestPriority.HIGH,
                                requestTime, deadline);

                requestService.registerRequest(later);
                requestService.registerRequest(earlier);

                assertEquals(earlier, requestService.peekNextRequest());
        }

        @Test
        void testRequestIdTieBreaker() {

                ReplenishmentRequest second = createRequest("REQ002", RequestPriority.HIGH, 4);

                ReplenishmentRequest first = createRequest("REQ001", RequestPriority.HIGH, 4);

                requestService.registerRequest(second);
                requestService.registerRequest(first);

                assertEquals(first, requestService.peekNextRequest());
        }

        @Test
        void testIncreasePriority() {

                ReplenishmentRequest high = createRequest("REQ001", RequestPriority.HIGH, 4);

                ReplenishmentRequest low = createRequest("REQ002", RequestPriority.LOW, 4);

                requestService.registerRequest(high);
                requestService.registerRequest(low);

                assertEquals(high, requestService.peekNextRequest());

                assertTrue(requestService.updateRequestPriority(
                                "REQ002", RequestPriority.URGENT));

                assertEquals(low, requestService.peekNextRequest());
                assertEquals(RequestPriority.URGENT, low.getPriority());
                assertEquals(2, requestService.getPendingRequestCount());
        }

        @Test
        void testDecreasePriority() {

                ReplenishmentRequest urgent = createRequest("REQ001", RequestPriority.URGENT, 4);

                ReplenishmentRequest high = createRequest("REQ002", RequestPriority.HIGH, 4);

                requestService.registerRequest(urgent);
                requestService.registerRequest(high);

                assertEquals(urgent, requestService.peekNextRequest());

                requestService.updateRequestPriority(
                                "REQ001", RequestPriority.LOW);

                assertEquals(high, requestService.peekNextRequest());
                assertEquals(2, requestService.getPendingRequestCount());
        }

        @Test
        void testInvalidPriorityUpdate() {

                ReplenishmentRequest request = createRequest("REQ001", RequestPriority.HIGH, 4);

                requestService.registerRequest(request);

                assertThrows(IllegalArgumentException.class,
                                () -> requestService.updateRequestPriority(
                                                "REQ001", null));

                assertEquals(request, requestService.peekNextRequest());
                assertEquals(RequestPriority.HIGH, request.getPriority());
                assertEquals(1, requestService.getPendingRequestCount());
        }

        @Test
        void testUpdateExpectedDemand() {

                ReplenishmentRequest request = createRequest("REQ001", RequestPriority.HIGH, 4);

                requestService.registerRequest(request);

                assertTrue(requestService.updateExpectedDemand(
                                "REQ001", 150.0));

                assertEquals(150.0, request.getExpectedDemand());
        }

        @Test
        void testPartialFulfilment() {

                ReplenishmentRequest request = createRequest("REQ001", RequestPriority.HIGH, 4);

                requestService.registerRequest(request);

                assertTrue(requestService.fulfilRequest("REQ001", 40));

                assertEquals(40, request.getFulfilledQuantity());
                assertEquals(60, request.getRemainingQuantity());

                assertEquals(RequestStatus.PARTIALLY_FULFILLED,
                                request.getStatus());

                assertEquals(1, requestService.getPendingRequestCount());
                assertEquals(request, requestService.peekNextRequest());
        }

        @Test
        void testCompleteFulfilment() {

                ReplenishmentRequest request = createRequest("REQ001", RequestPriority.HIGH, 4);

                requestService.registerRequest(request);

                requestService.fulfilRequest("REQ001", 40);
                requestService.fulfilRequest("REQ001", 60);

                assertEquals(100, request.getFulfilledQuantity());
                assertEquals(0, request.getRemainingQuantity());
                assertEquals(RequestStatus.FULFILLED, request.getStatus());

                assertEquals(0, requestService.getPendingRequestCount());
                assertNull(requestService.peekNextRequest());

                assertEquals(request, requestService.findRequest("REQ001"));
        }

        @Test
        void testExcessiveFulfilment() {

                ReplenishmentRequest request = createRequest("REQ001", RequestPriority.HIGH, 4);

                requestService.registerRequest(request);

                assertThrows(IllegalArgumentException.class,
                                () -> requestService.fulfilRequest("REQ001", 101));

                assertEquals(0, request.getFulfilledQuantity());
                assertEquals(RequestStatus.PENDING, request.getStatus());
                assertEquals(1, requestService.getPendingRequestCount());
        }

        @Test
        void testCancellation() {

                ReplenishmentRequest request = createRequest("REQ001", RequestPriority.HIGH, 4);

                requestService.registerRequest(request);

                assertTrue(requestService.cancelRequest("REQ001"));

                assertEquals(RequestStatus.CANCELLED, request.getStatus());
                assertEquals(0, requestService.getPendingRequestCount());
                assertNull(requestService.peekNextRequest());

                assertEquals(request, requestService.findRequest("REQ001"));
        }

        @Test
        void testCancelPartiallyFulfilledRequest() {

                ReplenishmentRequest request = createRequest("REQ001", RequestPriority.HIGH, 4);

                requestService.registerRequest(request);
                requestService.fulfilRequest("REQ001", 40);
                requestService.cancelRequest("REQ001");

                assertEquals(RequestStatus.CANCELLED, request.getStatus());
                assertEquals(40, request.getFulfilledQuantity());
                assertEquals(60, request.getRemainingQuantity());

                assertEquals(0, requestService.getPendingRequestCount());
        }

        @Test
        void testCannotModifyCancelledRequest() {

                ReplenishmentRequest request = createRequest("REQ001", RequestPriority.HIGH, 4);

                requestService.registerRequest(request);
                requestService.cancelRequest("REQ001");

                assertFalse(requestService.fulfilRequest("REQ001", 20));

                assertFalse(requestService.updateRequestPriority(
                                "REQ001", RequestPriority.URGENT));

                assertFalse(requestService.updateExpectedDemand(
                                "REQ001", 200.0));

                assertFalse(requestService.cancelRequest("REQ001"));
        }

        @Test
        void testCannotModifyFulfilledRequest() {

                ReplenishmentRequest request = createRequest("REQ001", RequestPriority.HIGH, 4);

                requestService.registerRequest(request);
                requestService.fulfilRequest("REQ001", 100);

                assertFalse(requestService.fulfilRequest("REQ001", 10));
                assertFalse(requestService.cancelRequest("REQ001"));

                assertFalse(requestService.updateRequestPriority(
                                "REQ001", RequestPriority.URGENT));

                assertFalse(requestService.updateExpectedDemand(
                                "REQ001", 200.0));
        }
}