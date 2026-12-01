package uk.ac.stmarys.cps5001.supermarket.benchmark;

import uk.ac.stmarys.cps5001.supermarket.algorithm.AllocationStrategy;
import uk.ac.stmarys.cps5001.supermarket.model.*;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AllocationBenchmark {

    private static final long[] SEEDS = {
            42L, 123L, 456L
    };

    private static final int REPETITIONS = 3;

    private record Workload(
            String name,
            int products,
            int centres,
            int stores,
            int requests) {
    }

    private record RunResult(
            double executionTimeMs,
            long initialShortage,
            AllocationMetrics metrics) {
    }

    public static void main(String[] args)
            throws IOException {

        Workload[] workloads = {
                new Workload("Small", 100, 5, 10, 500),
                new Workload("Medium", 500, 10, 50, 2500),
                new Workload("Large", 1000, 20, 100, 10000)
        };

        Path outputDirectory =
                Path.of("docs", "benchmarks");

        Files.createDirectories(outputDirectory);

        Path outputFile = outputDirectory.resolve(
                "allocation-benchmark-results.csv");

        System.out.println("ALLOCATION BENCHMARK");
        System.out.println("====================");

        warmUp();

        try (PrintWriter writer = new PrintWriter(
                Files.newBufferedWriter(outputFile))) {

            writeHeader(writer);

            for (Workload workload : workloads) {

                benchmarkWorkload(workload, writer);
            }

            if (writer.checkError()) {
                throw new IOException(
                        "Failed to write benchmark results.");
            }
        }

        System.out.println();
        System.out.println("Allocation benchmarks completed.");

        System.out.println("Results saved to: "
                + outputFile.toAbsolutePath());
    }

    private static void warmUp() {

        System.out.println("Warming up JVM...");

        Workload warmupWorkload =
                new Workload("Warmup", 100, 5, 10, 500);

        for (int round = 0; round < 3; round++) {

            for (AllocationStrategy strategy
                    : AllocationStrategy.values()) {

                executeRun(
                        warmupWorkload,
                        strategy,
                        1000L + round);
            }
        }
    }

    private static void benchmarkWorkload(
            Workload workload,
            PrintWriter writer) {

        System.out.println();
        System.out.println("Workload: " + workload.name());

        System.out.println(
                "Requests: " + workload.requests());

        System.out.println("-----------------------------");

        AllocationStrategy[] strategies =
                AllocationStrategy.values();

        List<List<RunResult>> results =
                new ArrayList<>();

        for (AllocationStrategy strategy : strategies) {
            results.add(new ArrayList<>());
        }

        int round = 0;

        for (long seed : SEEDS) {

            for (int repetition = 1;
                    repetition <= REPETITIONS;
                    repetition++) {

                // Rotate execution order to reduce bias.

                for (int offset = 0;
                        offset < strategies.length;
                        offset++) {

                    int index = (round + offset)
                            % strategies.length;

                    AllocationStrategy strategy =
                            strategies[index];

                    RunResult result = executeRun(
                            workload, strategy, seed);

                    results.get(index).add(result);

                    writeResult(
                            writer,
                            workload,
                            strategy,
                            seed,
                            repetition,
                            result);
                }

                round++;
            }
        }

        for (int i = 0; i < strategies.length; i++) {

            printSummary(
                    strategies[i],
                    results.get(i));
        }
    }

    private static RunResult executeRun(
            Workload workload,
            AllocationStrategy strategy,
            long seed) {

        // Generate a fresh scenario outside the timer.

        BenchmarkScenario scenario =
                WorkloadGenerator.generate(
                        workload.products(),
                        workload.centres(),
                        workload.stores(),
                        workload.requests(),
                        seed);

        long initialShortage =
                AllocationMetrics.calculateStockShortage(
                        scenario);

        long initialTotalStock =
                calculateTotalStock(scenario);

        long startTime = System.nanoTime();

        long allocated =
                scenario.allocation()
                        .allocatePendingRequests(
                                strategy,
                                scenario.evaluationTime());

        long elapsedTime =
                System.nanoTime() - startTime;

        // Calculate and validate outcomes outside the timer.

        AllocationMetrics metrics =
                AllocationMetrics.calculate(scenario);

        if (allocated != metrics.fulfilledUnits()) {

            throw new IllegalStateException(
                    "Allocation quantity mismatch.");
        }

        if (initialTotalStock
                != calculateTotalStock(scenario)) {

            throw new IllegalStateException(
                    "Stock conservation violated.");
        }

        if (metrics.remainingStockShortage()
                > initialShortage) {

            throw new IllegalStateException(
                    "Stock shortage increased.");
        }

        return new RunResult(
                elapsedTime / 1_000_000.0,
                initialShortage,
                metrics);
    }

    private static long calculateTotalStock(
            BenchmarkScenario scenario) {

        long totalStock = 0;

        for (DistributionCentre centre
                : scenario.inventory()
                        .getDistributionCentres()) {

            for (int quantity
                    : centre.getInventory().values()) {

                totalStock += quantity;
            }
        }

        for (Store store
                : scenario.inventory().getStores()) {

            for (int quantity
                    : store.getInventory().values()) {

                totalStock += quantity;
            }
        }

        return totalStock;
    }

    private static void printSummary(
            AllocationStrategy strategy,
            List<RunResult> results) {

        double[] executionTimes =
                new double[results.size()];

        double totalFulfilment = 0;
        double totalWeightedFulfilment = 0;
        double totalUrgentFulfilment = 0;
        double totalShortageReduction = 0;

        for (int i = 0; i < results.size(); i++) {

            RunResult result = results.get(i);

            executionTimes[i] =
                    result.executionTimeMs();

            AllocationMetrics metrics =
                    result.metrics();

            totalFulfilment +=
                    metrics.fulfilmentPercentage();

            totalWeightedFulfilment +=
                    metrics.weightedFulfilmentPercentage();

            totalUrgentFulfilment +=
                    metrics.urgentFulfilmentPercentage();

            totalShortageReduction +=
                    result.initialShortage()
                    - metrics.remainingStockShortage();
        }

        BenchmarkStatistics statistics =
                BenchmarkStatistics.calculate(
                        executionTimes);

        int count = results.size();

        System.out.println();
        System.out.println(strategy);

        System.out.printf(
                Locale.ROOT,
                "Mean execution time: %.3f ms%n",
                statistics.mean());

        System.out.printf(
                Locale.ROOT,
                "Median execution time: %.3f ms%n",
                statistics.median());

        System.out.printf(
                Locale.ROOT,
                "Execution time std. dev.: %.3f ms%n",
                statistics.standardDeviation());

        System.out.printf(
                Locale.ROOT,
                "Mean fulfilment: %.2f%%%n",
                totalFulfilment / count);

        System.out.printf(
                Locale.ROOT,
                "Mean weighted fulfilment: %.2f%%%n",
                totalWeightedFulfilment / count);

        System.out.printf(
                Locale.ROOT,
                "Mean urgent fulfilment: %.2f%%%n",
                totalUrgentFulfilment / count);

        System.out.printf(
                Locale.ROOT,
                "Mean shortage reduction: %.2f units%n",
                totalShortageReduction / count);
    }

    private static void writeHeader(PrintWriter writer) {

        writer.println(
                "workload,products,centres,stores,requests,"
                + "strategy,seed,repetition,execution_ms,"
                + "requested_units,fulfilled_units,"
                + "fulfilment_percentage,"
                + "weighted_fulfilment_percentage,"
                + "urgent_fulfilment_percentage,"
                + "fully_fulfilled_requests,"
                + "partially_fulfilled_requests,"
                + "unfulfilled_requests,"
                + "initial_stock_shortage,"
                + "remaining_stock_shortage,"
                + "shortage_reduction");
    }

    private static void writeResult(
            PrintWriter writer,
            Workload workload,
            AllocationStrategy strategy,
            long seed,
            int repetition,
            RunResult result) {

        AllocationMetrics metrics = result.metrics();

        writer.printf(
                Locale.ROOT,
                "%s,%d,%d,%d,%d,%s,%d,%d,%.6f,"
                + "%d,%d,%.6f,%.6f,%.6f,"
                + "%d,%d,%d,%d,%d,%d%n",

                workload.name(),
                workload.products(),
                workload.centres(),
                workload.stores(),
                workload.requests(),

                strategy.name(),
                seed,
                repetition,
                result.executionTimeMs(),

                metrics.requestedUnits(),
                metrics.fulfilledUnits(),
                metrics.fulfilmentPercentage(),
                metrics.weightedFulfilmentPercentage(),
                metrics.urgentFulfilmentPercentage(),

                metrics.fullyFulfilledRequests(),
                metrics.partiallyFulfilledRequests(),
                metrics.unfulfilledRequests(),

                result.initialShortage(),
                metrics.remainingStockShortage(),

                result.initialShortage()
                        - metrics.remainingStockShortage());

        writer.flush();
    }
}