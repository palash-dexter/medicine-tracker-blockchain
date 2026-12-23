
package com.example.medicine_tracker_blockchain.transfer;

import com.example.medicine_tracker_blockchain.batch.Batch;
import com.example.medicine_tracker_blockchain.batch.BatchRepository;
import com.example.medicine_tracker_blockchain.organization.Organization;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/batches")
public class TrailController {

    private final BatchRepository batchRepository;

    public TrailController(BatchRepository batchRepository, TransferRepository transferRepository) {
        this.batchRepository = batchRepository;
        this.transferRepository = transferRepository;
    }

    private final TransferRepository transferRepository;

    @GetMapping("/{id}/trail")
    @Transactional(readOnly = true)
    public List<TrailEntry> getBatchTrail(@PathVariable UUID id) {

        // 1. Find batch
        Batch batch = batchRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Batch not found"
                ));

        List<TrailEntry> trail = new ArrayList<>();

        // 2. Batch creation event
        trail.add(new TrailEntry(
                batch.getManufacturer().getName(),
                "Created batch",
                batch.getCreatedAt()
        ));

        // 3. Find all transfers, oldest first
        List<Transfer> transfers =
                transferRepository.findByBatch_IdOrderByCreatedAtAsc(id);

        // 4. Add transfer events
        for (Transfer transfer : transfers) {

            Organization from = transfer.getFromOrg();
            Organization to = transfer.getToOrg();

            trail.add(new TrailEntry(
                    from.getName(),
                    "Transfer " + transfer.getStatus() + " to " + to.getName(),
                    transfer.getCreatedAt()
            ));

            // 5. Add confirmation event if confirmed
            if (transfer.getConfirmedAt() != null) {
                trail.add(new TrailEntry(
                        to.getName(),
                        "Received",
                        transfer.getConfirmedAt()
                ));
            }
        }

        return trail;
    }

    // Response DTO
    public record TrailEntry(
            String organization,
            String action,
            Instant at
    ) {}
}
