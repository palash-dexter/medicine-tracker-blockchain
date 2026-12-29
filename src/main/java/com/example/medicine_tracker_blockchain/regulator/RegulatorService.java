package com.example.medicine_tracker_blockchain.regulator;
import com.example.medicine_tracker_blockchain.batch.*;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class RegulatorService {
    private final BatchRepository batrepo;

    public RegulatorService(BatchRepository batrepo) {
        this.batrepo = batrepo;
    }

    @Transactional(readOnly = true)
    public List<BatchResponse> getBatches() {
        return batrepo.findAll(Sort.by(Sort.Direction.DESC, "createdAt"))
                .stream()
                .map(BatchResponse::from)
                .toList();
    }

    @Transactional
    public BatchResponse recall(UUID id, BatchController.RecallRequest req) {
        Batch b = batrepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Batch not found"));

        if (b.getStatus() == BatchStatus.RECALLED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Batch already recalled");
        }

        b.setStatus(BatchStatus.RECALLED);
        b.setRecallReason(req.reason());
        b.setRecalledAt(Instant.now());

        return BatchResponse.from(batrepo.save(b));
    }
}