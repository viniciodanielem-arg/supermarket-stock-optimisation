package uk.ac.stmarys.cps5001.supermarket.model;

public record StoreShortage(
        String storeId,
        long totalShortage,
        int affectedProducts) {
}
