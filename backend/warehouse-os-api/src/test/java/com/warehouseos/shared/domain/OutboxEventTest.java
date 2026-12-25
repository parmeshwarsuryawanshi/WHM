package com.warehouseos.shared.domain;

import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OutboxEventTest {

    @Test
    void retriesAndTransitionsToDeadLetterAfterMaxAttempts() {
        OutboxEvent ev = new OutboxEvent(
                UUID.randomUUID(), UUID.randomUUID(), "inventory.movement.posted",
                "INVENTORY", UUID.randomUUID(), "{}", "corr-obx");

        assertEquals(OutboxEvent.Status.PENDING, ev.getStatus());
        ev.recordFailure(3, Instant.now().plusSeconds(5));
        ev.recordFailure(3, Instant.now().plusSeconds(15));
        assertEquals(OutboxEvent.Status.PENDING, ev.getStatus());
        ev.recordFailure(3, Instant.now().plusSeconds(45));
        assertEquals(OutboxEvent.Status.DEAD_LETTER, ev.getStatus());
        assertEquals(3, ev.getAttempts());
    }
}
