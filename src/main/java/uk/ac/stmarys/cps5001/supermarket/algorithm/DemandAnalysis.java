package uk.ac.stmarys.cps5001.supermarket.algorithm;

import uk.ac.stmarys.cps5001.supermarket.model.DemandStatistics;

import java.time.LocalDate;
import java.util.NavigableMap;
import java.util.OptionalDouble;
import java.time.DayOfWeek;
import java.time.Month;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;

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

    public static double calculateHighDemandFrequency(
            NavigableMap<LocalDate, Long> history,
            long threshold) {

        if (threshold <= 0) {
            throw new IllegalArgumentException(
                    "Demand threshold must be positive.");
        }

        int totalDays = 0;
        int highDemandDays = 0;

        for (long quantity : history.values()) {

            totalDays++;

            if (quantity >= threshold) {
                highDemandDays++;
            }
        }

        if (totalDays == 0) {
            return 0.0;
        }

        return highDemandDays / (double) totalDays;
    }

    public static Map<DayOfWeek, Double> calculateWeeklyPattern(
            NavigableMap<LocalDate, Long> history) {

        return calculatePeriodicPattern(
                history,
                DayOfWeek.class,
                LocalDate::getDayOfWeek);
    }

    public static Map<Month, Double> calculateMonthlyPattern(
            NavigableMap<LocalDate, Long> history) {

        return calculatePeriodicPattern(
                history,
                Month.class,
                LocalDate::getMonth);
    }

    private static <E extends Enum<E>> Map<E, Double> calculatePeriodicPattern(
            NavigableMap<LocalDate, Long> history,
            Class<E> enumType,
            Function<LocalDate, E> classifier) {

        Map<E, Long> totals = new EnumMap<>(enumType);
        Map<E, Integer> counts = new EnumMap<>(enumType);

        for (Map.Entry<LocalDate, Long> entry : history.entrySet()) {

            E period = classifier.apply(entry.getKey());

            totals.merge(
                    period,
                    entry.getValue(),
                    Math::addExact);

            counts.merge(period, 1, Integer::sum);
        }

        Map<E, Double> averages = new EnumMap<>(enumType);

        for (E period : totals.keySet()) {

            double average = totals.get(period)
                    / (double) counts.get(period);

            averages.put(period, average);
        }

        return averages;
    }

    public static boolean isDemandSpike(
            NavigableMap<LocalDate, Long> history,
            LocalDate date,
            int baselineDays,
            double multiplier,
            int minimumObservations) {

        if (date == null
                || baselineDays <= 0
                || !Double.isFinite(multiplier)
                || multiplier <= 1
                || minimumObservations <= 0
                || minimumObservations > baselineDays) {

            throw new IllegalArgumentException(
                    "Invalid spike detection parameters.");
        }

        Long currentDemand = history.get(date);

        if (currentDemand == null) {
            return false;
        }

        LocalDate baselineStart = date.minusDays(baselineDays);

        LocalDate baselineEnd = date.minusDays(1);

        DemandStatistics baseline = calculateStatistics(
                history.subMap(
                        baselineStart, true,
                        baselineEnd, true));

        if (baseline.observationCount() < minimumObservations) {
            return false;
        }

        if (baseline.averageDemand() == 0) {
            return currentDemand > 0;
        }

        return currentDemand >= baseline.averageDemand() * multiplier;
    }
}