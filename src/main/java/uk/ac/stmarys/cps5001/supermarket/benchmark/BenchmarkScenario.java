package uk.ac.stmarys.cps5001.supermarket.benchmark;

import uk.ac.stmarys.cps5001.supermarket.service.*;

import java.time.LocalDateTime;

public record BenchmarkScenario(
        InventoryService inventory,
        RequestService requests,
        DemandService demand,
        AllocationService allocation,
        LocalDateTime evaluationTime) {
}
