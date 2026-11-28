package uk.ac.stmarys.cps5001.supermarket.service;

import uk.ac.stmarys.cps5001.supermarket.model.*;
import uk.ac.stmarys.cps5001.supermarket.algorithm.DemandAnalysis;
import uk.ac.stmarys.cps5001.supermarket.algorithm.MergeSort;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.Month;
import java.util.*;

public class DemandService {

    private final InventoryService inventoryService;

    private final Map<StoreProductKey, NavigableMap<LocalDate, Long>> demandHistory;

    public DemandService(InventoryService inventoryService) {

        if (inventoryService == null) {
            throw new IllegalArgumentException(
                    "Inventory service is required.");
        }

        this.inventoryService = inventoryService;

        this.demandHistory = new HashMap<>();
    }

    public void recordDemand(DemandRecord record) {

        if (record == null) {
            throw new IllegalArgumentException(
                    "Demand record is required.");
        }

        if (inventoryService.findStore(record.storeId()) == null) {
            throw new IllegalArgumentException(
                    "Store does not exist.");
        }

        if (inventoryService.findProduct(record.productCode()) == null) {
            throw new IllegalArgumentException(
                    "Product does not exist.");
        }

        StoreProductKey key = new StoreProductKey(
                record.storeId(),
                record.productCode());

        NavigableMap<LocalDate, Long> history = demandHistory.computeIfAbsent(
                key, k -> new TreeMap<>());

        history.merge(
                record.date(),
                (long) record.quantity(),
                Math::addExact);
    }

    public long getDailyDemand(
            String storeId,
            String productCode,
            LocalDate date) {

        StoreProductKey key = new StoreProductKey(
                storeId, productCode);

        NavigableMap<LocalDate, Long> history = demandHistory.get(key);

        if (history == null) {
            return 0;
        }

        return history.getOrDefault(date, 0L);
    }

    public NavigableMap<LocalDate, Long> getDemandHistory(
            String storeId,
            String productCode) {

        StoreProductKey key = new StoreProductKey(
                storeId, productCode);

        NavigableMap<LocalDate, Long> history = demandHistory.get(key);

        if (history == null) {
            return Collections.emptyNavigableMap();
        }

        return Collections.unmodifiableNavigableMap(history);
    }

    public NavigableMap<LocalDate, Long> getDemandBetween(
            String storeId,
            String productCode,
            LocalDate startDate,
            LocalDate endDate) {

        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException(
                    "Start and end dates are required.");
        }

        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException(
                    "Start date cannot be after end date.");
        }

        NavigableMap<LocalDate, Long> history = getDemandHistory(storeId, productCode);

        return Collections.unmodifiableNavigableMap(
                history.subMap(
                        startDate, true,
                        endDate, true));
    }

    public Set<StoreProductKey> getTrackedStoreProducts() {

        return Collections.unmodifiableSet(
                demandHistory.keySet());
    }

    public DemandStatistics getDemandStatistics(
            String storeId,
            String productCode,
            LocalDate startDate,
            LocalDate endDate) {

        return DemandAnalysis.calculateStatistics(
                getDemandBetween(
                        storeId,
                        productCode,
                        startDate,
                        endDate));
    }

    public double forecastDailyDemand(
            String storeId,
            String productCode,
            LocalDate endDate,
            int windowDays) {

        return DemandAnalysis.calculateMovingAverage(
                getDemandHistory(storeId, productCode),
                endDate,
                windowDays);
    }

    public OptionalDouble getDemandGrowth(
            String storeId,
            String productCode,
            LocalDate endDate,
            int windowDays) {

        return DemandAnalysis.calculateDemandGrowth(
                getDemandHistory(storeId, productCode),
                endDate,
                windowDays);
    }

    public List<RankedDemand> rankProductsByDemand(
            LocalDate startDate,
            LocalDate endDate) {

        return rankDemand(startDate, endDate, true);
    }

    public List<RankedDemand> rankStoresByDemand(
            LocalDate startDate,
            LocalDate endDate) {

        return rankDemand(startDate, endDate, false);
    }

    private List<RankedDemand> rankDemand(
            LocalDate startDate,
            LocalDate endDate,
            boolean rankProducts) {

        if (startDate == null || endDate == null
                || startDate.isAfter(endDate)) {

            throw new IllegalArgumentException(
                    "Invalid date range.");
        }

        Map<String, Long> totals = new HashMap<>();

        for (StoreProductKey key : demandHistory.keySet()) {

            if (inventoryService.findStore(key.storeId()) == null
                    || inventoryService.findProduct(
                            key.productCode()) == null) {

                continue;
            }

            DemandStatistics statistics = getDemandStatistics(
                    key.storeId(),
                    key.productCode(),
                    startDate,
                    endDate);

            if (statistics.observationCount() == 0) {
                continue;
            }

            String id;

            if (rankProducts) {
                id = key.productCode();
            } else {
                id = key.storeId();
            }

            totals.merge(
                    id,
                    statistics.totalDemand(),
                    Math::addExact);
        }

        List<RankedDemand> rankings = new ArrayList<>();

        for (Map.Entry<String, Long> entry : totals.entrySet()) {

            rankings.add(new RankedDemand(
                    entry.getKey(),
                    entry.getValue()));
        }

        return MergeSort.sort(rankings, (first, second) -> {

            int comparison = Long.compare(
                    second.totalDemand(),
                    first.totalDemand());

            if (comparison != 0) {
                return comparison;
            }

            return first.id().compareTo(second.id());
        });
    }

    public List<String> findConsistentlyHighDemandStores(
            String productCode,
            LocalDate startDate,
            LocalDate endDate,
            long threshold,
            double minimumFrequency,
            int minimumObservations) {

        if (threshold <= 0
                || !Double.isFinite(minimumFrequency)
                || minimumFrequency < 0
                || minimumFrequency > 1
                || minimumObservations <= 0) {

            throw new IllegalArgumentException(
                    "Invalid demand analysis parameters.");
        }

        if (startDate == null || endDate == null
                || startDate.isAfter(endDate)) {

            throw new IllegalArgumentException(
                    "Invalid date range.");
        }

        List<String> result = new ArrayList<>();

        for (Store store : inventoryService.getStores()) {

            NavigableMap<LocalDate, Long> history = getDemandBetween(
                    store.getLocationId(),
                    productCode,
                    startDate,
                    endDate);

            if (history.size() < minimumObservations) {
                continue;
            }

            double frequency = DemandAnalysis.calculateHighDemandFrequency(
                    history, threshold);

            if (frequency >= minimumFrequency) {
                result.add(store.getLocationId());
            }
        }

        return MergeSort.sort(
                result, Comparator.naturalOrder());
    }

    public Map<DayOfWeek, Double> getWeeklyDemandPattern(
            String storeId,
            String productCode) {

        return DemandAnalysis.calculateWeeklyPattern(
                getDemandHistory(storeId, productCode));
    }

    public Map<Month, Double> getMonthlyDemandPattern(
            String storeId,
            String productCode) {

        return DemandAnalysis.calculateMonthlyPattern(
                getDemandHistory(storeId, productCode));
    }

    public List<StoreProductKey> findDemandSpikes(
            LocalDate date,
            int baselineDays,
            double multiplier,
            int minimumObservations) {

        List<StoreProductKey> spikes = new ArrayList<>();

        for (StoreProductKey key : demandHistory.keySet()) {

            if (inventoryService.findStore(key.storeId()) == null
                    || inventoryService.findProduct(
                            key.productCode()) == null) {

                continue;
            }

            if (DemandAnalysis.isDemandSpike(
                    demandHistory.get(key),
                    date,
                    baselineDays,
                    multiplier,
                    minimumObservations)) {

                spikes.add(key);
            }
        }

        return MergeSort.sort(
                spikes,
                Comparator.comparing(StoreProductKey::storeId)
                        .thenComparing(StoreProductKey::productCode));
    }

    public List<ShortagePrediction> predictShortages(
            LocalDate endDate,
            int historyWindowDays,
            int forecastDays,
            int minimumObservations) {

        if (endDate == null
                || historyWindowDays <= 0
                || forecastDays <= 0
                || minimumObservations <= 0
                || minimumObservations > historyWindowDays) {

            throw new IllegalArgumentException(
                    "Invalid forecasting parameters.");
        }

        List<ShortagePrediction> predictions = new ArrayList<>();

        LocalDate startDate = endDate.minusDays(historyWindowDays - 1L);

        for (StoreProductKey key : demandHistory.keySet()) {

            Store store = inventoryService.findStore(
                    key.storeId());

            if (store == null || inventoryService.findProduct(
                    key.productCode()) == null) {

                continue;
            }

            DemandStatistics statistics = getDemandStatistics(
                    key.storeId(),
                    key.productCode(),
                    startDate,
                    endDate);

            if (statistics.observationCount() < minimumObservations) {

                continue;
            }

            double dailyDemand = statistics.averageDemand();

            if (dailyDemand <= 0) {
                continue;
            }

            int currentStock = store.getStock(
                    key.productCode());

            double predictedDemand = dailyDemand * forecastDays;

            double predictedShortage = Math.max(
                    0, predictedDemand - currentStock);

            if (predictedShortage > 0) {

                double daysRemaining = currentStock / dailyDemand;

                predictions.add(new ShortagePrediction(
                        key.storeId(),
                        key.productCode(),
                        currentStock,
                        dailyDemand,
                        predictedDemand,
                        predictedShortage,
                        daysRemaining));
            }
        }

        return MergeSort.sort(predictions, (first, second) -> {

            int comparison = Double.compare(
                    first.daysOfStockRemaining(),
                    second.daysOfStockRemaining());

            if (comparison != 0) {
                return comparison;
            }

            comparison = Double.compare(
                    second.predictedShortage(),
                    first.predictedShortage());

            if (comparison != 0) {
                return comparison;
            }

            comparison = first.storeId().compareTo(
                    second.storeId());

            if (comparison != 0) {
                return comparison;
            }

            return first.productCode().compareTo(
                    second.productCode());
        });
    }

}