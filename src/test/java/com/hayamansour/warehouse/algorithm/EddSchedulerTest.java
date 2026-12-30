package com.hayamansour.warehouse.algorithm;

import com.hayamansour.warehouse.domain.WarehouseOrder;
import com.hayamansour.warehouse.domain.ScheduledOrder;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EddSchedulerTest {

    private final EddScheduler scheduler =
        new EddScheduler();

    private final List<WarehouseOrder> orders = List.of(
        new WarehouseOrder("A", 20, 90, 1),
        new WarehouseOrder("B", 10, 20, 3),
        new WarehouseOrder("C", 15, 40, 2),
        new WarehouseOrder("D", 5, 120, 1)
    );

    @Test
    void shouldScheduleByEarliestDeadline() {

        List<ScheduledOrder> result =
            scheduler.schedule(orders);

        assertEquals("B", result.get(0).order().id());
        assertEquals("C", result.get(1).order().id());
        assertEquals("A", result.get(2).order().id());
        assertEquals("D", result.get(3).order().id());
    }

    @Test
    void shouldAvoidDelaysInSampleScenario() {

        long totalTardiness = scheduler.schedule(orders)
            .stream()
            .mapToLong(ScheduledOrder::tardinessMinutes)
            .sum();

        assertEquals(0L, totalTardiness);
    }

    @Test
    void shouldImproveWeightedTardinessInSampleScenario() {

        long fifoPenalty = new FifoScheduler()
            .schedule(orders)
            .stream()
            .mapToLong(ScheduledOrder::weightedTardiness)
            .sum();

        long eddPenalty = scheduler.schedule(orders)
            .stream()
            .mapToLong(ScheduledOrder::weightedTardiness)
            .sum();

        assertEquals(40L, fifoPenalty);
        assertEquals(0L, eddPenalty);
        assertTrue(eddPenalty < fifoPenalty);
    }

    @Test
    void shouldHandleEmptyOrders() {

        assertTrue(
            scheduler.schedule(List.of()).isEmpty()
        );
    }

    @Test
    void shouldPreserveArrivalOrderForEqualDeadlines() {

        List<WarehouseOrder> sameDeadline = List.of(
            new WarehouseOrder("A", 10, 30, 1),
            new WarehouseOrder("B", 5, 30, 1)
        );

        List<ScheduledOrder> result =
            scheduler.schedule(sameDeadline);

        assertEquals("A", result.get(0).order().id());
        assertEquals("B", result.get(1).order().id());
    }
}
