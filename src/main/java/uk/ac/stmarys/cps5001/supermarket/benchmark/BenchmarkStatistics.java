package uk.ac.stmarys.cps5001.supermarket.benchmark;

import java.util.Arrays;

public record BenchmarkStatistics(
        double mean,
        double median,
        double minimum,
        double maximum,
        double standardDeviation) {

    public static BenchmarkStatistics calculate(
            double[] measurements) {

        if (measurements.length == 0) {
            throw new IllegalArgumentException(
                    "Measurements cannot be empty.");
        }

        double[] sorted = measurements.clone();

        Arrays.sort(sorted);

        double total = 0;

        for (double measurement : sorted) {
            total += measurement;
        }

        double mean = total / sorted.length;

        double median;

        int middle = sorted.length / 2;

        if (sorted.length % 2 == 0) {

            median = (sorted[middle - 1]
                    + sorted[middle]) / 2.0;

        } else {
            median = sorted[middle];
        }

        double squaredDifferences = 0;

        for (double measurement : sorted) {

            double difference = measurement - mean;

            squaredDifferences += difference * difference;
        }

        double standardDeviation = Math.sqrt(
                squaredDifferences / sorted.length);

        return new BenchmarkStatistics(
                mean,
                median,
                sorted[0],
                sorted[sorted.length - 1],
                standardDeviation);
    }
}
