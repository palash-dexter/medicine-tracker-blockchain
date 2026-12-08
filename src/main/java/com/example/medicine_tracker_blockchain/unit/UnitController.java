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

    @PostMapping("/generate")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public Map<String, Object> generate (@PathVariable UUID batchId, @RequestHeader("X-Org-Id") UUID orgId) {
        Batch b = batchRepository.findById(batchId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Batch not found"));

        if(!b.getManufacturer().getId().equals(orgId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Org Id not match");
        }
        if(unitRepository.existsByBatchId(batchId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Serials already exist");
        }

//        String prefix = b.getId().toString().substring(0, 8).toUpperCase();
//        List<Unit> units = new ArrayList<>();
//        for (int i = 1; i < b.getQuantity(); i++) {
//            Unit unit = new Unit();
//            unit.setSerialNumber(String.format("%s-%05d", prefix, i));
//            unit.setBatch(b);
//            unit.setStatus(UnitStatus.IN_STOCK);
//            units.add(unit);
//        }
//        unitRepository.saveAll(units);
//        return Map.of("generated", units.size());
        String prefix = b.getId().toString().substring(0, 8).toUpperCase();
        int count = unitRepository.generateUnits(batchId, prefix, b.getQuantity());
        return Map.of("generated", count);
    }
}
