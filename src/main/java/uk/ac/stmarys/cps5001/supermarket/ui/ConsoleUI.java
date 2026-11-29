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

        for (DistributionCentre centre
                : inventory.getDistributionCentres()) {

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
        System.out.println("Inventory management");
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
}
