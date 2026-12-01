package uk.ac.stmarys.cps5001.supermarket.ui;

import uk.ac.stmarys.cps5001.supermarket.model.*;
import uk.ac.stmarys.cps5001.supermarket.service.*;
import uk.ac.stmarys.cps5001.supermarket.algorithm.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

public class ConsoleUI {

    private final InventoryService inventory;
    private final RequestService requests;
    private final AllocationService allocation;
    private final DemandService demand;
    private final ConsoleInput input;

    public ConsoleUI(
            InventoryService inventory,
            RequestService requests,
            AllocationService allocation,
            DemandService demand,
            ConsoleInput input) {

        this.inventory = inventory;
        this.requests = requests;
        this.allocation = allocation;
        this.demand = demand;
        this.input = input;
    }

    public void run() {

        while (true) {

            printHeading("SUPERMARKET STOCK OPTIMISATION SYSTEM");

            System.out.println("1. Inventory management");
            System.out.println("2. Replenishment requests");
            System.out.println("3. Stock allocation");
            System.out.println("4. Demand analysis");
            System.out.println("5. Shortage predictions");
            System.out.println("6. System overview");
            System.out.println("0. Exit");

            int choice = input.readInt(
                    "\nSelect an option: ", 0, 6);

            try {

                switch (choice) {

                    case 1 -> inventoryMenu();
                    case 2 -> requestMenu();
                    case 3 -> allocationMenu();
                    case 4 -> demandMenu();
                    case 5 -> shortageMenu();
                    case 6 -> displaySystemOverview();

                    case 0 -> {
                        System.out.println("Exiting application.");
                        return;
                    }
                }

            } catch (IllegalArgumentException
                    | IllegalStateException
                    | ArithmeticException e) {

                System.out.println("\nError: " + e.getMessage());
            }
        }
    }

    private void printHeading(String heading) {

        System.out.println();
        System.out.println("==================================================");
        System.out.println(heading);
        System.out.println("==================================================");
    }

    private void displaySystemOverview() {

        printHeading("SYSTEM OVERVIEW");

        System.out.printf("%-30s %d%n",
                "Registered products:",
                inventory.getProducts().size());

        System.out.printf("%-30s %d%n",
                "Distribution centres:",
                inventory.getDistributionCentres().size());

        System.out.printf("%-30s %d%n",
                "Supermarkets:",
                inventory.getStores().size());

        System.out.printf("%-30s %d%n",
                "Total requests:",
                requests.getRequests().size());

        System.out.printf("%-30s %d%n",
                "Pending requests:",
                requests.getPendingRequestCount());

        System.out.printf("%-30s %d%n",
                "Allocation records:",
                allocation.getAllocationHistory().size());

        System.out.printf("%-30s %d%n",
                "Tracked store-product pairs:",
                demand.getTrackedStoreProducts().size());

        long centreStock = 0;
        long storeStock = 0;

        for (DistributionCentre centre : inventory.getDistributionCentres()) {

            for (int quantity : centre.getInventory().values()) {
                centreStock += quantity;
            }
        }

        for (Store store : inventory.getStores()) {

            for (int quantity : store.getInventory().values()) {
                storeStock += quantity;
            }
        }

        System.out.printf("%-30s %d%n",
                "Distribution centre stock:", centreStock);

        System.out.printf("%-30s %d%n",
                "Supermarket stock:", storeStock);

        System.out.printf("%-30s %d%n",
                "Total network stock:", centreStock + storeStock);
    }

    private void inventoryMenu() {

        while (true) {

            printHeading("INVENTORY MANAGEMENT");

            System.out.println("1. List all products");
            System.out.println("2. Display location inventories");
            System.out.println("3. Add product");
            System.out.println("4. Remove product");
            System.out.println("5. Search by product code");
            System.out.println("6. Search by category");
            System.out.println("7. Find centres holding a product");
            System.out.println("8. Update stock");
            System.out.println("9. Receive delivery");
            System.out.println("10. Find low-stock products");
            System.out.println("11. Update store stock requirement");
            System.out.println("12. Add supermarket");
            System.out.println("13. Add distribution centre");
            System.out.println("14. Remove stock location");
            System.out.println("0. Return to main menu");

            int choice = input.readInt(
                    "\nSelect an option: ", 0, 14);

            switch (choice) {

                case 1 -> displayProducts(inventory.getProducts());
                case 2 -> displayInventories();
                case 3 -> addProduct();
                case 4 -> removeProduct();
                case 5 -> searchProduct();
                case 6 -> searchCategory();
                case 7 -> searchAvailableCentres();
                case 8 -> updateStock();
                case 9 -> receiveDelivery();
                case 10 -> displayLowStock();
                case 11 -> updateStockRequirement();
                case 12 -> addStore();
                case 13 -> addDistributionCentre();
                case 14 -> removeLocation();

                case 0 -> {
                    return;
                }
            }
        }
    }

    private void displayProducts(Collection<Product> products) {

        if (products.isEmpty()) {
            System.out.println("No products found.");
            return;
        }

        System.out.printf("%-10s %-20s %-15s %-30s%n",
                "Code", "Product", "Category", "Supplier");

        for (Product product : products) {

            System.out.printf("%-10s %-20s %-15s %-30s%n",
                    product.getProductCode(),
                    product.getName(),
                    product.getCategory(),
                    product.getSupplier().getName());
        }
    }

    private void requestMenu() {

        while (true) {

            printHeading("REPLENISHMENT REQUESTS");

            System.out.println("1. Display all requests");
            System.out.println("2. Display active requests");
            System.out.println("3. Register new request");
            System.out.println("4. Cancel request");
            System.out.println("5. Update request priority");
            System.out.println("6. Update expected demand");
            System.out.println("7. View next priority request");
            System.out.println("0. Return to main menu");

            int choice = input.readInt(
                    "\nSelect an option: ", 0, 7);

            switch (choice) {

                case 1 -> displayRequests(requests.getRequests());
                case 2 -> displayRequests(requests.getActiveRequests());
                case 3 -> registerRequest();
                case 4 -> cancelRequest();
                case 5 -> updateRequestPriority();
                case 6 -> updateExpectedDemand();
                case 7 -> displayNextRequest();

                case 0 -> {
                    return;
                }
            }
        }
    }

    private void allocationMenu() {

        while (true) {

            printHeading("STOCK ALLOCATION");

            System.out.println("1. Allocate individual request");
            System.out.println("2. Process requests using FCFS");
            System.out.println("3. Process requests using static priority");
            System.out.println("4. Process requests using adaptive priority");
            System.out.println("5. Display allocation history");
            System.out.println("6. Display outstanding requests");
            System.out.println("0. Return to main menu");

            int choice = input.readInt(
                    "\nSelect an option: ", 0, 6);

            switch (choice) {

                case 1 -> allocateIndividualRequest();

                case 2 -> processAllocation(
                        AllocationStrategy.FIRST_COME_FIRST_SERVED);

                case 3 -> processAllocation(
                        AllocationStrategy.STATIC_PRIORITY);

                case 4 -> processAllocation(
                        AllocationStrategy.ADAPTIVE_PRIORITY);

                case 5 -> displayAllocationHistory();

                case 6 -> displayRequests(
                        requests.getActiveRequests());

                case 0 -> {
                    return;
                }
            }
        }
    }

    private void demandMenu() {

        while (true) {

            printHeading("DEMAND ANALYSIS");

            System.out.println("1. Record demand observation");
            System.out.println("2. Display historical demand");
            System.out.println("3. Calculate demand statistics");
            System.out.println("4. Forecast daily demand");
            System.out.println("5. Calculate demand growth");
            System.out.println("6. Rank products by demand");
            System.out.println("7. Rank stores by demand");
            System.out.println("8. Find consistently high-demand stores");
            System.out.println("9. Display weekly demand patterns");
            System.out.println("10. Display monthly demand patterns");
            System.out.println("11. Detect unusual demand spikes");
            System.out.println("0. Return to main menu");

            int choice = input.readInt(
                    "\nSelect an option: ", 0, 11);

            switch (choice) {

                case 1 -> recordDemand();
                case 2 -> displayDemandHistory();
                case 3 -> displayDemandStatistics();
                case 4 -> displayDemandForecast();
                case 5 -> displayDemandGrowth();
                case 6 -> displayDemandRanking(true);
                case 7 -> displayDemandRanking(false);
                case 8 -> displayHighDemandStores();
                case 9 -> displayWeeklyPattern();
                case 10 -> displayMonthlyPattern();
                case 11 -> displayDemandSpikes();

                case 0 -> {
                    return;
                }
            }
        }
    }

    private void displayInventories() {

        printHeading("DISTRIBUTION CENTRES");

        for (DistributionCentre centre : inventory.getDistributionCentres()) {

            displayLocationInventory(centre);
        }

        printHeading("SUPERMARKETS");

        for (Store store : inventory.getStores()) {

            displayLocationInventory(store);
        }
    }

    private void displayLocationInventory(StockLocation location) {

        System.out.println("\n" + location.getLocationId()
                + " - " + location.getName());

        System.out.printf("%-10s %-20s %10s%n",
                "Code", "Product", "Quantity");

        for (Map.Entry<String, Integer> entry : location.getInventory().entrySet()) {

            Product product = inventory.findProduct(entry.getKey());

            String productName = product == null
                    ? "Unknown product"
                    : product.getName();

            System.out.printf("%-10s %-20s %10d%n",
                    entry.getKey(),
                    productName,
                    entry.getValue());
        }
    }

    private void addProduct() {

        printHeading("ADD PRODUCT");

        String code = input.readMatchingString(
                "Product code: ",
                "P[0-9]{3,}",
                "Invalid product code. Example: P001.");

        String name = input.readMinimumLengthString(
                "Product name: ", 2);

        String category = input.readMinimumLengthString(
                "Category: ", 2);

        String supplierId = input.readMatchingString(
                "Supplier ID: ",
                "SUP[0-9]{3,}",
                "Invalid supplier ID. Example: SUP001.");

        String supplierName = input.readMinimumLengthString(
                "Supplier name: ", 2);

        String supplierEmail = input.readMatchingString(
                "Supplier email: ",
                "[^\\s@]+@[^\\s@]+\\.[^\\s@]+",
                "Invalid email address.");

        Supplier supplier = new Supplier(
                supplierId, supplierName, supplierEmail);

        Product product = new Product(
                code, name, category, supplier);

        if (inventory.addProduct(product)) {

            System.out.println("Product added successfully.");

        } else {

            System.out.println("Product code already exists.");
        }
    }

    private void removeProduct() {

        String code = input.readString("Product code: ");

        String confirmation = input.readString(
                "Remove product and associated stock? (yes/no): ");

        if (!confirmation.equalsIgnoreCase("yes")) {

            System.out.println("Operation cancelled.");
            return;
        }

        if (inventory.removeProduct(code)) {

            System.out.println("Product removed successfully.");

        } else {

            System.out.println("Product not found.");
        }
    }

    private void searchProduct() {

        String code = input.readString("Product code: ");

        Product product = inventory.findProduct(code);

        if (product == null) {

            System.out.println("Product not found.");
            return;
        }

        displayProducts(List.of(product));
    }

    private void searchCategory() {

        String category = input.readString("Category: ");

        displayProducts(
                inventory.findProductsByCategory(category));
    }

    private void searchAvailableCentres() {

        String code = input.readString("Product code: ");

        if (inventory.findProduct(code) == null) {

            System.out.println("Product not found.");
            return;
        }

        List<DistributionCentre> centres = inventory.findCentresWithProduct(code);

        if (centres.isEmpty()) {

            System.out.println(
                    "No distribution centres currently hold this product.");

            return;
        }

        System.out.printf("%-10s %-35s %10s%n",
                "ID", "Distribution centre", "Stock");

        for (DistributionCentre centre : centres) {

            System.out.printf("%-10s %-35s %10d%n",
                    centre.getLocationId(),
                    centre.getName(),
                    centre.getStock(code));
        }
    }

    private StockLocation findLocation(String locationId) {

        StockLocation location = inventory.findDistributionCentre(locationId);

        if (location == null) {

            location = inventory.findStore(locationId);
        }

        if (location == null) {

            throw new IllegalArgumentException(
                    "Stock location not found.");
        }

        return location;
    }

    private void updateStock() {

        String locationId = input.readString("Location ID: ");
        String productCode = input.readString("Product code: ");

        StockLocation location = findLocation(locationId);

        int quantity = input.readInt(
                "New stock quantity: ", 0, Integer.MAX_VALUE);

        if (location instanceof DistributionCentre) {

            inventory.updateDistributionCentreStock(
                    locationId, productCode, quantity);

        } else {

            inventory.updateStoreStock(
                    locationId, productCode, quantity);
        }

        System.out.println("Stock updated successfully.");
    }

    private void receiveDelivery() {

        String centreId = input.readString(
                "Distribution centre ID: ");

        String productCode = input.readString("Product code: ");

        int quantity = input.readInt(
                "Delivery quantity: ", 1, Integer.MAX_VALUE);

        inventory.receiveDelivery(
                centreId, productCode, quantity);

        System.out.println("Delivery received successfully.");
    }

    private void displayLowStock() {

        String locationId = input.readString("Location ID: ");

        StockLocation location = findLocation(locationId);

        int threshold = input.readInt(
                "Low-stock threshold: ", 0, Integer.MAX_VALUE);

        List<Product> products = inventory.findLowStockProducts(location, threshold);

        if (products.isEmpty()) {

            System.out.println("No low-stock products found.");
            return;
        }

        System.out.printf("%-10s %-20s %10s%n",
                "Code", "Product", "Stock");

        for (Product product : products) {

            System.out.printf("%-10s %-20s %10d%n",
                    product.getProductCode(),
                    product.getName(),
                    location.getStock(product.getProductCode()));
        }
    }

    private void updateStockRequirement() {

        String storeId = input.readString("Store ID: ");
        String productCode = input.readString("Product code: ");

        int quantity = input.readInt(
                "Required stock quantity: ", 0, Integer.MAX_VALUE);

        inventory.updateStoreRequirement(
                storeId, productCode, quantity);

        System.out.println("Stock requirement updated successfully.");
    }

    private void addStore() {

        String id = input.readMatchingString(
                "Store ID: ",
                "S[0-9]{3,}",
                "Invalid store ID. Example: S001.");

        String name = input.readMinimumLengthString(
                "Store name: ", 2);

        if (inventory.findDistributionCentre(id) != null) {

            System.out.println("Location ID already exists.");
            return;
        }

        if (inventory.addStore(new Store(id, name))) {

            System.out.println("Supermarket added successfully.");

        } else {

            System.out.println("Store ID already exists.");
        }
    }

    private void addDistributionCentre() {

        String id = input.readMatchingString(
                "Distribution centre ID: ",
                "DC[0-9]{3,}",
                "Invalid centre ID. Example: DC001.");

        String name = input.readMinimumLengthString(
                "Distribution centre name: ", 2);

        if (inventory.findStore(id) != null) {

            System.out.println("Location ID already exists.");
            return;
        }

        if (inventory.addDistributionCentre(
                new DistributionCentre(id, name))) {

            System.out.println(
                    "Distribution centre added successfully.");

        } else {

            System.out.println("Distribution centre ID already exists.");
        }
    }

    private void removeLocation() {

        String id = input.readString("Location ID: ");

        StockLocation location = findLocation(id);

        String confirmation = input.readString(
                "Remove location and its inventory? (yes/no): ");

        if (!confirmation.equalsIgnoreCase("yes")) {

            System.out.println("Operation cancelled.");
            return;
        }

        boolean removed;

        if (location instanceof DistributionCentre) {

            removed = inventory.removeDistributionCentre(id);

        } else {

            removed = inventory.removeStore(id);
        }

        if (removed) {

            System.out.println("Location removed successfully.");

        } else {

            System.out.println("Location could not be removed.");
        }
    }

    private void displayRequests(
            Collection<ReplenishmentRequest> requestList) {

        if (requestList.isEmpty()) {

            System.out.println("No requests found.");
            return;
        }

        System.out.printf(
                "%-10s %-8s %-8s %10s %10s %10s %-10s %-22s %-20s%n",
                "Request", "Store", "Product",
                "Requested", "Fulfilled", "Remaining",
                "Priority", "Status", "Deadline");

        for (ReplenishmentRequest request : requestList) {

            System.out.printf(
                    "%-10s %-8s %-8s %10d %10d %10d %-10s %-22s %-20s%n",
                    request.getRequestId(),
                    request.getStoreId(),
                    request.getProductCode(),
                    request.getRequestedQuantity(),
                    request.getFulfilledQuantity(),
                    request.getRemainingQuantity(),
                    request.getPriority(),
                    request.getStatus(),
                    request.getDeadline());
        }
    }

    private RequestPriority selectPriority() {

        System.out.println("1. LOW");
        System.out.println("2. MEDIUM");
        System.out.println("3. HIGH");
        System.out.println("4. URGENT");

        int choice = input.readInt(
                "Select priority: ", 1, 4);

        return switch (choice) {

            case 1 -> RequestPriority.LOW;
            case 2 -> RequestPriority.MEDIUM;
            case 3 -> RequestPriority.HIGH;
            case 4 -> RequestPriority.URGENT;

            default -> throw new IllegalArgumentException(
                    "Invalid priority.");
        };
    }

    private void registerRequest() {

        printHeading("REGISTER REPLENISHMENT REQUEST");

        String requestId = input.readMatchingString(
                "Request ID: ",
                "REQ[0-9]{3,}",
                "Invalid request ID. Example: REQ001.");
        String storeId = input.readString("Store ID: ");
        String productCode = input.readString("Product code: ");

        Store store = inventory.findStore(storeId);

        if (store == null) {

            System.out.println("Store not found.");
            return;
        }

        if (inventory.findProduct(productCode) == null) {

            System.out.println("Product not found.");
            return;
        }

        if (requests.findRequest(requestId) != null) {

            System.out.println("Request ID already exists.");
            return;
        }

        int quantity = input.readInt(
                "Requested quantity: ", 1, Integer.MAX_VALUE);

        double expectedDemand = input.readDouble(
                "Expected daily demand: ", 0.0);

        RequestPriority priority = selectPriority();

        LocalDateTime requestTime = LocalDateTime.now();

        LocalDateTime deadline = input.readDateTime(
                "Deadline (YYYY-MM-DD HH:MM): ");

        int currentStock = store.getStock(productCode);

        ReplenishmentRequest request = new ReplenishmentRequest(
                requestId,
                storeId,
                productCode,
                quantity,
                currentStock,
                expectedDemand,
                priority,
                requestTime,
                deadline);

        if (requests.registerRequest(request)) {

            System.out.println("Request registered successfully.");

        } else {

            System.out.println("Request could not be registered.");
        }
    }

    private void cancelRequest() {

        String requestId = input.readString("Request ID: ");

        if (requests.cancelRequest(requestId)) {

            System.out.println("Request cancelled successfully.");

        } else {

            System.out.println(
                    "Request not found or no longer active.");
        }
    }

    private void updateRequestPriority() {

        String requestId = input.readString("Request ID: ");

        RequestPriority priority = selectPriority();

        if (requests.updateRequestPriority(requestId, priority)) {

            System.out.println("Request priority updated.");

        } else {

            System.out.println(
                    "Request not found or no longer active.");
        }
    }

    private void updateExpectedDemand() {

        String requestId = input.readString("Request ID: ");

        double expectedDemand = input.readDouble(
                "New expected daily demand: ", 0.0);

        if (requests.updateExpectedDemand(
                requestId, expectedDemand)) {

            System.out.println("Expected demand updated.");

        } else {

            System.out.println(
                    "Request not found or no longer active.");
        }
    }

    private void displayNextRequest() {

        ReplenishmentRequest request = requests.peekNextRequest();

        if (request == null) {

            System.out.println("No active requests.");
            return;
        }

        System.out.println("Next request by static priority:");

        displayRequests(List.of(request));
    }

    private void allocateIndividualRequest() {

        String requestId = input.readString("Request ID: ");

        ReplenishmentRequest request = requests.findRequest(requestId);

        if (request == null || !request.isActive()) {

            System.out.println(
                    "Request not found or no longer active.");

            return;
        }

        int allocated = allocation.allocateRequest(
                requestId, LocalDateTime.now());

        System.out.println("Units allocated: " + allocated);

        System.out.println("Remaining quantity: "
                + request.getRemainingQuantity());

        System.out.println("Request status: "
                + request.getStatus());
    }

    private void processAllocation(AllocationStrategy strategy) {

        printHeading("PROCESS REPLENISHMENT REQUESTS");

        System.out.println("Selected strategy: " + strategy);

        List<ReplenishmentRequest> activeRequests = requests.getActiveRequests();

        if (activeRequests.isEmpty()) {

            System.out.println("No active requests.");
            return;
        }

        long outstandingBefore = 0;

        for (ReplenishmentRequest request : activeRequests) {

            outstandingBefore += request.getRemainingQuantity();
        }

        System.out.println("Active requests: "
                + activeRequests.size());

        System.out.println("Outstanding units: "
                + outstandingBefore);

        String confirmation = input.readString(
                "Process requests? (yes/no): ");

        if (!confirmation.equalsIgnoreCase("yes")) {

            System.out.println("Operation cancelled.");
            return;
        }

        long allocated = allocation.allocatePendingRequests(
                strategy, LocalDateTime.now());

        long outstandingAfter = 0;

        for (ReplenishmentRequest request : requests.getActiveRequests()) {

            outstandingAfter += request.getRemainingQuantity();
        }

        double fulfilmentRate = outstandingBefore == 0
                ? 0.0
                : allocated * 100.0 / outstandingBefore;

        printHeading("ALLOCATION RESULTS");

        System.out.printf("%-30s %d%n",
                "Outstanding units before:", outstandingBefore);

        System.out.printf("%-30s %d%n",
                "Units allocated:", allocated);

        System.out.printf("%-30s %d%n",
                "Outstanding units after:", outstandingAfter);

        System.out.printf("%-30s %.2f%%%n",
                "Batch fulfilment rate:", fulfilmentRate);

        System.out.printf("%-30s %d%n",
                "Remaining active requests:",
                requests.getPendingRequestCount());

        System.out.println("\nUpdated request statuses:");

        displayRequests(activeRequests);
    }

    private void displayAllocationHistory() {

        List<AllocationRecord> history = allocation.getAllocationHistory();

        if (history.isEmpty()) {

            System.out.println("No allocations recorded.");
            return;
        }

        printHeading("ALLOCATION HISTORY");

        System.out.printf(
                "%-10s %-10s %-10s %-10s %10s %-25s%n",
                "Request", "Centre", "Store",
                "Product", "Quantity", "Allocation time");

        long totalQuantity = 0;

        for (AllocationRecord record : history) {

            System.out.printf(
                    "%-10s %-10s %-10s %-10s %10d %-25s%n",
                    record.getRequestId(),
                    record.getCentreId(),
                    record.getStoreId(),
                    record.getProductCode(),
                    record.getQuantity(),
                    record.getAllocationTime());

            totalQuantity += record.getQuantity();
        }

        System.out.println("\nTotal allocation records: "
                + history.size());

        System.out.println("Total units allocated: "
                + totalQuantity);
    }

    private void recordDemand() {

        String storeId = input.readString("Store ID: ");
        String productCode = input.readString("Product code: ");

        LocalDate date = input.readDate(
                "Observation date (YYYY-MM-DD): ");

        int quantity = input.readInt(
                "Demand quantity: ", 0, Integer.MAX_VALUE);

        demand.recordDemand(new DemandRecord(
                storeId, productCode, date, quantity));

        System.out.println("Demand observation recorded.");

        System.out.println("Total recorded demand for this day: "
                + demand.getDailyDemand(
                        storeId, productCode, date));
    }

    private void displayDemandHistory() {

        String storeId = input.readString("Store ID: ");
        String productCode = input.readString("Product code: ");

        LocalDate startDate = input.readDate("Start date: ");
        LocalDate endDate = input.readDate("End date: ");

        NavigableMap<LocalDate, Long> history = demand.getDemandBetween(
                storeId, productCode,
                startDate, endDate);

        if (history.isEmpty()) {

            System.out.println("No demand observations found.");
            return;
        }

        System.out.printf("%-15s %15s%n",
                "Date", "Demand");

        for (Map.Entry<LocalDate, Long> entry : history.entrySet()) {

            System.out.printf("%-15s %15d%n",
                    entry.getKey(),
                    entry.getValue());
        }
    }

    private void displayDemandStatistics() {

        String storeId = input.readString("Store ID: ");
        String productCode = input.readString("Product code: ");

        LocalDate startDate = input.readDate("Start date: ");
        LocalDate endDate = input.readDate("End date: ");

        DemandStatistics statistics = demand.getDemandStatistics(
                storeId, productCode,
                startDate, endDate);

        if (statistics.observationCount() == 0) {

            System.out.println("No demand observations found.");
            return;
        }

        printHeading("DEMAND STATISTICS");

        System.out.printf("%-25s %d%n",
                "Total demand:", statistics.totalDemand());

        System.out.printf("%-25s %.2f%n",
                "Average daily demand:", statistics.averageDemand());

        System.out.printf("%-25s %d%n",
                "Minimum daily demand:", statistics.minimumDemand());

        System.out.printf("%-25s %d%n",
                "Maximum daily demand:", statistics.maximumDemand());

        System.out.printf("%-25s %d%n",
                "Recorded observations:", statistics.observationCount());
    }

    private void displayDemandForecast() {

        String storeId = input.readString("Store ID: ");
        String productCode = input.readString("Product code: ");

        LocalDate endDate = input.readDate(
                "Historical window end date: ");

        int windowDays = input.readInt(
                "Historical window (days): ", 1, 3650);

        int forecastDays = input.readInt(
                "Forecast horizon (days): ", 1, 3650);

        LocalDate startDate = endDate.minusDays(windowDays - 1L);

        DemandStatistics statistics = demand.getDemandStatistics(
                storeId, productCode,
                startDate, endDate);

        if (statistics.observationCount() == 0) {

            System.out.println("Insufficient historical demand data.");
            return;
        }

        double dailyForecast = demand.forecastDailyDemand(
                storeId, productCode, endDate, windowDays);

        printHeading("DEMAND FORECAST");

        System.out.printf("Forecast daily demand: %.2f units%n",
                dailyForecast);

        System.out.printf("Predicted demand over %d days: %.2f units%n",
                forecastDays, dailyForecast * forecastDays);

        System.out.println("Historical observations used: "
                + statistics.observationCount());

        System.out.println(
                "Forecast assumes demand remains approximately constant.");
    }

    private void displayDemandGrowth() {

        String storeId = input.readString("Store ID: ");
        String productCode = input.readString("Product code: ");

        LocalDate endDate = input.readDate("End date: ");

        int windowDays = input.readInt(
                "Comparison window (days): ", 1, 3650);

        OptionalDouble growth = demand.getDemandGrowth(
                storeId, productCode, endDate, windowDays);

        if (growth.isEmpty()) {

            System.out.println(
                    "Growth cannot be calculated from available data.");

            return;
        }

        double percentage = growth.getAsDouble();

        System.out.printf("Demand growth: %+.2f%%%n", percentage);

        if (percentage > 0) {

            System.out.println("Demand is increasing.");

        } else if (percentage < 0) {

            System.out.println("Demand is decreasing.");

        } else {

            System.out.println("Demand is unchanged.");
        }
    }

    private void displayDemandRanking(boolean rankProducts) {

        LocalDate startDate = input.readDate("Start date: ");
        LocalDate endDate = input.readDate("End date: ");

        List<RankedDemand> rankings;

        if (rankProducts) {

            rankings = demand.rankProductsByDemand(
                    startDate, endDate);

            printHeading("PRODUCT DEMAND RANKING");

        } else {

            rankings = demand.rankStoresByDemand(
                    startDate, endDate);

            printHeading("STORE DEMAND RANKING");
        }

        if (rankings.isEmpty()) {

            System.out.println("No demand rankings available.");
            return;
        }

        System.out.printf("%-6s %-10s %-30s %15s%n",
                "Rank", "ID", "Name", "Total demand");

        int position = 1;

        for (RankedDemand entry : rankings) {

            String name;

            if (rankProducts) {

                name = inventory.findProduct(entry.id()).getName();

            } else {

                name = inventory.findStore(entry.id()).getName();
            }

            System.out.printf("%-6d %-10s %-30s %15d%n",
                    position,
                    entry.id(),
                    name,
                    entry.totalDemand());

            position++;
        }

        System.out.println("\nHighest demand: "
                + rankings.getFirst().id());

        System.out.println("Lowest recorded demand: "
                + rankings.getLast().id());
    }

    private void displayHighDemandStores() {

        String productCode = input.readString("Product code: ");

        LocalDate startDate = input.readDate("Start date: ");
        LocalDate endDate = input.readDate("End date: ");

        int threshold = input.readInt(
                "Daily high-demand threshold: ",
                1, Integer.MAX_VALUE);

        int percentage = input.readInt(
                "Minimum percentage of high-demand days: ",
                1, 100);

        int minimumObservations = input.readInt(
                "Minimum recorded observations: ",
                1, 3650);

        List<String> stores = demand.findConsistentlyHighDemandStores(
                productCode,
                startDate,
                endDate,
                threshold,
                percentage / 100.0,
                minimumObservations);

        if (stores.isEmpty()) {

            System.out.println(
                    "No stores satisfy the high-demand criteria.");

            return;
        }

        printHeading("CONSISTENTLY HIGH-DEMAND STORES");

        for (String storeId : stores) {

            Store store = inventory.findStore(storeId);

            System.out.println(storeId + " - " + store.getName());
        }

        System.out.println("\nMatching stores: " + stores.size());
    }

    private void displayWeeklyPattern() {

        String storeId = input.readString("Store ID: ");
        String productCode = input.readString("Product code: ");

        Map<java.time.DayOfWeek, Double> pattern = demand.getWeeklyDemandPattern(
                storeId, productCode);

        if (pattern.isEmpty()) {

            System.out.println("No weekly demand data available.");
            return;
        }

        printHeading("WEEKLY DEMAND PATTERN");

        System.out.printf("%-15s %20s%n",
                "Day", "Average demand");

        for (var entry : pattern.entrySet()) {

            System.out.printf("%-15s %20.2f%n",
                    entry.getKey(),
                    entry.getValue());
        }
    }

    private void displayMonthlyPattern() {

        String storeId = input.readString("Store ID: ");
        String productCode = input.readString("Product code: ");

        Map<java.time.Month, Double> pattern = demand.getMonthlyDemandPattern(
                storeId, productCode);

        if (pattern.isEmpty()) {

            System.out.println("No monthly demand data available.");
            return;
        }

        printHeading("MONTHLY DEMAND PATTERN");

        System.out.printf("%-15s %20s%n",
                "Month", "Average daily demand");

        for (var entry : pattern.entrySet()) {

            System.out.printf("%-15s %20.2f%n",
                    entry.getKey(),
                    entry.getValue());
        }
    }

    private void displayDemandSpikes() {

        LocalDate date = input.readDate(
                "Date to analyse (YYYY-MM-DD): ");

        int baselineDays = input.readInt(
                "Historical baseline (days): ", 1, 3650);

        double multiplier = input.readDouble(
                "Spike multiplier (e.g. 1.5): ", 1.01);

        int minimumObservations = input.readInt(
                "Minimum historical observations: ",
                1, baselineDays);

        List<StoreProductKey> spikes = demand.findDemandSpikes(
                date,
                baselineDays,
                multiplier,
                minimumObservations);

        if (spikes.isEmpty()) {

            System.out.println("No unusual demand spikes detected.");
            return;
        }

        printHeading("DETECTED DEMAND SPIKES");

        System.out.printf("%-10s %-10s %15s%n",
                "Store", "Product", "Daily demand");

        for (StoreProductKey key : spikes) {

            long quantity = demand.getDailyDemand(
                    key.storeId(),
                    key.productCode(),
                    date);

            System.out.printf("%-10s %-10s %15d%n",
                    key.storeId(),
                    key.productCode(),
                    quantity);
        }

        System.out.println("\nDetected spikes: " + spikes.size());
    }

    private void shortageMenu() {

        while (true) {

            printHeading("STOCK SHORTAGE ANALYSIS");

            System.out.println("1. Display current store shortages");
            System.out.println("2. Rank stores by stock shortage");
            System.out.println("3. Predict emerging stock shortages");
            System.out.println("0. Return to main menu");

            int choice = input.readInt(
                    "\nSelect an option: ", 0, 3);

            switch (choice) {

                case 1 -> displayStoreShortages();
                case 2 -> displayStoreShortageRanking();
                case 3 -> displayShortagePredictions();

                case 0 -> {
                    return;
                }
            }
        }
    }

    private void displayStoreShortages() {

        String storeId = input.readString("Store ID: ");

        Store store = inventory.findStore(storeId);

        if (store == null) {

            System.out.println("Store not found.");
            return;
        }

        printHeading("CURRENT STOCK SHORTAGES");

        System.out.printf("%-10s %-20s %10s %10s %10s%n",
                "Code", "Product", "Stock",
                "Required", "Shortage");

        long totalShortage = 0;

        for (String productCode : store.getStockRequirements().keySet()) {

            int shortage = store.getStockShortage(productCode);

            if (shortage == 0) {
                continue;
            }

            Product product = inventory.findProduct(productCode);

            if (product == null) {
                continue;
            }

            System.out.printf("%-10s %-20s %10d %10d %10d%n",
                    productCode,
                    product.getName(),
                    store.getStock(productCode),
                    store.getStockRequirement(productCode),
                    shortage);

            totalShortage += shortage;
        }

        System.out.println("\nTotal shortage: "
                + totalShortage + " units");
    }

    private void displayStoreShortageRanking() {

        List<StoreShortage> rankings = inventory.rankStoresByShortage();

        if (rankings.isEmpty()) {

            System.out.println("No current store shortages.");
            return;
        }

        printHeading("STORE SHORTAGE RANKING");

        System.out.printf("%-6s %-10s %-30s %15s %15s%n",
                "Rank", "Store ID", "Store",
                "Total shortage", "Products affected");

        int position = 1;

        for (StoreShortage entry : rankings) {

            Store store = inventory.findStore(entry.storeId());

            System.out.printf("%-6d %-10s %-30s %15d %15d%n",
                    position,
                    entry.storeId(),
                    store.getName(),
                    entry.totalShortage(),
                    entry.affectedProducts());

            position++;
        }
    }

    private void displayShortagePredictions() {

        LocalDate endDate = input.readDate(
                "Historical window end date: ");

        int historyWindow = input.readInt(
                "Historical window (days): ", 1, 3650);

        int forecastDays = input.readInt(
                "Forecast horizon (days): ", 1, 3650);

        int minimumObservations = input.readInt(
                "Minimum historical observations: ",
                1, historyWindow);

        List<ShortagePrediction> predictions = demand.predictShortages(
                endDate,
                historyWindow,
                forecastDays,
                minimumObservations);

        if (predictions.isEmpty()) {

            System.out.println(
                    "No emerging shortages identified from available data.");

            return;
        }

        printHeading("PREDICTED STOCK SHORTAGES");

        System.out.printf(
                "%-10s %-10s %10s %15s %15s %15s %15s%n",
                "Store", "Product", "Stock",
                "Daily demand", "Total demand",
                "Shortage", "Days of stock");

        for (ShortagePrediction prediction : predictions) {

            System.out.printf(
                    "%-10s %-10s %10d %15.2f %15.2f %15.2f %15.2f%n",
                    prediction.storeId(),
                    prediction.productCode(),
                    prediction.currentStock(),
                    prediction.forecastDailyDemand(),
                    prediction.predictedDemand(),
                    prediction.predictedShortage(),
                    prediction.daysOfStockRemaining());
        }

        System.out.println("\nPredicted shortages: "
                + predictions.size());

        System.out.println(
                "Predictions assume constant demand and no incoming stock.");
    }
}
