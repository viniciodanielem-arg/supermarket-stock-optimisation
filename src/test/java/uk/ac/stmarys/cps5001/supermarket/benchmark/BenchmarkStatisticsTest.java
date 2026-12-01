package uk.ac.stmarys.cps5001.supermarket.benchmark;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BenchmarkStatisticsTest {

    private static final double TOLERANCE = 0.000001;

    @Test
    void calculatesMean() {

        BenchmarkStatistics statistics =
                BenchmarkStatistics.calculate(
                        new double[]{10, 20, 30});

        assertEquals(
                20.0, statistics.mean(), TOLERANCE);
    }

    @Test
    void calculatesOddMedian() {

        BenchmarkStatistics statistics =
                BenchmarkStatistics.calculate(
                        new double[]{30, 10, 20});

        assertEquals(
                20.0, statistics.median(), TOLERANCE);
    }

    @Test
    void calculatesEvenMedian() {

        BenchmarkStatistics statistics =
                BenchmarkStatistics.calculate(
                        new double[]{40, 10, 30, 20});

        assertEquals(
                25.0, statistics.median(), TOLERANCE);
    }

    @Test
    void calculatesMinimumAndMaximum() {

        BenchmarkStatistics statistics =
                BenchmarkStatistics.calculate(
                        new double[]{30, 10, 50, 20});

        assertEquals(
                10.0, statistics.minimum(), TOLERANCE);

        assertEquals(
                50.0, statistics.maximum(), TOLERANCE);
    }

    @Test
    void calculatesStandardDeviation() {

        BenchmarkStatistics statistics =
                BenchmarkStatistics.calculate(
                        new double[]{2, 4, 4, 4, 5, 5, 7, 9});

        assertEquals(
                2.0,
                statistics.standardDeviation(),
                TOLERANCE);
    }

    @Test
    void handlesIdenticalMeasurements() {

        BenchmarkStatistics statistics =
                BenchmarkStatistics.calculate(
                        new double[]{10, 10, 10});

        assertEquals(
                0.0,
                statistics.standardDeviation(),
                TOLERANCE);
    }

    @Test
    void doesNotModifyOriginalMeasurements() {

        double[] measurements = {30, 10, 20};

        BenchmarkStatistics.calculate(measurements);

        assertArrayEquals(
                new double[]{30, 10, 20},
                measurements,
                TOLERANCE);
    }

    @Test
    void rejectsEmptyMeasurements() {

        assertThrows(
                IllegalArgumentException.class,
                () -> BenchmarkStatistics.calculate(
                        new double[]{}));
    }
}