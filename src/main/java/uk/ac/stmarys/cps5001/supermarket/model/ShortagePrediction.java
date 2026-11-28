package uk.ac.stmarys.cps5001.supermarket.model;

public record ShortagePrediction(
        String storeId,
        String productCode,
        int currentStock,
        double forecastDailyDemand,
        double predictedDemand,
        double predictedShortage,
        double daysOfStockRemaining) {
}
