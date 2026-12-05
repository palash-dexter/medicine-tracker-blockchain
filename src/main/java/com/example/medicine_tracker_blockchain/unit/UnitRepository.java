package com.example.medicine_tracker_blockchain.unit;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface UnitRepository  extends JpaRepository<Unit, UUID> {
    boolean existsByBatchId(UUID batchId);
    List<Unit> findByBatchIdOrderBySerialNumber(UUID batchId);
}
