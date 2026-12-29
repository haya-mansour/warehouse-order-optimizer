package com.hayamansour.warehouse.domain;

public record ScheduledOrder(
    WarehouseOrder order,
    long startMinute,
    long completionMinute
) {

    public long tardinessMinutes() {
        return Math.max(
            0L,
            completionMinute - order.dueInMinutes()
        );
    }

    public long weightedTardiness() {
        return tardinessMinutes() * order.priorityWeight();
    }
}
