package com.transaction.processing.common.util;

import java.time.Clock;
import java.time.Instant;

import org.springframework.stereotype.Component;

@Component
public class ClockProvider {

    private final Clock clock;

    public ClockProvider(Clock clock) {
        this.clock = clock;
    }

    public Instant now() {
        return Instant.now(clock);
    }
}
