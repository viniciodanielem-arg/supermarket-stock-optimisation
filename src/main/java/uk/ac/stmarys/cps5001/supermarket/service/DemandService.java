package uk.ac.stmarys.cps5001.supermarket.service;

import uk.ac.stmarys.cps5001.supermarket.model.*;
import uk.ac.stmarys.cps5001.supermarket.algorithm.DemandAnalysis;

import java.time.LocalDate;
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
}