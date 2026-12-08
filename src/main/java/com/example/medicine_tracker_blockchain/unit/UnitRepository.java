package com.example.medicine_tracker_blockchain.unit;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface UnitRepository  extends JpaRepository<Unit, UUID> {
    boolean existsByBatchId(UUID batchId);
    @Modifying
    @Query(value = """
    INSERT INTO unit (id, batch_id, serial_number, status)
    SELECT gen_random_uuid(), :batchId,
           :prefix || '-' || lpad(g::text, 5, '0'),
           'IN_STOCK'
    FROM generate_series(1, :qty) AS g
    """, nativeQuery = true)
    int generateUnits(@Param("batchId") UUID batchId,
                      @Param("prefix") String prefix,
                      @Param("qty") int qty);
}
