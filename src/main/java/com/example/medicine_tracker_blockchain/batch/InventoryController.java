package com.example.medicine_tracker_blockchain.batch;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/inventory")
public class InventoryController {
    private final BatchRepository batchRepository;
    public InventoryController(BatchRepository batchRepository) {
        this.batchRepository = batchRepository;
    }
    public record InventoryItem(
            UUID id,
            String medicineName,
            String strength,
            String batchNumber,
            LocalDate expiryDate,
            int quantity,
            BigDecimal mrp,
            String status,
            String manufacturerName,
            long daysToExpiry,
            boolean expired,
            boolean expiringSoon
    ) {
        public static InventoryItem from(Batch b) {
            long days = ChronoUnit.DAYS.between(LocalDate.now(), b.getExpiryDate());
            return new InventoryItem(
                    b.getId(), b.getMedicineName(), b.getStrength(), b.getBatchNumber(),
                    b.getExpiryDate(), b.getQuantity(), b.getMrp(), b.getStatus().name(),
                    b.getManufacturer().getName(),
                    days, days < 0, days >= 0 && days <= 90);
        }
    }

    @GetMapping
    public List<InventoryItem>list(@RequestHeader("X-Org-Id") UUID orgId){
        return batchRepository.findByCurrentOwnerIdOrderByCreatedAtDesc(orgId)
                .stream()
                .map(InventoryItem::from)
                .toList();
    }
}
