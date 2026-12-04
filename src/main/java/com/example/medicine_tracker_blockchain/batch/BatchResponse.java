package com.example.medicine_tracker_blockchain.batch;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record BatchResponse(
        UUID id,
        String medicineName,
        String strength,
        String batchNumber,
        LocalDate manufactureDate,
        LocalDate expiryDate,
        int quantity,
        BigDecimal mrp,
        String status,
        String manufacturerName,
        String currentOwnerName
) {
    public static  BatchResponse from(Batch b) {
        return new BatchResponse(
                b.getId(), b.getMedicineName(), b.getStrength(), b.getBatchNumber(),
                b.getManufactureDate(), b.getExpiryDate(), b.getQuantity(), b.getMrp(),
                b.getStatus().name(),
                b.getManufacturer().getName(),
                b.getCurrentOwner().getName());
    }
}
