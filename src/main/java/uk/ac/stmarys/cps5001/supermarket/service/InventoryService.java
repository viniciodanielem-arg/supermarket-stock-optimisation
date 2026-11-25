
package uk.ac.stmarys.cps5001.supermarket.service;

import uk.ac.stmarys.cps5001.supermarket.model.*;

import java.util.*;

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
        return stores.putIfAbsent(
                store.getLocationId(), store) == null;
    }

    public Store findStore(String storeId) {
        return stores.get(storeId);
    }

    public Collection<Store> getStores() {
        return Collections.unmodifiableCollection(stores.values());
    }

    // Distribution centre management

    public boolean addDistributionCentre(DistributionCentre centre) {
        return distributionCentres.putIfAbsent(
                centre.getLocationId(), centre) == null;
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
}

