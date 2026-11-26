package uk.ac.stmarys.cps5001.supermarket.algorithm;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import uk.ac.stmarys.cps5001.supermarket.model.*;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class AdaptivePriorityScorerTest {

    private Store store;
    private LocalDateTime currentTime;

    private static final double TOLERANCE = 0.000001;

    @BeforeEach
    void setUp() {

        store = new Store("S001", "London Store");

        store.setStock("P001", 20);
        store.setStockRequirement("P001", 100);

        currentTime = LocalDateTime.of(
                2026, 11, 26, 9, 0);
    }

    private ReplenishmentRequest createRequest(
            RequestPriority priority,
            double expectedDemand,
            int deadlineHours) {

        return new ReplenishmentRequest(
                "REQ001",
                "S001",
                "P001",
                100,
                20,
                expectedDemand,
                priority,
                currentTime,
                currentTime.plusHours(deadlineHours));
    }

    @Test
    void calculatesCorrectWeightedScore() {

        ReplenishmentRequest request = createRequest(
                RequestPriority.HIGH, 80, 6);

        double score = AdaptivePriorityScorer.calculateScore(
                request, store, currentTime);

        assertEquals(78.75, score, TOLERANCE);
    }

    @Test
    void higherPriorityIncreasesScore() {

        ReplenishmentRequest low = createRequest(
                RequestPriority.LOW, 80, 6);

        ReplenishmentRequest urgent = createRequest(
                RequestPriority.URGENT, 80, 6);

        assertTrue(
                AdaptivePriorityScorer.calculateScore(
                        urgent, store, currentTime)
                >
                AdaptivePriorityScorer.calculateScore(
                        low, store, currentTime));
    }

    @Test
    void receivingStockReducesScore() {

        ReplenishmentRequest request = createRequest(
                RequestPriority.HIGH, 80, 6);

        double before = AdaptivePriorityScorer.calculateScore(
                request, store, currentTime);

        store.setStock("P001", 90);

        double after = AdaptivePriorityScorer.calculateScore(
                request, store, currentTime);

        assertTrue(after < before);
    }

    @Test
    void increasedExpectedDemandRaisesScore() {

        ReplenishmentRequest request = createRequest(
                RequestPriority.HIGH, 40, 6);

        double before = AdaptivePriorityScorer.calculateScore(
                request, store, currentTime);

        request.setExpectedDemand(200);

        double after = AdaptivePriorityScorer.calculateScore(
                request, store, currentTime);

        assertTrue(after > before);
    }

    @Test
    void approachingDeadlineIncreasesScore() {

        ReplenishmentRequest request = createRequest(
                RequestPriority.HIGH, 80, 24);

        double before = AdaptivePriorityScorer.calculateScore(
                request, store, currentTime);

        double after = AdaptivePriorityScorer.calculateScore(
                request, store, currentTime.plusHours(20));

        assertTrue(after > before);
    }

    @Test
    void overdueDeadlineScoreIsCapped() {

        ReplenishmentRequest request = createRequest(
                RequestPriority.HIGH, 80, 6);

        double atDeadline = AdaptivePriorityScorer.calculateScore(
                request, store, currentTime.plusHours(6));

        double overdue = AdaptivePriorityScorer.calculateScore(
                request, store, currentTime.plusHours(48));

        assertEquals(atDeadline, overdue, TOLERANCE);
    }

    @Test
    void partialFulfilmentReducesScore() {

        ReplenishmentRequest request = createRequest(
                RequestPriority.HIGH, 80, 6);

        double before = AdaptivePriorityScorer.calculateScore(
                request, store, currentTime);

        request.fulfil(50);

        double after = AdaptivePriorityScorer.calculateScore(
                request, store, currentTime);

        assertEquals(5.0, before - after, TOLERANCE);
    }

    @Test
    void handlesZeroDemandAndRequirement() {

        store.setStockRequirement("P001", 0);

        ReplenishmentRequest request = createRequest(
                RequestPriority.LOW, 0, 48);

        double score = AdaptivePriorityScorer.calculateScore(
                request, store, currentTime);

        assertEquals(17.5, score, TOLERANCE);
        assertTrue(Double.isFinite(score));
    }

    @Test
    void maximumScoreIsOneHundred() {

        store.setStock("P001", 0);

        ReplenishmentRequest request = createRequest(
                RequestPriority.URGENT, 100, 0);

        double score = AdaptivePriorityScorer.calculateScore(
                request, store, currentTime);

        assertEquals(100.0, score, TOLERANCE);
    }
}