package uk.ac.stmarys.cps5001.supermarket.service;

import uk.ac.stmarys.cps5001.supermarket.model.*;
import uk.ac.stmarys.cps5001.supermarket.algorithm.MergeSort;

import java.util.*;

/**
 * Manages products, stores, distribution centres and their stock levels.
 *
 * Stock modifications to registered locations must be performed
 * through this service to maintain consistency between inventory
 * data and the availability index.
 */
public class InventoryService {

    private final Map<String, Product> products;
    private final Map<String, Store> stores;
    private final Map<String, DistributionCentre> distributionCentres;

    private final Map<String, Set<String>> categoryIndex;
    private final Map<String, Set<String>> availabilityIndex;

    public InventoryService() {
        products = new HashMap<>();
        stores = new HashMap<>();
        distributionCentres = new HashMap<>();

        categoryIndex = new HashMap<>();
        availabilityIndex = new HashMap<>();
    }

    // Product management

    public boolean addProduct(Product product) {
        String productCode = product.getProductCode();

        if (products.containsKey(productCode)) {
            return false;
        }

        products.put(productCode, product);

        String category = normaliseCategory(product.getCategory());

        categoryIndex
                .computeIfAbsent(category, key -> new HashSet<>())
                .add(productCode);

        return true;
    }

    public Product findProduct(String productCode) {
        return products.get(productCode);
    }

    public Collection<Product> getProducts() {
        return Collections.unmodifiableCollection(products.values());
    }

    // Store management

    public boolean addStore(Store store) {

        String storeId = store.getLocationId();

        if (stores.containsKey(storeId)) {
            return false;
        }

        for (String productCode : store.getInventory().keySet()) {

            if (!products.containsKey(productCode)) {
                throw new IllegalArgumentException(
                        "Unregistered product: " + productCode);
            }
        }

        for (String productCode : store.getStockRequirements().keySet()) {

            if (!products.containsKey(productCode)) {
                throw new IllegalArgumentException(
                        "Unregistered product requirement: " + productCode);
            }
        }

        stores.put(storeId, store);

        return true;
    }

    public Store findStore(String storeId) {
        return stores.get(storeId);
    }

    public Collection<Store> getStores() {
        return Collections.unmodifiableCollection(stores.values());
    }

    // Distribution centre management

    public boolean addDistributionCentre(DistributionCentre centre) {

        String centreId = centre.getLocationId();

        if (distributionCentres.containsKey(centreId)) {
            return false;
        }

        for (String productCode : centre.getInventory().keySet()) {

            if (!products.containsKey(productCode)) {
                throw new IllegalArgumentException(
                        "Unregistered product: " + productCode);
            }
        }

        distributionCentres.put(centreId, centre);

        for (String productCode : centre.getInventory().keySet()) {

            int quantity = centre.getStock(productCode);

            updateAvailabilityIndex(centreId, productCode, quantity);
        }

        return true;
    }

    public DistributionCentre findDistributionCentre(String centreId) {
        return distributionCentres.get(centreId);
    }

    public Collection<DistributionCentre> getDistributionCentres() {
        return Collections.unmodifiableCollection(
                distributionCentres.values());
    }

    // Category searching

    public List<Product> findProductsByCategory(String category) {
        List<Product> results = new ArrayList<>();

        Set<String> productCodes = categoryIndex.get(
                normaliseCategory(category));

        if (productCodes == null) {
            return results;
        }

        for (String productCode : productCodes) {
            results.add(products.get(productCode));
        }

        return results;
    }

    // Alternative search for performance comparison

    public List<Product> findProductsByCategoryLinear(String category) {
        List<Product> results = new ArrayList<>();
        String normalisedCategory = normaliseCategory(category);

        for (Product product : products.values()) {
            if (normaliseCategory(product.getCategory())
                    .equals(normalisedCategory)) {

                results.add(product);
            }
        }

        return results;
    }

    private String normaliseCategory(String category) {
        return category.trim().toLowerCase(Locale.ROOT);
    }

    public void updateDistributionCentreStock(String centreId, String productCode, int quantity) {

        DistributionCentre centre = findDistributionCentre(centreId);

        if (centre == null) {
            throw new IllegalArgumentException(
                    "Distribution centre does not exist.");
        }

        if (findProduct(productCode) == null) {
            throw new IllegalArgumentException(
                    "Product does not exist.");
        }

        centre.setStock(productCode, quantity);

        updateAvailabilityIndex(centreId, productCode, quantity);
    }

    private void updateAvailabilityIndex(String centreId, String productCode, int quantity) {

        if (quantity > 0) {

            availabilityIndex
                    .computeIfAbsent(productCode, key -> new HashSet<>())
                    .add(centreId);

        } else {

            Set<String> centreIds = availabilityIndex.get(productCode);

            if (centreIds != null) {

                centreIds.remove(centreId);

                if (centreIds.isEmpty()) {
                    availabilityIndex.remove(productCode);
                }
            }
        }
    }

    public List<DistributionCentre> findCentresWithProduct(String productCode) {

        List<DistributionCentre> results = new ArrayList<>();

        Set<String> centreIds = availabilityIndex.get(productCode);

        if (centreIds == null) {
            return results;
        }

        for (String centreId : centreIds) {
            results.add(distributionCentres.get(centreId));
        }

        return results;
    }

    public List<DistributionCentre> findCentresWithProductLinear(String productCode) {

        List<DistributionCentre> results = new ArrayList<>();

        for (DistributionCentre centre : distributionCentres.values()) {

            if (centre.hasStock(productCode)) {
                results.add(centre);
            }
        }

        return results;
    }

    public void updateStoreStock(String storeId, String productCode, int quantity) {

        Store store = findStore(storeId);

        if (store == null) {
            throw new IllegalArgumentException("Store does not exist.");
        }

        if (findProduct(productCode) == null) {
            throw new IllegalArgumentException("Product does not exist.");
        }

        store.setStock(productCode, quantity);
    }

    public void updateStoreRequirement(String storeId, String productCode, int quantity) {

        Store store = findStore(storeId);

        if (store == null) {
            throw new IllegalArgumentException("Store does not exist.");
        }

        if (findProduct(productCode) == null) {
            throw new IllegalArgumentException("Product does not exist.");
        }

        store.setStockRequirement(productCode, quantity);
    }

    public List<Product> findLowStockProducts(StockLocation location, int threshold) {

        if (threshold < 0) {
            throw new IllegalArgumentException(
                    "Threshold cannot be negative.");
        }

        List<Product> results = new ArrayList<>();

        for (String productCode : location.getInventory().keySet()) {

            if (location.getStock(productCode) < threshold) {
                results.add(products.get(productCode));
            }
        }

        return results;
    }

    public List<Product> findStoreShortages(String storeId) {

        Store store = findStore(storeId);

        if (store == null) {
            throw new IllegalArgumentException("Store does not exist.");
        }

        List<Product> results = new ArrayList<>();

        for (String productCode : store.getStockRequirements().keySet()) {

            if (store.getStockShortage(productCode) > 0) {
                results.add(products.get(productCode));
            }
        }

        return results;
    }

    public boolean removeProduct(String productCode) {

        Product product = products.remove(productCode);

        if (product == null) {
            return false;
        }

        String category = normaliseCategory(product.getCategory());

        Set<String> productCodes = categoryIndex.get(category);

        if (productCodes != null) {
            productCodes.remove(productCode);

            if (productCodes.isEmpty()) {
                categoryIndex.remove(category);
            }
        }

        availabilityIndex.remove(productCode);

        for (Store store : stores.values()) {
            store.removeProduct(productCode);
        }

        for (DistributionCentre centre : distributionCentres.values()) {
            centre.removeProduct(productCode);
        }

        return true;
    }

    public boolean removeStore(String storeId) {
        return stores.remove(storeId) != null;
    }

    public boolean removeDistributionCentre(String centreId) {

        DistributionCentre centre = distributionCentres.remove(centreId);

        if (centre == null) {
            return false;
        }

        for (String productCode : centre.getInventory().keySet()) {
            updateAvailabilityIndex(centreId, productCode, 0);
        }

        return true;
    }

    public boolean transferStock(String centreId, String storeId, String productCode, int quantity) {

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Transfer quantity must be positive.");
        }

        DistributionCentre centre = findDistributionCentre(centreId);
        Store store = findStore(storeId);

        if (centre == null) {
            throw new IllegalArgumentException(
                    "Distribution centre does not exist.");
        }

        if (store == null) {
            throw new IllegalArgumentException(
                    "Store does not exist.");
        }

        if (findProduct(productCode) == null) {
            throw new IllegalArgumentException(
                    "Product does not exist.");
        }

        int centreStock = centre.getStock(productCode);
        int storeStock = store.getStock(productCode);

        if (centreStock < quantity) {
            return false;
        }

        int newCentreStock = centreStock - quantity;
        int newStoreStock = Math.addExact(storeStock, quantity);

        updateDistributionCentreStock(
                centreId, productCode, newCentreStock);

        updateStoreStock(
                storeId, productCode, newStoreStock);

        return true;
    }

    public void receiveDelivery(String centreId, String productCode, int quantity) {

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Delivery quantity must be positive.");
        }

        DistributionCentre centre = findDistributionCentre(centreId);

        if (centre == null) {
            throw new IllegalArgumentException(
                    "Distribution centre does not exist.");
        }

        int currentStock = centre.getStock(productCode);
        int newStock = Math.addExact(currentStock, quantity);

        updateDistributionCentreStock(
                centreId, productCode, newStock);
    }

    public List<StoreShortage> rankStoresByShortage() {

        List<StoreShortage> shortages = new ArrayList<>();

        for (Store store : stores.values()) {

            long totalShortage = 0;
            int affectedProducts = 0;

            for (String productCode : store.getStockRequirements().keySet()) {

                int shortage = store.getStockShortage(productCode);

                if (shortage > 0) {

                    totalShortage = Math.addExact(
                            totalShortage, shortage);

                    affectedProducts++;
                }
            }

            if (totalShortage > 0) {

                shortages.add(new StoreShortage(
                        store.getLocationId(),
                        totalShortage,
                        affectedProducts));
            }
        }

        return MergeSort.sort(shortages, (first, second) -> {

            int comparison = Long.compare(
                    second.totalShortage(),
                    first.totalShortage());

            if (comparison != 0) {
                return comparison;
            }

            return first.storeId().compareTo(second.storeId());
        });
    }
}
