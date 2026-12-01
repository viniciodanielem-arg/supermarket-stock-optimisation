package uk.ac.stmarys.cps5001.supermarket.benchmark;

import uk.ac.stmarys.cps5001.supermarket.model.*;

public record AllocationMetrics(
        long requestedUnits,
        long fulfilledUnits,
        double fulfilmentPercentage,
        double weightedFulfilmentPercentage,
        double urgentFulfilmentPercentage,
        int fullyFulfilledRequests,
        int partiallyFulfilledRequests,
        int unfulfilledRequests,
        long remainingStockShortage) {

    public static AllocationMetrics calculate(
            BenchmarkScenario scenario) {

        long requestedUnits = 0;
        long fulfilledUnits = 0;

        long weightedRequested = 0;
        long weightedFulfilled = 0;

        long urgentRequested = 0;
        long urgentFulfilled = 0;

        int fullyFulfilled = 0;
        int partiallyFulfilled = 0;
        int unfulfilled = 0;

        for (ReplenishmentRequest request
                : scenario.requests().getRequests()) {

            int requested =
                    request.getRequestedQuantity();

            int fulfilled =
                    request.getFulfilledQuantity();

            int weight =
                    request.getPriority().getWeight();

            requestedUnits += requested;
            fulfilledUnits += fulfilled;

            weightedRequested += (long) requested * weight;
            weightedFulfilled += (long) fulfilled * weight;

            if (request.getPriority()
                    == RequestPriority.URGENT) {

                urgentRequested += requested;
                urgentFulfilled += fulfilled;
            }

            if (fulfilled == requested) {
                fullyFulfilled++;
            } else if (fulfilled > 0) {
                partiallyFulfilled++;
            } else {
                unfulfilled++;
            }
        }

        return new AllocationMetrics(
                requestedUnits,
                fulfilledUnits,
                percentage(fulfilledUnits, requestedUnits),
                percentage(weightedFulfilled,
                        weightedRequested),
                percentage(urgentFulfilled, urgentRequested),
                fullyFulfilled,
                partiallyFulfilled,
                unfulfilled,
                calculateStockShortage(scenario));
    }

    public static long calculateStockShortage(
            BenchmarkScenario scenario) {

        long totalShortage = 0;

        for (Store store
                : scenario.inventory().getStores()) {

            for (String productCode
                    : store.getStockRequirements().keySet()) {

                totalShortage +=
                        store.getStockShortage(productCode);
            }
        }

        return totalShortage;
    }

    private static double percentage(
            long numerator, long denominator) {

        if (denominator == 0) {
            return 0.0;
        }

        return 100.0 * numerator / denominator;
    }
}
