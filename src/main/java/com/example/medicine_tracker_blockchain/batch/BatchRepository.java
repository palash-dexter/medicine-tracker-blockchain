package com.example.medicine_tracker_blockchain.batch;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface BatchRepository  extends JpaRepository<Batch, UUID> {
    List<Batch> findByManufacturerIdOrderByCreatedAtDesc(UUID manufacturerId);
    List<Batch> findByCurrentOwnerIdOrderByCreatedAtDesc(UUID ownerId);
}
