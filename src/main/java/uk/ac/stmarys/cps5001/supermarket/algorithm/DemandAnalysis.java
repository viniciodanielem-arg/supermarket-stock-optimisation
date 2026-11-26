package uk.ac.stmarys.cps5001.supermarket.algorithm;

import uk.ac.stmarys.cps5001.supermarket.model.DemandStatistics;

import java.time.LocalDate;
import java.util.NavigableMap;
import java.util.OptionalDouble;

public class DemandAnalysis {

    public static DemandStatistics calculateStatistics(
            NavigableMap<LocalDate, Long> history) {

        if (history.isEmpty()) {
            return new DemandStatistics(
                    0, 0.0, 0, 0, 0);
        }

        long total = 0;
        long minimum = Long.MAX_VALUE;
        long maximum = Long.MIN_VALUE;

        int count = 0;

        for (long quantity : history.values()) {

            total = Math.addExact(total, quantity);

            minimum = Math.min(minimum, quantity);

            maximum = Math.max(maximum, quantity);

            count++;
        }

        double average = total / (double) count;

        return new DemandStatistics(
                total,
                average,
                minimum,
                maximum,
                count);
    }

    public static double calculateMovingAverage(
            NavigableMap<LocalDate, Long> history,
            LocalDate endDate,
            int windowDays) {

        if (endDate == null) {
            throw new IllegalArgumentException(
                    "End date is required.");
        }

        if (windowDays <= 0) {
            throw new IllegalArgumentException(
                    "Window size must be positive.");
        }

        LocalDate startDate = endDate.minusDays(windowDays - 1L);

        NavigableMap<LocalDate, Long> recentHistory = history.subMap(
                startDate, true,
                endDate, true);

        DemandStatistics statistics = calculateStatistics(recentHistory);

        return statistics.averageDemand();
    }

    public static OptionalDouble calculateDemandGrowth(
            NavigableMap<LocalDate, Long> history,
            LocalDate endDate,
            int windowDays) {

        if (endDate == null) {
            throw new IllegalArgumentException(
                    "End date is required.");
        }

        if (windowDays <= 0) {
            throw new IllegalArgumentException(
                    "Window size must be positive.");
        }

        LocalDate recentStart = endDate.minusDays(windowDays - 1L);

        LocalDate previousEnd = recentStart.minusDays(1);

        LocalDate previousStart = previousEnd.minusDays(windowDays - 1L);

        DemandStatistics recent = calculateStatistics(
                history.subMap(
                        recentStart, true,
                        endDate, true));

        DemandStatistics previous = calculateStatistics(
                history.subMap(
                        previousStart, true,
                        previousEnd, true));

        if (recent.observationCount() == 0
                || previous.observationCount() == 0
                || previous.averageDemand() == 0) {

            return OptionalDouble.empty();
        }

        double growth = (recent.averageDemand()
                - previous.averageDemand())
                / previous.averageDemand() * 100;

        return OptionalDouble.of(growth);
    }
}