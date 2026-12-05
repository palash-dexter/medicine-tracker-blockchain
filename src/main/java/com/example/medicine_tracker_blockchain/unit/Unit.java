package com.example.medicine_tracker_blockchain.unit;

import com.example.medicine_tracker_blockchain.batch.Batch;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Getter
@Setter

public class Unit {
    @Id
    @GeneratedValue
    private UUID id;
    private String serialNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    private Batch batch;

    @Enumerated(EnumType.STRING)
    private UnitStatus status;

    private Instant soldAt;
}
