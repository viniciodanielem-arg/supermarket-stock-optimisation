package uk.ac.stmarys.cps5001.supermarket.model;

public class Product {

    private final String productCode;
    private final String name;
    private final String category;
    private final Supplier supplier;

    public Product(String productCode, String name,
                   String category, Supplier supplier) {

        this.productCode = productCode;
        this.name = name;
        this.category = category;
        this.supplier = supplier;
    }

    public String getProductCode() {
        return productCode;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public Supplier getSupplier() {
        return supplier;
    }

    @Override
    public String toString() {
        return productCode + " - " + name + " (" + category + ")";
    }
}
