package uk.ac.stmarys.cps5001.supermarket.benchmark;

import uk.ac.stmarys.cps5001.supermarket.model.*;
import uk.ac.stmarys.cps5001.supermarket.service.InventoryService;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;

import java.util.function.Function;

public class SearchBenchmark {

    private static final int WARMUP_ROUNDS = 3;
    private static final int MEASURED_ROUNDS = 10;
    private static final int QUERIES_PER_ROUND = 500;

    private static final long SEED = 42L;

    private static volatile long resultSink;

    public static void main(String[] args)
            throws IOException {

        Path outputDirectory =
                Path.of("docs", "benchmarks");

        Files.createDirectories(outputDirectory);

        Path outputFile =
                outputDirectory.resolve(
                        "search-benchmark-results.csv");

        try (PrintWriter writer = new PrintWriter(
                Files.newBufferedWriter(outputFile))) {

            writeHeader(writer);

            benchmarkCategorySearch(writer);

            benchmarkAvailabilitySearch(writer);

            if (writer.checkError()) {
                throw new IOException(
                        "Failed to write benchmark results.");
            }
        }

        System.out.println();
        System.out.println("Search benchmarks completed.");

        System.out.println("Results saved to: "
                + outputFile.toAbsolutePath());
    }

    private static void benchmarkCategorySearch(
            PrintWriter writer) {

        int[] productCounts = {
                100, 1000, 10000, 50000
        };

        System.out.println();
        System.out.println("CATEGORY SEARCH BENCHMARK");
        System.out.println("=========================");

        for (int productCount : productCounts) {

            BenchmarkScenario scenario =
                    WorkloadGenerator.generate(
                            productCount,
                            1,
                            1,
                            0,
                            SEED);

            InventoryService inventory =
                    scenario.inventory();

            List<String> queries =
                    generateCategoryQueries();

            verifyResults(
                    queries,
                    inventory::findProductsByCategory,
                    inventory::findProductsByCategoryLinear,
                    Product::getProductCode);

            runComparison(
                    "Category",
                    productCount,
                    queries,
                    inventory::findProductsByCategory,
                    inventory::findProductsByCategoryLinear,
                    writer);
        }
    }

    private static void benchmarkAvailabilitySearch(
            PrintWriter writer) {

        int[] centreCounts = {
                10, 100, 500, 1000
        };

        System.out.println();
        System.out.println("AVAILABILITY SEARCH BENCHMARK");
        System.out.println("=============================");

        for (int centreCount : centreCounts) {

            BenchmarkScenario scenario =
                    WorkloadGenerator.generate(
                            100,
                            centreCount,
                            1,
                            0,
                            SEED);

            InventoryService inventory =
                    scenario.inventory();

            List<String> queries =
                    generateProductQueries(100);

            verifyResults(
                    queries,
                    inventory::findCentresWithProduct,
                    inventory::findCentresWithProductLinear,
                    DistributionCentre::getLocationId);

            runComparison(
                    "Availability",
                    centreCount,
                    queries,
                    inventory::findCentresWithProduct,
                    inventory::findCentresWithProductLinear,
                    writer);
        }
    }

    private static List<String> generateCategoryQueries() {

        Random random = new Random(SEED);

        List<String> queries = new ArrayList<>();

        for (int i = 0; i < QUERIES_PER_ROUND; i++) {

            queries.add(
                    "Category " + random.nextInt(20));
        }

        return queries;
    }

    private static List<String> generateProductQueries(
            int productCount) {

        Random random = new Random(SEED);

        List<String> queries = new ArrayList<>();

        for (int i = 0; i < QUERIES_PER_ROUND; i++) {

            queries.add(
                    "P" + random.nextInt(
                            1, productCount + 1));
        }

        return queries;
    }

    private static <T> void verifyResults(
            List<String> queries,
            Function<String, ? extends Collection<T>> indexed,
            Function<String, ? extends Collection<T>> linear,
            Function<T, String> identifier) {

        Set<String> uniqueQueries = new HashSet<>(queries);

        for (String query : uniqueQueries) {

            Collection<T> indexedResults =
                    indexed.apply(query);

            Collection<T> linearResults =
                    linear.apply(query);

            Set<String> indexedIds = new HashSet<>();

            Set<String> linearIds = new HashSet<>();

            for (T item : indexedResults) {
                indexedIds.add(identifier.apply(item));
            }

            for (T item : linearResults) {
                linearIds.add(identifier.apply(item));
            }

            if (!indexedIds.equals(linearIds)
                    || indexedResults.size()
                    != linearResults.size()) {

                throw new IllegalStateException(
                        "Search results differ for query: "
                                + query);
            }
        }
    }

    private static void runComparison(
            String experiment,
            int datasetSize,
            List<String> queries,
            Function<String, ? extends Collection<?>> indexed,
            Function<String, ? extends Collection<?>> linear,
            PrintWriter writer) {

        // Warm up both algorithms.

        for (int round = 0;
                round < WARMUP_ROUNDS; round++) {

            measureRound(indexed, queries);
            measureRound(linear, queries);
        }

        double[] indexedMeasurements =
                new double[MEASURED_ROUNDS];

        double[] linearMeasurements =
                new double[MEASURED_ROUNDS];

        // Alternate execution order to reduce order bias.

        for (int round = 0;
                round < MEASURED_ROUNDS; round++) {

            if (round % 2 == 0) {

                indexedMeasurements[round] =
                        measureRound(indexed, queries);

                linearMeasurements[round] =
                        measureRound(linear, queries);

            } else {

                linearMeasurements[round] =
                        measureRound(linear, queries);

                indexedMeasurements[round] =
                        measureRound(indexed, queries);
            }
        }

        BenchmarkStatistics indexedStatistics =
                BenchmarkStatistics.calculate(
                        indexedMeasurements);

        BenchmarkStatistics linearStatistics =
                BenchmarkStatistics.calculate(
                        linearMeasurements);

        double speedup =
                linearStatistics.mean()
                        / indexedStatistics.mean();

        double medianSpeedup =
                linearStatistics.median()
                        / indexedStatistics.median();

        printResults(
                datasetSize,
                indexedStatistics,
                linearStatistics,
                speedup);

        writeResults(
                writer,
                experiment,
                datasetSize,
                indexedStatistics,
                linearStatistics,
                speedup,
                medianSpeedup);
    }

    private static double measureRound(
            Function<String, ? extends Collection<?>> search,
            List<String> queries) {

        long totalResults = 0;

        long startTime = System.nanoTime();

        for (String query : queries) {

            Collection<?> results = search.apply(query);

            totalResults += results.size();
        }

        long elapsedTime =
                System.nanoTime() - startTime;

        resultSink = totalResults;

        // Return mean nanoseconds per search.

        return (double) elapsedTime / queries.size();
    }

    private static void printResults(
            int datasetSize,
            BenchmarkStatistics indexed,
            BenchmarkStatistics linear,
            double speedup) {

        System.out.printf(
                Locale.ROOT,
                "%nDataset size: %,d%n",
                datasetSize);

        System.out.printf(
                Locale.ROOT,
                "Indexed mean: %.3f microseconds%n",
                indexed.mean() / 1000.0);

        System.out.printf(
                Locale.ROOT,
                "Linear mean:  %.3f microseconds%n",
                linear.mean() / 1000.0);

        System.out.printf(
                Locale.ROOT,
                "Indexed median: %.3f microseconds%n",
                indexed.median() / 1000.0);

        System.out.printf(
                Locale.ROOT,
                "Linear median:  %.3f microseconds%n",
                linear.median() / 1000.0);

        System.out.printf(
                Locale.ROOT,
                "Mean speedup: %.2fx%n",
                speedup);
    }

    private static void writeHeader(PrintWriter writer) {

        writer.println(
                "experiment,dataset_size,seed,"
                + "warmup_rounds,measured_rounds,"
                + "queries_per_round,"
                + "indexed_mean_ns,indexed_median_ns,"
                + "indexed_min_ns,indexed_max_ns,"
                + "indexed_stddev_ns,"
                + "linear_mean_ns,linear_median_ns,"
                + "linear_min_ns,linear_max_ns,"
                + "linear_stddev_ns,"
                + "mean_speedup,median_speedup");
    }

    private static void writeResults(
            PrintWriter writer,
            String experiment,
            int datasetSize,
            BenchmarkStatistics indexed,
            BenchmarkStatistics linear,
            double speedup,
            double medianSpeedup) {

        writer.printf(
                Locale.ROOT,
                "%s,%d,%d,%d,%d,%d,"
                + "%.3f,%.3f,%.3f,%.3f,%.3f,"
                + "%.3f,%.3f,%.3f,%.3f,%.3f,"
                + "%.4f,%.4f%n",

                experiment,
                datasetSize,
                SEED,
                WARMUP_ROUNDS,
                MEASURED_ROUNDS,
                QUERIES_PER_ROUND,

                indexed.mean(),
                indexed.median(),
                indexed.minimum(),
                indexed.maximum(),
                indexed.standardDeviation(),

                linear.mean(),
                linear.median(),
                linear.minimum(),
                linear.maximum(),
                linear.standardDeviation(),

                speedup,
                medianSpeedup);

        writer.flush();
    }
}