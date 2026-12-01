package uk.ac.stmarys.cps5001.supermarket.benchmark;

import uk.ac.stmarys.cps5001.supermarket.model.*;
import uk.ac.stmarys.cps5001.supermarket.algorithm.AllocationStrategy;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AllocationMetricsTest {

    @Test
    void initialFulfilmentIsZero() {

        BenchmarkScenario scenario =
                WorkloadGenerator.generate(
                        100, 5, 10, 500, 42L);

        AllocationMetrics metrics =
                AllocationMetrics.calculate(scenario);

        assertEquals(0, metrics.fulfilledUnits());

        assertEquals(0.0,
                metrics.fulfilmentPercentage());

        assertEquals(500,
                metrics.unfulfilledRequests());
    }

    @Test
    void calculatesWeightedFulfilment() {

        BenchmarkScenario scenario =
                WorkloadGenerator.generate(
                        1, 1, 1, 0, 42L);

        scenario.inventory()
                .updateDistributionCentreStock(
                        "DC1", "P1", 100);

        ReplenishmentRequest low =
                new ReplenishmentRequest(
                        "REQ1", "S1", "P1",
                        100, 0, 100,
                        RequestPriority.LOW,
                        scenario.evaluationTime(),
                        scenario.evaluationTime().plusHours(2));

        ReplenishmentRequest urgent =
                new ReplenishmentRequest(
                        "REQ2", "S1", "P1",
                        100, 0, 100,
                        RequestPriority.URGENT,
                        scenario.evaluationTime(),
                        scenario.evaluationTime().plusHours(2));

        scenario.requests().registerRequest(low);
        scenario.requests().registerRequest(urgent);

        scenario.allocation().allocatePendingRequests(
                AllocationStrategy.STATIC_PRIORITY,
                scenario.evaluationTime());

        AllocationMetrics metrics =
                AllocationMetrics.calculate(scenario);

        assertEquals(100, metrics.fulfilledUnits());

        assertEquals(50.0,
                metrics.fulfilmentPercentage(), 0.001);

        assertEquals(80.0,
                metrics.weightedFulfilmentPercentage(),
                0.001);

        assertEquals(100.0,
                metrics.urgentFulfilmentPercentage(),
                0.001);
    }

    @Test
    void requestCountsMatchWorkloadSize() {

        BenchmarkScenario scenario =
                WorkloadGenerator.generate(
                        100, 5, 10, 500, 42L);

        scenario.allocation().allocatePendingRequests(
                AllocationStrategy.ADAPTIVE_PRIORITY,
                scenario.evaluationTime());

        AllocationMetrics metrics =
                AllocationMetrics.calculate(scenario);

        int total =
                metrics.fullyFulfilledRequests()
                + metrics.partiallyFulfilledRequests()
                + metrics.unfulfilledRequests();

        assertEquals(500, total);
    }

    @Test
    void allocationDoesNotIncreaseShortages() {

        BenchmarkScenario scenario =
                WorkloadGenerator.generate(
                        100, 5, 10, 500, 42L);

        long before =
                AllocationMetrics.calculateStockShortage(
                        scenario);

        scenario.allocation().allocatePendingRequests(
                AllocationStrategy.ADAPTIVE_PRIORITY,
                scenario.evaluationTime());

        long after =
                AllocationMetrics.calculateStockShortage(
                        scenario);

        assertTrue(after <= before);
    }

    @Test
    void handlesEmptyRequestWorkload() {

        BenchmarkScenario scenario =
                WorkloadGenerator.generate(
                        100, 5, 10, 0, 42L);

        AllocationMetrics metrics =
                AllocationMetrics.calculate(scenario);

        assertEquals(0, metrics.requestedUnits());
        assertEquals(0, metrics.fulfilledUnits());

        assertEquals(0.0,
                metrics.fulfilmentPercentage());

        assertEquals(0.0,
                metrics.weightedFulfilmentPercentage());
    }
}
