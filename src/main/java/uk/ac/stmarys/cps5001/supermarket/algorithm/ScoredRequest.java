package uk.ac.stmarys.cps5001.supermarket.algorithm;

import uk.ac.stmarys.cps5001.supermarket.model.ReplenishmentRequest;

public record ScoredRequest(
        ReplenishmentRequest request,
        double score,
        long version) {
}