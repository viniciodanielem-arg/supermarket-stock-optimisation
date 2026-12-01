package uk.ac.stmarys.cps5001.supermarket.benchmark;

import uk.ac.stmarys.cps5001.supermarket.model.*;
import uk.ac.stmarys.cps5001.supermarket.service.*;

import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.Random;
import java.util.HashSet;
import java.util.Set;

public class WorkloadGenerator {

    private static final LocalDateTime EVALUATION_TIME = LocalDateTime.of(2026, 12, 1, 12, 0);

    public static BenchmarkScenario generate(
            int productCount,
            int centreCount,
            int storeCount,
            int requestCount,
            long seed) {

        if (productCount < 1 || centreCount < 1
                || storeCount < 1 || requestCount < 0) {

            throw new IllegalArgumentException(
                    "Invalid workload size.");
        }

        Random random = new Random(seed);

        InventoryService inventory = new InventoryService();

        RequestService requests = new RequestService(inventory);

        DemandService demand = new DemandService(inventory);

        AllocationService allocation = new AllocationService(
                inventory, requests, demand);

        createProducts(inventory, productCount);

        createLocations(inventory, centreCount, storeCount);

        initialiseCentreStock(
                inventory, random, productCount, centreCount);

        createRequests(
                inventory,
                requests,
                demand,
                random,
                productCount,
                storeCount,
                requestCount);

        return new BenchmarkScenario(
                inventory,
                requests,
                demand,
                allocation,
                EVALUATION_TIME);
    }

    private static void createProducts(
            InventoryService inventory,
            int productCount) {

        Supplier supplier = new Supplier(
                "SUP001",
                "Benchmark Supplier",
                "benchmark@example.com");

        for (int i = 1; i <= productCount; i++) {

            String productCode = "P" + i;

            String category = "Category " + (i % 20);

            Product product = new Product(
                    productCode,
                    "Product " + i,
                    category,
                    supplier);

            inventory.addProduct(product);
        }
    }

    private static void createLocations(
            InventoryService inventory,
            int centreCount,
            int storeCount) {

        for (int i = 1; i <= centreCount; i++) {

            DistributionCentre centre = new DistributionCentre(
                    "DC" + i,
                    "Distribution Centre " + i);

            inventory.addDistributionCentre(centre);
        }

        for (int i = 1; i <= storeCount; i++) {

            Store store = new Store(
                    "S" + i,
                    "Supermarket " + i);

            inventory.addStore(store);
        }
    }

    private static void initialiseCentreStock(
            InventoryService inventory,
            Random random,
            int productCount,
            int centreCount) {

        for (int centre = 1; centre <= centreCount; centre++) {

            String centreId = "DC" + centre;

            for (int product = 1; product <= productCount; product++) {

                String productCode = "P" + product;

                if (random.nextDouble() < 0.25) {

                    int quantity = random.nextInt(1, 81);

                    inventory.updateDistributionCentreStock(
                            centreId,
                            productCode,
                            quantity);
                }
            }
        }
    }

    private static void createRequests(
            InventoryService inventory,
            RequestService requests,
            DemandService demand,
            Random random,
            int productCount,
            int storeCount,
            int requestCount) {

        RequestPriority[] priorities = RequestPriority.values();

        Set<StoreProductKey> initialisedPairs = new HashSet<>();

        for (int i = 1; i <= requestCount; i++) {

            String requestId = "REQ" + i;

            String storeId = "S" + random.nextInt(1, storeCount + 1);

            String productCode = "P" + random.nextInt(1, productCount + 1);

            StoreProductKey key = new StoreProductKey(storeId, productCode);

            if (initialisedPairs.add(key)) {

                initialiseStoreProduct(
                        inventory,
                        demand,
                        random,
                        storeId,
                        productCode);
            }

            Store store = inventory.findStore(storeId);

            int currentStock = store.getStock(productCode);

            int requestedQuantity = random.nextInt(20, 151);

            double expectedDemand = random.nextInt(20, 151);

            RequestPriority priority = priorities[random.nextInt(priorities.length)];

            LocalDateTime requestTime = EVALUATION_TIME.minusMinutes(
                    random.nextInt(1, 1441));

            LocalDateTime deadline = EVALUATION_TIME.plusHours(
                    random.nextInt(1, 49));

            ReplenishmentRequest request = new ReplenishmentRequest(
                    requestId,
                    storeId,
                    productCode,
                    requestedQuantity,
                    currentStock,
                    expectedDemand,
                    priority,
                    requestTime,
                    deadline);

            requests.registerRequest(request);
        }
    }

    private static void initialiseStoreProduct(
            InventoryService inventory,
            DemandService demand,
            Random random,
            String storeId,
            String productCode) {

        int currentStock = random.nextInt(0, 101);

        int requiredStock = random.nextInt(100, 201);

        inventory.updateStoreStock(
                storeId, productCode, currentStock);

        inventory.updateStoreRequirement(
                storeId, productCode, requiredStock);

        int baselineDemand = random.nextInt(20, 151);

        LocalDate evaluationDate = EVALUATION_TIME.toLocalDate();

        for (int day = 7; day >= 1; day--) {

            LocalDate date = evaluationDate.minusDays(day);

            int variation = random.nextInt(-20, 21);

            int dailyDemand = Math.max(0, baselineDemand + variation);

            demand.recordDemand(new DemandRecord(
                    storeId,
                    productCode,
                    date,
                    dailyDemand));
        }
    }
}