package uk.ac.stmarys.cps5001.supermarket.algorithm;

import uk.ac.stmarys.cps5001.supermarket.model.ReplenishmentRequest;

public class RequestRanking {

    public static int compareFCFS(
            ReplenishmentRequest first,
            ReplenishmentRequest second) {

        int timeComparison = first.getRequestTime()
                .compareTo(second.getRequestTime());

        if (timeComparison != 0) {
            return timeComparison;
        }

        return first.getRequestId()
                .compareTo(second.getRequestId());
    }

    public static int compareStaticPriority(
            ReplenishmentRequest first,
            ReplenishmentRequest second) {

        int priorityComparison = Integer.compare(
                second.getPriority().getWeight(),
                first.getPriority().getWeight());

        if (priorityComparison != 0) {
            return priorityComparison;
        }

        int deadlineComparison = first.getDeadline()
                .compareTo(second.getDeadline());

        if (deadlineComparison != 0) {
            return deadlineComparison;
        }

        return compareFCFS(first, second);
    }
}