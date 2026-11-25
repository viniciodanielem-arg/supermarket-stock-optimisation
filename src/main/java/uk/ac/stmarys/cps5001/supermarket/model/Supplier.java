package uk.ac.stmarys.cps5001.supermarket.model;

public class Supplier {

    private final String supplierId;
    private final String name;
    private final String contactEmail;

    public Supplier(String supplierId, String name, String contactEmail) {

        if (supplierId == null || supplierId.isBlank()) {
            throw new IllegalArgumentException(
                    "Supplier ID cannot be empty.");
        }

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Supplier name cannot be empty.");
        }

        if (contactEmail == null || contactEmail.isBlank()) {
            throw new IllegalArgumentException(
                    "Contact email cannot be empty.");
        }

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