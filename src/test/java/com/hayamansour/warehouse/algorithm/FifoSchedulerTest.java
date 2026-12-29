package com.hayamansour.warehouse.algorithm;

import com.hayamansour.warehouse.domain.WarehouseOrder;
import com.hayamansour.warehouse.domain.ScheduledOrder;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FifoSchedulerTest {

    private final FifoScheduler scheduler =
        new FifoScheduler();

    private final List<WarehouseOrder> orders = List.of(
        new WarehouseOrder("A", 20, 90, 1),
        new WarehouseOrder("B", 10, 20, 3),
        new WarehouseOrder("C", 15, 40, 2),
        new WarehouseOrder("D", 5, 120, 1)
    );

    @Test
    void shouldPreserveArrivalOrder() {

        List<ScheduledOrder> result =
            scheduler.schedule(orders);

        assertEquals("A", result.get(0).order().id());
        assertEquals("B", result.get(1).order().id());
        assertEquals("C", result.get(2).order().id());
        assertEquals("D", result.get(3).order().id());
    }

    @Test
    void shouldCalculateCompletionTime() {

        List<ScheduledOrder> result =
            scheduler.schedule(orders);

        assertEquals(20L, result.get(0).completionMinute());
        assertEquals(30L, result.get(1).completionMinute());
        assertEquals(45L, result.get(2).completionMinute());
        assertEquals(50L, result.get(3).completionMinute());
    }

    @Test
    void shouldCalculateTardiness() {

        List<ScheduledOrder> result =
            scheduler.schedule(orders);

        assertEquals(0L, result.get(0).tardinessMinutes());
        assertEquals(10L, result.get(1).tardinessMinutes());
        assertEquals(5L, result.get(2).tardinessMinutes());
        assertEquals(0L, result.get(3).tardinessMinutes());

        assertEquals(30L, result.get(1).weightedTardiness());
        assertEquals(10L, result.get(2).weightedTardiness());
    }

    @Test
    void shouldHandleEmptyOrderList() {

        List<ScheduledOrder> result =
            scheduler.schedule(List.of());

        assertTrue(result.isEmpty());
    }
}
