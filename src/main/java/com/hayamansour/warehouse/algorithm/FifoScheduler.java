package com.hayamansour.warehouse.algorithm;

import com.hayamansour.warehouse.domain.WarehouseOrder;
import com.hayamansour.warehouse.domain.ScheduledOrder;

import java.util.ArrayList;
import java.util.List;

public class FifoScheduler {

    public List<ScheduledOrder> schedule(
        List<WarehouseOrder> orders
    ) {

        List<ScheduledOrder> result = new ArrayList<>();

        long currentTime = 0;

        for (WarehouseOrder order : orders) {

            long startTime = currentTime;

            long completionTime =
                startTime + order.processingMinutes();

            result.add(
                new ScheduledOrder(
                    order,
                    startTime,
                    completionTime
                )
            );

            currentTime = completionTime;
        }

        return List.copyOf(result);
    }
}
