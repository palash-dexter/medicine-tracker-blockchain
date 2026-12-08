package com.example.medicine_tracker_blockchain.transfer;

import com.example.medicine_tracker_blockchain.batch.Batch;
import com.example.medicine_tracker_blockchain.batch.BatchRepository;
import com.example.medicine_tracker_blockchain.batch.BatchStatus;
import com.example.medicine_tracker_blockchain.organization.Organization;
import com.example.medicine_tracker_blockchain.organization.OrganizationRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/transfers")
public class TransferController {

    private final TransferRepository transferRepo;
    private final BatchRepository batchRepo;
    private final OrganizationRepository orgRepo;

    public TransferController(TransferRepository transferRepo, BatchRepository batchRepo,
                              OrganizationRepository orgRepo) {
        this.transferRepo = transferRepo;
        this.batchRepo = batchRepo;
        this.orgRepo = orgRepo;
    }

    public record CreateRequest(@NotNull UUID batchId, @NotNull UUID toOrgId) {}

    public record Response(UUID id, UUID batchId, String medicineName,
                           String fromOrg, String toOrg, String status, Instant createdAt) {
        public static Response from(Transfer t) {
            return new Response(t.getId(), t.getBatch().getId(), t.getBatch().getMedicineName(),
                    t.getFromOrg().getName(), t.getToOrg().getName(),
                    t.getStatus().name(), t.getCreatedAt());
        }
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public Response create(@RequestHeader("X-Org-Id") UUID fromOrgId,
                           @Valid @RequestBody CreateRequest req) {

        Organization from = orgRepo.findById(fromOrgId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Sender not found"));
        Organization to = orgRepo.findById(req.toOrgId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Receiver not found"));
        Batch b = batchRepo.findById(req.batchId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Batch not found"));

        if (!b.getCurrentOwner().getId().equals(fromOrgId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not own this batch");
        }
        if (b.getStatus() == BatchStatus.RECALLED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Batch is recalled");
        }
        if (b.getStatus() == BatchStatus.IN_TRANSIT) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Batch is already in transit");
        }

        String allowedReceiver = switch (from.getType()) {
            case "MANUFACTURER" -> "DISTRIBUTOR";
            case "DISTRIBUTOR" -> "PHARMACY";
            default -> null;
        };
        if (allowedReceiver == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Your organization type cannot send batches");
        }
        if (!allowedReceiver.equals(to.getType())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "A " + from.getType() + " can only send to a " + allowedReceiver);
        }

        Transfer t = new Transfer();
        t.setBatch(b);
        t.setFromOrg(from);
        t.setToOrg(to);
        t.setStatus(TransferStatus.PENDING);
        t.setCreatedAt(Instant.now());

        b.setStatus(BatchStatus.IN_TRANSIT);

        return Response.from(transferRepo.save(t));
    }

    @PostMapping("/{id}/confirm")
    @Transactional
    public Response confirm(@PathVariable UUID id, @RequestHeader("X-Org-Id") UUID orgId) {
        Transfer t = loadPendingFor(id, orgId);
        Batch b = t.getBatch();

        if (b.getStatus() == BatchStatus.RECALLED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Batch is recalled");
        }

        t.setStatus(TransferStatus.CONFIRMED);
        t.setConfirmedAt(Instant.now());
        b.setCurrentOwner(t.getToOrg());
        b.setStatus(BatchStatus.RECEIVED);

        return Response.from(transferRepo.save(t));
    }

    @PostMapping("/{id}/reject")
    @Transactional
    public Response reject(@PathVariable UUID id, @RequestHeader("X-Org-Id") UUID orgId) {
        Transfer t = loadPendingFor(id, orgId);
        Batch b = t.getBatch();

        t.setStatus(TransferStatus.REJECTED);

        if (b.getStatus() != BatchStatus.RECALLED) {
            boolean stillAtManufacturer =
                    b.getCurrentOwner().getId().equals(b.getManufacturer().getId());
            b.setStatus(stillAtManufacturer ? BatchStatus.CREATED : BatchStatus.RECEIVED);
        }

        return Response.from(transferRepo.save(t));
    }

    private Transfer loadPendingFor(UUID id, UUID orgId) {
        Transfer t = transferRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transfer not found"));
        if (!t.getToOrg().getId().equals(orgId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Only the receiving organization can do this");
        }
        if (t.getStatus() != TransferStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Transfer already processed");
        }
        return t;
        }
    @GetMapping
    public List<Response> list(@RequestHeader("X-Org-Id") UUID orgId,
                               @RequestParam(defaultValue = "incoming") String direction,
                               @RequestParam(required = false) TransferStatus status) {

        List<Transfer> transfers;
        if ("incoming".equals(direction)) {
            transfers = transferRepo.findByToOrgIdOrderByCreatedAtDesc(orgId);
        } else if ("outgoing".equals(direction)) {
            transfers = transferRepo.findByFromOrgIdOrderByCreatedAtDesc(orgId);
        } else {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "direction must be incoming or outgoing");
        }

        return transfers.stream()
                .filter(t -> status == null || t.getStatus() == status)
                .map(Response::from)
                .toList();
    }
    }