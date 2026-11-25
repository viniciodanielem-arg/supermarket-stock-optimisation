package uk.ac.stmarys.cps5001.supermarket.model;

public class Supplier {

    private final String supplierId;
    private final String name;
    private final String contactEmail;

    public Supplier(String supplierId, String name, String contactEmail) {
        this.supplierId = supplierId;
        this.name = name;
        this.contactEmail = contactEmail;
    }

    public String getSupplierId() {
        return supplierId;
    }

    public String getName() {
        return name;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    @Override
    public String toString() {
        return supplierId + " - " + name;
    }
}