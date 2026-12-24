package com.example.medicine_tracker_blockchain.transfer;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TransferRepository extends JpaRepository<Transfer, UUID> {
    List<Transfer> findByToOrgIdOrderByCreatedAtDesc(UUID orgId);
    List<Transfer> findByFromOrgIdOrderByCreatedAtDesc(UUID orgId);
    List<Transfer> findByBatch_IdAndStatusOrderByConfirmedAtAsc(
            UUID batchId,
            TransferStatus status
    );
    List<Transfer> findByBatch_IdOrderByCreatedAtAsc(UUID batchId);
}
