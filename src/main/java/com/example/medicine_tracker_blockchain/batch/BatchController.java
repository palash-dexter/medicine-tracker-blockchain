package com.example.medicine_tracker_blockchain.batch;
import com.example.medicine_tracker_blockchain.organization.Organization;
import com.example.medicine_tracker_blockchain.organization.OrganizationRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/batches")
public class BatchController {
    private final BatchRepository batchRepo;
    private final OrganizationRepository orgRepo;

    public BatchController(OrganizationRepository orgRepo, BatchRepository batchRepo) {
        this.orgRepo = orgRepo;
        this.batchRepo = batchRepo;
    }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BatchResponse create(@RequestHeader("X-Org-Id") UUID orgId,
                                @Valid @RequestBody CreateBatchRequest req){
        Organization org = orgRepo.findById(orgId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Organization not found"));
        if(!"MANUFACTURER".equals(org.getType())){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only MANUFACTURER can create batch");
        }
        if(!req.expiryDate().isAfter(req.manufactureDate())){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Date of expiration is not valid");
        }

        Batch b = new Batch();
        b.setMedicineName(req.medicineName());
        b.setStrength(req.strength());
        b.setBatchNumber(req.batchNumber());
        b.setManufactureDate(req.manufactureDate());
        b.setExpiryDate(req.expiryDate());
        b.setQuantity(req.quantity());
        b.setMrp(req.mrp());
        b.setManufacturer(org);
        b.setCurrentOwner(org);
        b.setStatus(BatchStatus.CREATED);
        b.setCreatedAt(Instant.now());

        return BatchResponse.from(batchRepo.save(b));
    }
    @GetMapping
    public List<BatchResponse> getBatches(@RequestHeader("X-Org-Id") UUID orgId) {
        Organization org = orgRepo.findById(orgId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Organization not found"));
        if(!"MANUFACTURER".equals(org.getType())){
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only MANUFACTURER can view manufacturer batches"
            );
        }
        return batchRepo.findByManufacturerIdOrderByCreatedAtDesc(orgId)
                .stream()
                .map(BatchResponse::from)
                .toList();
    }
    @GetMapping("/{id}")
    public BatchResponse get(@PathVariable UUID id){
        Batch b = batchRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Batch not found"));
        return BatchResponse.from(b);
    }

    public record RecallRequest (@NotBlank String reason){}
    @PostMapping("/{id}/recall")
    public BatchResponse recall(@PathVariable UUID id, @RequestHeader("X-Org-Id") UUID orgId, @Valid @RequestBody RecallRequest req){
        Batch b = batchRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Batch not found"));
        Organization org = orgRepo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Organization not found"));

        boolean isBatchManufacture = b.getManufacturer().getId().equals(orgId);

        boolean isRegulator = "REGULATOR".equals(org.getType());
        if(!isBatchManufacture && !isRegulator){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only MANUFACTURER and REGULATOR can create batch");
        }
        if(b.getStatus() ==  BatchStatus.RECALLED){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Batch already recalled");
        }
        b.setStatus(BatchStatus.RECALLED);
        b.setRecallReason(req.reason());
        b.setRecalledAt(Instant.now());

        return  BatchResponse.from(batchRepo.save(b));
    }
}
