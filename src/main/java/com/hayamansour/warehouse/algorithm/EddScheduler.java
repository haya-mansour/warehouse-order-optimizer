package com.hayamansour.warehouse.algorithm;

import com.hayamansour.warehouse.domain.WarehouseOrder;
import com.hayamansour.warehouse.domain.ScheduledOrder;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class EddScheduler {

    private final FifoScheduler timelineBuilder =
        new FifoScheduler();

    public List<ScheduledOrder> schedule(
        List<WarehouseOrder> orders
    ) {

        List<WarehouseOrder> sortedOrders =
            new ArrayList<>(orders);

        sortedOrders.sort(
            Comparator.comparingInt(
                WarehouseOrder::dueInMinutes
            )
        );

        return timelineBuilder.schedule(sortedOrders);
    }
}
