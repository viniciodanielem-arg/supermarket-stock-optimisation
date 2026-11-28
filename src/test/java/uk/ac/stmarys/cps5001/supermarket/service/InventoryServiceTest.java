package uk.ac.stmarys.cps5001.supermarket.service;

import uk.ac.stmarys.cps5001.supermarket.model.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashSet;

class InventoryServiceTest {

        private InventoryService inventory;
        private Supplier supplier;
        private Product milk;
        private Product bread;
        private Store store;
        private DistributionCentre centre;

        @BeforeEach
        void setUp() {

                inventory = new InventoryService();

                supplier = new Supplier(
                                "SUP001", "Test Supplier", "test@example.com");

                milk = new Product(
                                "P001", "Milk", "Dairy", supplier);

                bread = new Product(
                                "P002", "Bread", "Bakery", supplier);

                store = new Store("S001", "London Store");

                centre = new DistributionCentre(
                                "DC001", "London Distribution Centre");

                inventory.addProduct(milk);
                inventory.addProduct(bread);

                inventory.addStore(store);
                inventory.addDistributionCentre(centre);
        }

        @Test
        void testProductRegistration() {

                assertEquals(milk, inventory.findProduct("P001"));
                assertEquals(bread, inventory.findProduct("P002"));

                assertEquals(2, inventory.getProducts().size());

                assertFalse(inventory.addProduct(milk));
        }

        @Test
        void testCategorySearch() {

                assertEquals(1,
                                inventory.findProductsByCategory("Dairy").size());

                assertTrue(
                                inventory.findProductsByCategory("Dairy").contains(milk));

                assertTrue(
                                inventory.findProductsByCategory("Frozen").isEmpty());
        }

        @Test
        void testCategoryNormalisation() {

                assertTrue(
                                inventory.findProductsByCategory("  DAIRY  ").contains(milk));
        }

        @Test
        void testIndexedAndLinearCategorySearch() {

                assertEquals(
                                new HashSet<>(inventory.findProductsByCategoryLinear("Dairy")),
                                new HashSet<>(inventory.findProductsByCategory("Dairy")));
        }

        @Test
        void testAvailabilityIndex() {

                assertTrue(
                                inventory.findCentresWithProduct("P001").isEmpty());

                inventory.updateDistributionCentreStock("DC001", "P001", 100);

                assertTrue(
                                inventory.findCentresWithProduct("P001").contains(centre));

                inventory.updateDistributionCentreStock("DC001", "P001", 0);

                assertTrue(
                                inventory.findCentresWithProduct("P001").isEmpty());
        }

        @Test
        void testAvailabilityAcrossMultipleCentres() {

                DistributionCentre secondCentre = new DistributionCentre("DC002", "Second Centre");

                inventory.addDistributionCentre(secondCentre);

                inventory.updateDistributionCentreStock("DC001", "P001", 100);
                inventory.updateDistributionCentreStock("DC002", "P001", 200);

                assertEquals(2,
                                inventory.findCentresWithProduct("P001").size());

                inventory.updateDistributionCentreStock("DC001", "P001", 0);

                assertEquals(1,
                                inventory.findCentresWithProduct("P001").size());

                assertTrue(
                                inventory.findCentresWithProduct("P001")
                                                .contains(secondCentre));
        }

        @Test
        void testIndexedAndLinearAvailabilitySearch() {

                inventory.updateDistributionCentreStock("DC001", "P001", 100);

                assertEquals(
                                new HashSet<>(inventory.findCentresWithProductLinear("P001")),
                                new HashSet<>(inventory.findCentresWithProduct("P001")));
        }

        @Test
        void testStockTransfer() {

                inventory.updateDistributionCentreStock("DC001", "P001", 100);
                inventory.updateStoreStock("S001", "P001", 20);

                assertTrue(
                                inventory.transferStock("DC001", "S001", "P001", 40));

                assertEquals(60, centre.getStock("P001"));
                assertEquals(60, store.getStock("P001"));
        }

        @Test
        void testInsufficientStockTransfer() {

                inventory.updateDistributionCentreStock("DC001", "P001", 100);
                inventory.updateStoreStock("S001", "P001", 20);

                assertFalse(
                                inventory.transferStock("DC001", "S001", "P001", 150));

                assertEquals(100, centre.getStock("P001"));
                assertEquals(20, store.getStock("P001"));
        }

        @Test
        void testTransferDepletesCentreStock() {

                inventory.updateDistributionCentreStock("DC001", "P001", 100);

                assertTrue(
                                inventory.transferStock("DC001", "S001", "P001", 100));

                assertEquals(0, centre.getStock("P001"));
                assertEquals(100, store.getStock("P001"));

                assertTrue(
                                inventory.findCentresWithProduct("P001").isEmpty());
        }

        @Test
        void testReceiveDelivery() {

                inventory.receiveDelivery("DC001", "P001", 100);
                inventory.receiveDelivery("DC001", "P001", 50);

                assertEquals(150, centre.getStock("P001"));

                assertTrue(
                                inventory.findCentresWithProduct("P001").contains(centre));
        }

        @Test
        void testLowStockSearch() {

                inventory.updateStoreStock("S001", "P001", 10);
                inventory.updateStoreStock("S001", "P002", 100);

                assertEquals(1,
                                inventory.findLowStockProducts(store, 20).size());

                assertTrue(
                                inventory.findLowStockProducts(store, 20).contains(milk));
        }

        @Test
        void testStoreShortages() {

                inventory.updateStoreRequirement("S001", "P001", 100);
                inventory.updateStoreStock("S001", "P001", 30);

                inventory.updateStoreRequirement("S001", "P002", 50);
                inventory.updateStoreStock("S001", "P002", 50);

                assertEquals(70, store.getStockShortage("P001"));
                assertEquals(0, store.getStockShortage("P002"));

                assertEquals(1, inventory.findStoreShortages("S001").size());

                assertTrue(
                                inventory.findStoreShortages("S001").contains(milk));
        }

        @Test
        void testProductRemoval() {

                inventory.updateDistributionCentreStock("DC001", "P001", 100);
                inventory.updateStoreStock("S001", "P001", 20);
                inventory.updateStoreRequirement("S001", "P001", 50);

                assertTrue(inventory.removeProduct("P001"));

                assertNull(inventory.findProduct("P001"));

                assertTrue(
                                inventory.findProductsByCategory("Dairy").isEmpty());

                assertTrue(
                                inventory.findCentresWithProduct("P001").isEmpty());

                assertFalse(centre.getInventory().containsKey("P001"));
                assertFalse(store.getInventory().containsKey("P001"));
                assertFalse(store.getStockRequirements().containsKey("P001"));

                assertFalse(inventory.removeProduct("P001"));
        }

        @Test
        void testStoreRemoval() {

                assertTrue(inventory.removeStore("S001"));

                assertNull(inventory.findStore("S001"));

                assertTrue(inventory.getStores().isEmpty());

                assertFalse(inventory.removeStore("S001"));
        }

        @Test
        void testDistributionCentreRemoval() {

                DistributionCentre secondCentre = new DistributionCentre("DC002", "Second Centre");

                inventory.addDistributionCentre(secondCentre);

                inventory.updateDistributionCentreStock("DC001", "P001", 100);
                inventory.updateDistributionCentreStock("DC002", "P001", 200);

                assertTrue(inventory.removeDistributionCentre("DC001"));

                assertNull(inventory.findDistributionCentre("DC001"));

                assertEquals(1,
                                inventory.findCentresWithProduct("P001").size());

                assertTrue(
                                inventory.findCentresWithProduct("P001")
                                                .contains(secondCentre));

                assertFalse(inventory.removeDistributionCentre("DC001"));
        }

        @Test
        void testRegisterCentreWithExistingStock() {

                DistributionCentre secondCentre = new DistributionCentre("DC002", "Second Centre");

                secondCentre.setStock("P001", 200);

                assertTrue(inventory.addDistributionCentre(secondCentre));

                assertTrue(
                                inventory.findCentresWithProduct("P001")
                                                .contains(secondCentre));
        }

        @Test
        void testRejectCentreWithUnknownProduct() {

                DistributionCentre secondCentre = new DistributionCentre("DC002", "Second Centre");

                secondCentre.setStock("P001", 100);
                secondCentre.setStock("UNKNOWN", 200);

                assertThrows(IllegalArgumentException.class,
                                () -> inventory.addDistributionCentre(secondCentre));

                assertNull(inventory.findDistributionCentre("DC002"));

                assertTrue(
                                inventory.findCentresWithProduct("P001").isEmpty());
        }

        @Test
        void testRejectStoreWithUnknownRequirement() {

                Store secondStore = new Store("S002", "Second Store");

                secondStore.setStockRequirement("UNKNOWN", 100);

                assertThrows(IllegalArgumentException.class,
                                () -> inventory.addStore(secondStore));

                assertNull(inventory.findStore("S002"));
        }

        @Test
        void testNegativeStockRejected() {

                assertThrows(IllegalArgumentException.class,
                                () -> inventory.updateDistributionCentreStock(
                                                "DC001", "P001", -10));

                assertEquals(0, centre.getStock("P001"));
        }

        @Test
        void testUnknownProductRejected() {

                assertThrows(IllegalArgumentException.class,
                                () -> inventory.updateStoreStock(
                                                "S001", "UNKNOWN", 100));
        }

        @Test
        void testInvalidTransferQuantity() {

                assertThrows(IllegalArgumentException.class,
                                () -> inventory.transferStock(
                                                "DC001", "S001", "P001", 0));

                assertThrows(IllegalArgumentException.class,
                                () -> inventory.transferStock(
                                                "DC001", "S001", "P001", -50));
        }

        @Test
        void testInvalidProductConstructor() {

                assertThrows(IllegalArgumentException.class,
                                () -> new Product("", "Milk", "Dairy", supplier));

                assertThrows(IllegalArgumentException.class,
                                () -> new Product("P003", "Milk", null, supplier));
        }

        @Test
        void testTransferOverflow() {

                inventory.updateDistributionCentreStock("DC001", "P001", 100);

                inventory.updateStoreStock(
                                "S001", "P001", Integer.MAX_VALUE);

                assertThrows(ArithmeticException.class,
                                () -> inventory.transferStock(
                                                "DC001", "S001", "P001", 50));

                assertEquals(100, centre.getStock("P001"));

                assertEquals(Integer.MAX_VALUE, store.getStock("P001"));
        }

        @Test
        void ranksStoresByTotalShortage() {

                Store secondStore = new Store("S002", "Second Store");

                inventory.addStore(secondStore);

                inventory.updateStoreRequirement("S001", "P001", 100);
                inventory.updateStoreStock("S001", "P001", 80);

                inventory.updateStoreRequirement("S002", "P001", 100);
                inventory.updateStoreStock("S002", "P001", 10);

                var rankings = inventory.rankStoresByShortage();

                assertEquals(2, rankings.size());

                assertEquals("S002", rankings.get(0).storeId());
                assertEquals(90L, rankings.get(0).totalShortage());

                assertEquals("S001", rankings.get(1).storeId());
                assertEquals(20L, rankings.get(1).totalShortage());
        }
}