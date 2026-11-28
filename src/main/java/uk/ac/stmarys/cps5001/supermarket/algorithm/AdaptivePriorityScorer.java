package uk.ac.stmarys.cps5001.supermarket.algorithm;

import uk.ac.stmarys.cps5001.supermarket.model.*;

import java.time.Duration;
import java.time.LocalDateTime;

public class AdaptivePriorityScorer {

    private static final double PRIORITY_WEIGHT = 0.30;
    private static final double SHORTAGE_WEIGHT = 0.25;
    private static final double DEMAND_WEIGHT = 0.20;
    private static final double DEADLINE_WEIGHT = 0.15;
    private static final double QUANTITY_WEIGHT = 0.10;

    private static final double DEADLINE_WINDOW_HOURS = 24.0;

    // Original method, preserved for compatibility
    public static double calculateScore(
            ReplenishmentRequest request,
            Store store,
            LocalDateTime currentTime) {

        return calculateScore(
                request,
                store,
                currentTime,
                request.getExpectedDemand());
    }

    // Overloaded method supporting historical demand
    public static double calculateScore(
            ReplenishmentRequest request,
            Store store,
            LocalDateTime currentTime,
            double effectiveDemand) {

        String productCode = request.getProductCode();

        int currentStock = store.getStock(productCode);

        int requiredStock =
                store.getStockRequirement(productCode);

        double priorityScore = calculatePriorityScore(request);

        double shortageScore = calculateShortageScore(
                currentStock, requiredStock);

        double demandScore = calculateDemandScore(
                currentStock, effectiveDemand);

        double deadlineScore = calculateDeadlineScore(
                request, currentTime);

        double quantityScore = calculateQuantityScore(request);

        return 100 * (
                PRIORITY_WEIGHT * priorityScore
                + SHORTAGE_WEIGHT * shortageScore
                + DEMAND_WEIGHT * demandScore
                + DEADLINE_WEIGHT * deadlineScore
                + QUANTITY_WEIGHT * quantityScore
        );
    }

    private static double calculatePriorityScore(
            ReplenishmentRequest request) {

        return request.getPriority().getWeight()
                / (double) RequestPriority.URGENT.getWeight();
    }

    private static double calculateShortageScore(
            int currentStock, int requiredStock) {

        if (requiredStock == 0) {
            return 0.0;
        }

        int shortage = Math.max(
                0, requiredStock - currentStock);

        return shortage / (double) requiredStock;
    }

    private static double calculateDemandScore(
            int currentStock, double expectedDemand) {

        if (expectedDemand == 0) {
            return 0.0;
        }

        double unmetDemand = Math.max(
                0, expectedDemand - currentStock);

        return unmetDemand / expectedDemand;
    }

    private static double calculateDeadlineScore(
            ReplenishmentRequest request,
            LocalDateTime currentTime) {

        double hoursRemaining = Duration.between(
                currentTime,
                request.getDeadline()).toSeconds() / 3600.0;

        double score =
                1.0 - hoursRemaining / DEADLINE_WINDOW_HOURS;

        return Math.max(0.0, Math.min(1.0, score));
    }

    private static double calculateQuantityScore(
            ReplenishmentRequest request) {

        return request.getRemainingQuantity()
                / (double) request.getRequestedQuantity();
    }
}
