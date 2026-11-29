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

    private void requestMenu() {
        System.out.println("Replenishment requests");
    }

    private void allocationMenu() {
        System.out.println("Stock allocation");
    }

    private void demandMenu() {
        System.out.println("Demand analysis");
    }

    private void shortageMenu() {
        System.out.println("Shortage predictions");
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

        String code = input.readString("Product code: ");
        String name = input.readString("Product name: ");
        String category = input.readString("Category: ");

        String supplierId = input.readString("Supplier ID: ");
        String supplierName = input.readString("Supplier name: ");
        String supplierEmail = input.readString("Supplier email: ");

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

        String id = input.readString("Store ID: ");
        String name = input.readString("Store name: ");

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

        String id = input.readString("Distribution centre ID: ");
        String name = input.readString("Distribution centre name: ");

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
}
