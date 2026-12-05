package com.example.medicine_tracker_blockchain.batch;
import com.example.medicine_tracker_blockchain.organization.Organization;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Getter @Setter
public class Batch {
    @Id
    @GeneratedValue
    private UUID id;
    private String medicineName;
    private String strength;
    private String batchNumber;
    private LocalDate manufactureDate;
    private LocalDate expiryDate;
    private int  quantity;
    private BigDecimal mrp;

    @ManyToOne
    private Organization manufacturer;

    @ManyToOne
    private Organization currentOwner;

    @Enumerated(EnumType.STRING)
    private BatchStatus status;

    private Instant createdAt;
    private String recallReason;
    private Instant recalledAt;
}
