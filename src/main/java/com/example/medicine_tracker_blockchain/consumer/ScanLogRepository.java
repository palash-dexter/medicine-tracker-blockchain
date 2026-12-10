package com.example.medicine_tracker_blockchain.consumer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ScanLogRepository extends JpaRepository<ScanLog, UUID> {
    long countBySerialNumber(String serialNumber);
}
