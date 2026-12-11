
package com.example.medicine_tracker_blockchain.unit;

import com.example.medicine_tracker_blockchain.batch.Batch;
import com.example.medicine_tracker_blockchain.batch.BatchRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@RestController
@RequestMapping("/api/v1/batches/{batchId}/units")
public class UnitController {

    private final UnitRepository unitRepository;
    private final BatchRepository batchRepository;

    public UnitController(UnitRepository unitRepository, BatchRepository batchRepository) {
        this.unitRepository = unitRepository;
        this.batchRepository = batchRepository;
    }
    @GetMapping
    public List<String> list(@PathVariable UUID batchId) {
        return unitRepository.findByBatchIdOrderBySerialNumber(batchId)
                .stream()
                .map(Unit::getSerialNumber)
                .toList();
    }

    // Generates individual medicine units for an existing manufacturing batch.
    @PostMapping("/generate")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public Map<String, Object> generate(
            @PathVariable UUID batchId,
            @RequestHeader("X-Org-Id") UUID orgId) {

        // Step 1: Fetch the batch using its UUID.
        // If the batch doesn't exist, return HTTP 404 (Not Found).
        Batch b = batchRepository.findById(batchId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Batch not found"));

        // Step 2: Verify that the requested organization owns this batch.
        // Prevents another organization from generating units for this batch.
        if (!b.getManufacturer().getId().equals(orgId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Org Id not match");
        }

        // Step 3: Check whether units have already been generated.
        // Prevents duplicate generation for the same batch.
        if (unitRepository.existsByBatchId(batchId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Serials already exist");
        }

        // Step 4: Generate a unique-looking serial prefix from the batch UUID.
        // Take the first 8 characters and convert them to uppercase.
        // Example: a12bc345-... becomes A12BC345.
        String prefix = b.getId().toString()
                .substring(0, 8)
                .toUpperCase();

        // Step 5: Call the PostgreSQL bulk INSERT query.
        // batchId  = identifies which batch the units belong to.
        // prefix   = used to construct each medicine unit's serial number.
        // quantity = number of medicine units to generate.
        //
        // PostgreSQL generates UUIDs, serial numbers and IN_STOCK status
        // and inserts all units in a single SQL statement.
        int count = unitRepository.generateUnits(
                batchId,
                prefix,
                b.getQuantity()
        );

        // Step 6: Return the number of successfully inserted units.
        return Map.of("generated", count);
    }
}
