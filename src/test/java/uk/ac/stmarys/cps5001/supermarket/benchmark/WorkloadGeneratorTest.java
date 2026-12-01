package uk.ac.stmarys.cps5001.supermarket.benchmark;

import uk.ac.stmarys.cps5001.supermarket.model.*;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WorkloadGeneratorTest {

    @Test
    void generatesCorrectWorkloadSize() {

        BenchmarkScenario scenario =
                WorkloadGenerator.generate(
                        100, 5, 10, 500, 42L);

        assertEquals(100,
                scenario.inventory().getProducts().size());

        assertEquals(5,
                scenario.inventory()
                        .getDistributionCentres().size());

        assertEquals(10,
                scenario.inventory().getStores().size());

        assertEquals(500,
                scenario.requests().getRequests().size());

        assertEquals(500,
                scenario.requests().getPendingRequestCount());
    }

    @Test
    void sameSeedProducesIdenticalCentreStock() {

        BenchmarkScenario first =
                WorkloadGenerator.generate(
                        100, 5, 10, 500, 42L);

        BenchmarkScenario second =
                WorkloadGenerator.generate(
                        100, 5, 10, 500, 42L);

        for (DistributionCentre centre
                : first.inventory().getDistributionCentres()) {

            DistributionCentre matchingCentre =
                    second.inventory().findDistributionCentre(
                            centre.getLocationId());

            assertEquals(
                    centre.getInventory(),
                    matchingCentre.getInventory());
        }
    }

    @Test
    void sameSeedProducesIdenticalRequests() {

        BenchmarkScenario first =
                WorkloadGenerator.generate(
                        100, 5, 10, 500, 42L);

        BenchmarkScenario second =
                WorkloadGenerator.generate(
                        100, 5, 10, 500, 42L);

        for (ReplenishmentRequest request
                : first.requests().getRequests()) {

            ReplenishmentRequest matching =
                    second.requests().findRequest(
                            request.getRequestId());

            assertNotNull(matching);

            assertEquals(request.getStoreId(),
                    matching.getStoreId());

            assertEquals(request.getProductCode(),
                    matching.getProductCode());

            assertEquals(request.getRequestedQuantity(),
                    matching.getRequestedQuantity());

            assertEquals(request.getStockAtRequest(),
                    matching.getStockAtRequest());

            assertEquals(request.getExpectedDemand(),
                    matching.getExpectedDemand());

            assertEquals(request.getPriority(),
                    matching.getPriority());

            assertEquals(request.getRequestTime(),
                    matching.getRequestTime());

            assertEquals(request.getDeadline(),
                    matching.getDeadline());
        }
    }

    @Test
    void sameSeedProducesIdenticalStoreStockAndDemand() {

        BenchmarkScenario first =
                WorkloadGenerator.generate(
                        100, 5, 10, 500, 42L);

        BenchmarkScenario second =
                WorkloadGenerator.generate(
                        100, 5, 10, 500, 42L);

        for (Store store : first.inventory().getStores()) {

            Store matching =
                    second.inventory().findStore(
                            store.getLocationId());

            assertEquals(store.getInventory(),
                    matching.getInventory());

            assertEquals(store.getStockRequirements(),
                    matching.getStockRequirements());
        }

        assertEquals(
                first.demand().getTrackedStoreProducts(),
                second.demand().getTrackedStoreProducts());

        for (StoreProductKey key
                : first.demand().getTrackedStoreProducts()) {

            assertEquals(
                    first.demand().getDemandHistory(
                            key.storeId(), key.productCode()),

                    second.demand().getDemandHistory(
                            key.storeId(), key.productCode()));
        }
    }

    @Test
    void scenariosAreIndependent() {

        BenchmarkScenario first =
                WorkloadGenerator.generate(
                        100, 5, 10, 500, 42L);

        BenchmarkScenario second =
                WorkloadGenerator.generate(
                        100, 5, 10, 500, 42L);

        int originalStock = second.inventory()
                .findDistributionCentre("DC1")
                .getStock("P1");

        first.inventory().updateDistributionCentreStock(
                "DC1", "P1", originalStock + 100);

        assertEquals(originalStock,
                second.inventory()
                        .findDistributionCentre("DC1")
                        .getStock("P1"));
    }

    @Test
    void supportsWorkloadsWithoutRequests() {

        BenchmarkScenario scenario =
                WorkloadGenerator.generate(
                        100, 5, 10, 0, 42L);

        assertEquals(0,
                scenario.requests().getPendingRequestCount());

        assertTrue(
                scenario.demand()
                        .getTrackedStoreProducts().isEmpty());
    }

    @Test
    void rejectsInvalidWorkloadSizes() {

        assertThrows(
                IllegalArgumentException.class,
                () -> WorkloadGenerator.generate(
                        0, 5, 10, 500, 42L));

        assertThrows(
                IllegalArgumentException.class,
                () -> WorkloadGenerator.generate(
                        100, 5, 10, -1, 42L));
    }
}