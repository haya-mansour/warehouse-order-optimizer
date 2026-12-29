package com.hayamansour.warehouse.domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class WarehouseOrderTest {

    @Test
    void shouldCreateWarehouseOrder() {

        WarehouseOrder order =
            new WarehouseOrder("B", 10, 20, 3);

        assertEquals("B", order.id());
        assertEquals(10, order.processingMinutes());
        assertEquals(20, order.dueInMinutes());
        assertEquals(3, order.priorityWeight());
    }
}
