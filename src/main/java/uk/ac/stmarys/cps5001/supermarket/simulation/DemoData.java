package uk.ac.stmarys.cps5001.supermarket.simulation;

import uk.ac.stmarys.cps5001.supermarket.model.*;
import uk.ac.stmarys.cps5001.supermarket.service.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class DemoData {

    public static void populate(
            InventoryService inventory,
            RequestService requests,
            DemandService demand,
            LocalDateTime currentTime) {

        createProducts(inventory);
        createLocations(inventory);
        initialiseStock(inventory);
        initialiseRequirements(inventory);
        createDemandHistory(demand, currentTime.toLocalDate());
        createRequests(inventory, requests, currentTime);
    }

    private static void createProducts(
            InventoryService inventory) {

        Supplier dairySupplier = new Supplier(
                "SUP001", "British Dairy Supplies",
                "dairy@example.com");

        Supplier bakerySupplier = new Supplier(
                "SUP002", "National Bakery Supplies",
                "bakery@example.com");

        Supplier produceSupplier = new Supplier(
                "SUP003", "Fresh Produce Wholesale",
                "produce@example.com");

        inventory.addProduct(new Product(
                "P001", "Milk", "Dairy", dairySupplier));

        inventory.addProduct(new Product(
                "P002", "Cheese", "Dairy", dairySupplier));

        inventory.addProduct(new Product(
                "P003", "Bread", "Bakery", bakerySupplier));

        inventory.addProduct(new Product(
                "P004", "Apples", "Fruit", produceSupplier));

        inventory.addProduct(new Product(
                "P005", "Bananas", "Fruit", produceSupplier));
    }

    private static void createLocations(
            InventoryService inventory) {

        inventory.addDistributionCentre(
                new DistributionCentre("DC001", "London Distribution Centre"));

        inventory.addDistributionCentre(
                new DistributionCentre("DC002", "Reading Distribution Centre"));

        inventory.addStore(
                new Store("S001", "Twickenham Supermarket"));

        inventory.addStore(
                new Store("S002", "Richmond Supermarket"));

        inventory.addStore(
                new Store("S003", "Kingston Supermarket"));
    }

    private static void initialiseStock(
            InventoryService inventory) {

        String[] products = {
                "P001", "P002", "P003", "P004", "P005"
        };

        int[] firstCentreStock = {
                150, 300, 200, 400, 250
        };

        int[] secondCentreStock = {
                50, 200, 150, 300, 200
        };

        int[][] storeStock = {
                {20, 80, 15, 100, 50},
                {10, 60, 30, 70, 40},
                {40, 90, 25, 120, 60}
        };

        String[] stores = {"S001", "S002", "S003"};

        for (int i = 0; i < products.length; i++) {

            inventory.updateDistributionCentreStock(
                    "DC001", products[i], firstCentreStock[i]);

            inventory.updateDistributionCentreStock(
                    "DC002", products[i], secondCentreStock[i]);

            for (int j = 0; j < stores.length; j++) {

                inventory.updateStoreStock(
                        stores[j], products[i], storeStock[j][i]);
            }
        }
    }

    private static void initialiseRequirements(
            InventoryService inventory) {

        String[] products = {
                "P001", "P002", "P003", "P004", "P005"
        };

        int[] requirements = {
                150, 100, 120, 150, 100
        };

        for (Store store : inventory.getStores()) {

            for (int i = 0; i < products.length; i++) {

                inventory.updateStoreRequirement(
                        store.getLocationId(),
                        products[i],
                        requirements[i]);
            }
        }
    }

    private static void createDemandHistory(
            DemandService demand,
            LocalDate currentDate) {

        String[] stores = {"S001", "S002", "S003"};

        String[] products = {
                "P001", "P002", "P003", "P004", "P005"
        };

        int[][] baseDemand = {
                {70, 25, 65, 40, 35},
                {110, 30, 80, 50, 45},
                {45, 20, 50, 35, 30}
        };

        for (int day = 28; day >= 1; day--) {

            LocalDate date = currentDate.minusDays(day);

            for (int i = 0; i < stores.length; i++) {

                for (int j = 0; j < products.length; j++) {

                    int quantity = baseDemand[i][j];

                    // Simulate increased weekend demand
                    if (date.getDayOfWeek().getValue() >= 6) {
                        quantity += 20;
                    }

                    // Introduce deterministic daily variation
                    quantity += day % 7;

                    demand.recordDemand(new DemandRecord(
                            stores[i],
                            products[j],
                            date,
                            quantity));
                }
            }
        }

        // Simulate an unusual demand spike
        demand.recordDemand(new DemandRecord(
                "S002", "P001",
                currentDate.minusDays(1), 200));
    }

    private static void createRequests(
            InventoryService inventory,
            RequestService requests,
            LocalDateTime currentTime) {

        requests.registerRequest(new ReplenishmentRequest(
                "REQ001",
                "S001",
                "P001",
                130,
                inventory.findStore("S001").getStock("P001"),
                80.0,
                RequestPriority.HIGH,
                currentTime.minusHours(3),
                currentTime.plusHours(8)));

        requests.registerRequest(new ReplenishmentRequest(
                "REQ002",
                "S002",
                "P001",
                140,
                inventory.findStore("S002").getStock("P001"),
                120.0,
                RequestPriority.URGENT,
                currentTime.minusHours(1),
                currentTime.plusHours(3)));

        requests.registerRequest(new ReplenishmentRequest(
                "REQ003",
                "S003",
                "P001",
                110,
                inventory.findStore("S003").getStock("P001"),
                50.0,
                RequestPriority.MEDIUM,
                currentTime.minusHours(5),
                currentTime.plusHours(18)));

        requests.registerRequest(new ReplenishmentRequest(
                "REQ004",
                "S001",
                "P003",
                105,
                inventory.findStore("S001").getStock("P003"),
                75.0,
                RequestPriority.HIGH,
                currentTime.minusHours(2),
                currentTime.plusHours(6)));
    }
}
