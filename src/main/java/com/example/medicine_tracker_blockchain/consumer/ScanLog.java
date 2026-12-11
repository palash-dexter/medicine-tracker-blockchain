package com.example.medicine_tracker_blockchain.consumer;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.security.Timestamp;
import java.time.Instant;
import java.util.UUID;

@Entity
@Getter
@Setter
public class ScanLog {
    @Id
    @GeneratedValue
    private UUID id;
    private String serialNumber;
    private Instant scannedAt;
    @Enumerated(EnumType.STRING)
    private VerifyResult result;
    private String ipAddress;

}
