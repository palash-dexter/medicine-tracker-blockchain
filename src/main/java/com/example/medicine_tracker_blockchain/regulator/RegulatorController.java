package com.example.medicine_tracker_blockchain.regulator;

import com.example.medicine_tracker_blockchain.batch.BatchController;
import com.example.medicine_tracker_blockchain.batch.BatchResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/regulator/batches")
public class RegulatorController {
    private final RegulatorService service;

    public RegulatorController(RegulatorService service) {
        this.service = service;
    }

    @GetMapping
    public List<BatchResponse> getBatches() {
        return service.getBatches();
    }

    @PostMapping("/{id}/recall")
    public BatchResponse recall(@PathVariable UUID id,
                                @Valid @RequestBody BatchController.RecallRequest req) {
        return service.recall(id, req);
    }
}