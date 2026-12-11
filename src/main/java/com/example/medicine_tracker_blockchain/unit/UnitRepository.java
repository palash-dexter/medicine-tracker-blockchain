package com.example.medicine_tracker_blockchain.unit;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UnitRepository  extends JpaRepository<Unit, UUID> {
    boolean existsByBatchId(UUID batchId);
    @Modifying
    @Query(value = """
            INSERT INTO unit (id, batch_id, serial_number, status)
            SELECT
                gen_random_uuid(),                  -- Generate unique UUID
                :batchId,                            -- Associate with batch
                :prefix || '-' || lpad(g::text, 5, '0'), -- Generate serial number
                'IN_STOCK'                           -- Initial status
            FROM generate_series(1, :qty) AS g;     -- Generate requested rows
        """, nativeQuery = true)
    int generateUnits(@Param("batchId") UUID batchId,
                      @Param("prefix") String prefix,
                      @Param("qty") int qty);
    Optional<Unit> findBySerialNumber(String serialNumber);
    List<Unit> findByBatchIdOrderBySerialNumber(UUID  batchId);
}
