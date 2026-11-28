package uk.ac.stmarys.cps5001.supermarket.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import uk.ac.stmarys.cps5001.supermarket.model.*;

import java.time.LocalDate;
import java.time.DayOfWeek;
import java.time.Month;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class DemandServiceTest {

    private InventoryService inventory;
    private DemandService demand;

    private LocalDate date;

    private static final double TOLERANCE = 0.000001;

    @BeforeEach
    void setUp() {

        inventory = new InventoryService();
        demand = new DemandService(inventory);

        Supplier supplier = new Supplier(
                "SUP001", "Supplier", "test@example.com");

        inventory.addProduct(new Product(
                "P001", "Milk", "Dairy", supplier));

        inventory.addProduct(new Product(
                "P002", "Bread", "Bakery", supplier));

        inventory.addStore(new Store("S001", "Store A"));
        inventory.addStore(new Store("S002", "Store B"));

        date = LocalDate.of(2026, 11, 28);
    }

    private void record(
            String storeId,
            String productCode,
            LocalDate observationDate,
            int quantity) {

        demand.recordDemand(new DemandRecord(
                storeId,
                productCode,
                observationDate,
                quantity));
    }

    @Test
    void recordsDailyDemand() {

        record("S001", "P001", date, 80);

        assertEquals(80L,
                demand.getDailyDemand("S001", "P001", date));
    }

    @Test
    void aggregatesObservationsOnSameDay() {

        record("S001", "P001", date, 30);
        record("S001", "P001", date, 50);

        assertEquals(80L,
                demand.getDailyDemand("S001", "P001", date));
    }

    @Test
    void keepsStoreProductHistoriesSeparate() {

        record("S001", "P001", date, 80);
        record("S002", "P001", date, 40);
        record("S001", "P002", date, 60);

        assertEquals(80L,
                demand.getDailyDemand("S001", "P001", date));

        assertEquals(40L,
                demand.getDailyDemand("S002", "P001", date));

        assertEquals(60L,
                demand.getDailyDemand("S001", "P002", date));
    }

    @Test
    void rejectsNegativeDemand() {

        assertThrows(IllegalArgumentException.class,
                () -> record("S001", "P001", date, -10));
    }

    @Test
    void rejectsUnknownStore() {

        assertThrows(IllegalArgumentException.class,
                () -> record("UNKNOWN", "P001", date, 10));
    }

    @Test
    void rejectsUnknownProduct() {

        assertThrows(IllegalArgumentException.class,
                () -> record("S001", "UNKNOWN", date, 10));
    }

    @Test
    void returnsHistoryInChronologicalOrder() {

        record("S001", "P001", date, 80);
        record("S001", "P001", date.minusDays(2), 40);
        record("S001", "P001", date.minusDays(1), 60);

        assertEquals(
                List.of(
                        date.minusDays(2),
                        date.minusDays(1),
                        date),
                List.copyOf(demand.getDemandHistory(
                        "S001", "P001").keySet()));
    }

    @Test
    void retrievesInclusiveDateRange() {

        record("S001", "P001", date.minusDays(3), 20);
        record("S001", "P001", date.minusDays(2), 40);
        record("S001", "P001", date.minusDays(1), 60);
        record("S001", "P001", date, 80);

        assertEquals(2, demand.getDemandBetween(
                "S001",
                "P001",
                date.minusDays(2),
                date.minusDays(1)).size());
    }

    @Test
    void calculatesDemandStatistics() {

        record("S001", "P001", date.minusDays(2), 40);
        record("S001", "P001", date.minusDays(1), 60);
        record("S001", "P001", date, 80);

        DemandStatistics statistics =
                demand.getDemandStatistics(
                        "S001", "P001",
                        date.minusDays(2), date);

        assertEquals(180L, statistics.totalDemand());
        assertEquals(60.0, statistics.averageDemand(), TOLERANCE);
        assertEquals(40L, statistics.minimumDemand());
        assertEquals(80L, statistics.maximumDemand());
        assertEquals(3, statistics.observationCount());
    }

    @Test
    void calculatesMovingAverage() {

        record("S001", "P001", date.minusDays(3), 500);
        record("S001", "P001", date.minusDays(2), 40);
        record("S001", "P001", date.minusDays(1), 60);
        record("S001", "P001", date, 80);

        assertEquals(60.0,
                demand.forecastDailyDemand(
                        "S001", "P001", date, 3),
                TOLERANCE);
    }

    @Test
    void excludesMissingObservationsFromAverage() {

        record("S001", "P001", date.minusDays(2), 100);
        record("S001", "P001", date, 80);

        assertEquals(90.0,
                demand.forecastDailyDemand(
                        "S001", "P001", date, 3),
                TOLERANCE);
    }

    @Test
    void includesExplicitZeroDemandInAverage() {

        record("S001", "P001", date.minusDays(2), 100);
        record("S001", "P001", date.minusDays(1), 0);
        record("S001", "P001", date, 80);

        assertEquals(60.0,
                demand.forecastDailyDemand(
                        "S001", "P001", date, 3),
                TOLERANCE);
    }

    @Test
    void calculatesDemandGrowth() {

        record("S001", "P001", date.minusDays(3), 100);
        record("S001", "P001", date.minusDays(2), 100);
        record("S001", "P001", date.minusDays(1), 150);
        record("S001", "P001", date, 150);

        assertEquals(50.0,
                demand.getDemandGrowth(
                        "S001", "P001", date, 2)
                        .getAsDouble(),
                TOLERANCE);
    }

    @Test
    void handlesUndefinedDemandGrowth() {

        record("S001", "P001", date.minusDays(1), 0);
        record("S001", "P001", date, 100);

        assertTrue(demand.getDemandGrowth(
                "S001", "P001", date, 1).isEmpty());
    }

    @Test
    void ranksProductsByTotalDemand() {

        record("S001", "P001", date, 100);
        record("S002", "P001", date, 80);
        record("S001", "P002", date, 50);

        List<RankedDemand> rankings =
                demand.rankProductsByDemand(date, date);

        assertEquals("P001", rankings.get(0).id());
        assertEquals(180L, rankings.get(0).totalDemand());
        assertEquals("P002", rankings.get(1).id());
    }

    @Test
    void ranksStoresByTotalDemand() {

        record("S001", "P001", date, 100);
        record("S001", "P002", date, 80);
        record("S002", "P001", date, 50);

        List<RankedDemand> rankings =
                demand.rankStoresByDemand(date, date);

        assertEquals("S001", rankings.get(0).id());
        assertEquals(180L, rankings.get(0).totalDemand());
    }

    @Test
    void identifiesConsistentlyHighDemandStores() {

        for (int i = 0; i < 5; i++) {

            record("S001", "P001", date.minusDays(i), 120);
            record("S002", "P001", date.minusDays(i), 40);
        }

        assertEquals(List.of("S001"),
                demand.findConsistentlyHighDemandStores(
                        "P001",
                        date.minusDays(4),
                        date,
                        100,
                        0.8,
                        5));
    }

    @Test
    void calculatesWeeklyDemandPattern() {

        record("S001", "P001", date, 100);
        record("S001", "P001", date.minusWeeks(1), 140);

        Map<DayOfWeek, Double> pattern =
                demand.getWeeklyDemandPattern("S001", "P001");

        assertEquals(120.0,
                pattern.get(date.getDayOfWeek()),
                TOLERANCE);
    }

    @Test
    void calculatesMonthlyDemandPattern() {

        record("S001", "P001",
                LocalDate.of(2026, 12, 1), 100);

        record("S001", "P001",
                LocalDate.of(2025, 12, 1), 200);

        Map<Month, Double> pattern =
                demand.getMonthlyDemandPattern("S001", "P001");

        assertEquals(150.0,
                pattern.get(Month.DECEMBER),
                TOLERANCE);
    }

    @Test
    void detectsUnusualDemandSpike() {

        for (int i = 1; i <= 7; i++) {

            record("S001", "P001", date.minusDays(i), 100);
        }

        record("S001", "P001", date, 180);

        assertEquals(
                List.of(new StoreProductKey("S001", "P001")),
                demand.findDemandSpikes(date, 7, 1.5, 5));
    }

    @Test
    void doesNotDetectSpikeWithInsufficientHistory() {

        record("S001", "P001", date.minusDays(1), 100);
        record("S001", "P001", date, 500);

        assertTrue(
                demand.findDemandSpikes(date, 7, 1.5, 5)
                        .isEmpty());
    }

    @Test
    void predictsEmergingStockShortage() {

        inventory.updateStoreStock("S001", "P001", 150);

        for (int i = 0; i < 7; i++) {

            record("S001", "P001", date.minusDays(i), 60);
        }

        List<ShortagePrediction> predictions =
                demand.predictShortages(date, 7, 3, 5);

        assertEquals(1, predictions.size());

        ShortagePrediction prediction = predictions.get(0);

        assertEquals(60.0,
                prediction.forecastDailyDemand(), TOLERANCE);

        assertEquals(180.0,
                prediction.predictedDemand(), TOLERANCE);

        assertEquals(30.0,
                prediction.predictedShortage(), TOLERANCE);

        assertEquals(2.5,
                prediction.daysOfStockRemaining(), TOLERANCE);
    }

    @Test
    void doesNotPredictShortageWhenStockIsSufficient() {

        inventory.updateStoreStock("S001", "P001", 500);

        for (int i = 0; i < 7; i++) {

            record("S001", "P001", date.minusDays(i), 60);
        }

        assertTrue(
                demand.predictShortages(date, 7, 3, 5)
                        .isEmpty());
    }

    @Test
    void excludesRemovedProductsFromRankings() {

        record("S001", "P001", date, 100);

        inventory.removeProduct("P001");

        assertTrue(
                demand.rankProductsByDemand(date, date)
                        .isEmpty());
    }
}
