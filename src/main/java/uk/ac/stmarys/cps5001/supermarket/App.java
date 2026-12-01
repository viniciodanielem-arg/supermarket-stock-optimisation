package uk.ac.stmarys.cps5001.supermarket;

import uk.ac.stmarys.cps5001.supermarket.service.*;
import uk.ac.stmarys.cps5001.supermarket.simulation.DemoData;
import uk.ac.stmarys.cps5001.supermarket.ui.*;

import java.time.LocalDateTime;
import java.util.Scanner;

public class App {

    public static void main(String[] args) {

        InventoryService inventory = new InventoryService();

        RequestService requests =
                new RequestService(inventory);

        DemandService demand =
                new DemandService(inventory);

        AllocationService allocation =
                new AllocationService(
                        inventory, requests, demand);

        DemoData.populate(
                inventory,
                requests,
                demand,
                LocalDateTime.now());

        try (Scanner scanner = new Scanner(System.in)) {

            ConsoleInput input = new ConsoleInput(scanner);

            ConsoleUI console = new ConsoleUI(
                    inventory,
                    requests,
                    allocation,
                    demand,
                    input);

            console.run();
        }
    }
}
