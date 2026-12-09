package com.example.medicine_tracker_blockchain.unit;

import com.example.medicine_tracker_blockchain.batch.Batch;
import com.example.medicine_tracker_blockchain.batch.BatchStatus;
import com.example.medicine_tracker_blockchain.organization.Organization;
import com.example.medicine_tracker_blockchain.organization.OrganizationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/units")
public class DispenseController {

    private final UnitRepository unitRepo;
    private final OrganizationRepository orgRepo;

    public DispenseController(UnitRepository unitRepo, OrganizationRepository orgRepo) {
        this.unitRepo = unitRepo;
        this.orgRepo = orgRepo;
    }

    @PostMapping("/{serial}/dispense")
    @Transactional
    public Map<String, Object> dispense(@PathVariable String serial,
                                        @RequestHeader("X-Org-Id") UUID orgId) {

        Organization org = orgRepo.findById(orgId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Organization not found"));
        if (!"PHARMACY".equals(org.getType())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only pharmacies can sell packs");
        }

        Unit u = unitRepo.findBySerialNumber(serial)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Serial number not found"));
        Batch b = u.getBatch();

        if (!b.getCurrentOwner().getId().equals(orgId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This pack is not in your stock");
        }
        if (b.getStatus() == BatchStatus.RECALLED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Batch is recalled, do not sell");
        }
        if (b.getExpiryDate().isBefore(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Batch has expired");
        }
        if (u.getStatus() == UnitStatus.SOLD) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Pack already sold");
        }

        u.setStatus(UnitStatus.SOLD);
        u.setSoldAt(Instant.now());

        return Map.of(
                "serialNumber", u.getSerialNumber(),
                "medicineName", b.getMedicineName(),
                "soldBy", org.getName(),
                "soldAt", u.getSoldAt().toString());
    }
}