package com.example.medicine_tracker_blockchain.consumer;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record VerifyResponse(
        String result,
        String message,
        String medicineName,
        String strength,
        String manufacture,
        String batchNumber,
        LocalDate expiryDate,
        BigDecimal mrp,
        String priceStatus,
        Boolean sold,
        Long scanCount,
       List<TimelineStep> trail

) {
}
