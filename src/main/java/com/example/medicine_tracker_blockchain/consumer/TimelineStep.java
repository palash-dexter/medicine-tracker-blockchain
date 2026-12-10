package com.example.medicine_tracker_blockchain.consumer;

import java.time.Instant;

public record TimelineStep(
        String organization,
        String action,
        Instant time

) {
}
