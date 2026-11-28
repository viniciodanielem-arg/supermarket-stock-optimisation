package uk.ac.stmarys.cps5001.supermarket.model;

public record DemandStatistics(
        long totalDemand,
        double averageDemand,
        long minimumDemand,
        long maximumDemand,
        int observationCount) {
}