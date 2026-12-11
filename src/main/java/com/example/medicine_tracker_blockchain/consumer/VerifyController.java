package com.example.medicine_tracker_blockchain.consumer;
import com.example.medicine_tracker_blockchain.batch.Batch;
import com.example.medicine_tracker_blockchain.batch.BatchStatus;
import com.example.medicine_tracker_blockchain.transfer.Transfer;
import com.example.medicine_tracker_blockchain.transfer.TransferRepository;
import com.example.medicine_tracker_blockchain.transfer.TransferStatus;
import com.example.medicine_tracker_blockchain.unit.Unit;
import com.example.medicine_tracker_blockchain.unit.UnitRepository;
import com.example.medicine_tracker_blockchain.unit.UnitStatus;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/v1/public/verify")
public class VerifyController {

    // a pack scanned more than this many times before is flagged SUSPICIOUS
    private static final long ALLOWED_PREVIOUS_SCANS = 0;

    private final UnitRepository unitRepo;
    private final ScanLogRepository scanRepo;
    private final TransferRepository transferRepo;

    public VerifyController(UnitRepository unitRepo, ScanLogRepository scanRepo,
                            TransferRepository transferRepo) {
        this.unitRepo = unitRepo;
        this.scanRepo = scanRepo;
        this.transferRepo = transferRepo;
    }

    @GetMapping("/{serial}")
    @Transactional
    public VerifyResponse verify(@PathVariable String serial,
                                 @RequestParam(required = false) BigDecimal pricePaid,
                                 HttpServletRequest request) {

        String ip = request.getRemoteAddr();
        long previousScans = scanRepo.countBySerialNumber(serial);

        Unit unit = unitRepo.findBySerialNumber(serial).orElse(null);

        if (unit == null) {
            saveScan(serial, "NOT_FOUND", ip);
            return new VerifyResponse("NOT_FOUND",
                    "We could not find this medicine. It may be fake.",
                    null, null, null, null, null, null, null, null,
                    previousScans + 1, List.of());
        }

        Batch b = unit.getBatch();

        String result;
        String message;
        if (b.getStatus() == BatchStatus.RECALLED) {
            result = "RECALLED";
            message = "This batch has been recalled. Do not use it.";
        } else if (b.getExpiryDate().isBefore(LocalDate.now())) {
            result = "EXPIRED";
            message = "This medicine has expired. Do not use it.";
        } else if (previousScans > ALLOWED_PREVIOUS_SCANS) {
            result = "SUSPICIOUS";
            message = "Warning: this pack was scanned before. It may be fake or copied.";
        } else {
            result = "GENUINE";
            message = "This medicine is genuine.";
        }

        saveScan(serial, result, ip);

        String priceStatus = null;
        if (pricePaid != null) {
            priceStatus = pricePaid.compareTo(b.getMrp()) > 0 ? "OVERCHARGED" : "OK";
        }

        List<TimelineStep> trail = new ArrayList<>();
        trail.add(new TimelineStep(b.getManufacturer().getName(), "Created batch", b.getCreatedAt()));
        for (Transfer t : transferRepo.findByBatch_IdAndStatusOrderByConfirmedAtAsc(
                b.getId(), TransferStatus.CONFIRMED)) {
            trail.add(new TimelineStep(t.getToOrg().getName(), "Received", t.getConfirmedAt()));
        }
        boolean sold = unit.getStatus() == UnitStatus.SOLD;
        if (sold) {
            trail.add(new TimelineStep(b.getCurrentOwner().getName(), "Sold to a customer", unit.getSoldAt()));
        }

        return new VerifyResponse(result, message,
                b.getMedicineName(), b.getStrength(),
                b.getManufacturer().getName(), b.getBatchNumber(),
                b.getExpiryDate(), b.getMrp(), priceStatus,
                sold, previousScans + 1, trail);
    }

    private void saveScan(String serial, String result, String ip) {
        ScanLog log = new ScanLog();
        log.setSerialNumber(serial);
        log.setResult(VerifyResult.GENUINE);
        log.setIpAddress(ip);
        log.setScannedAt(Instant.now());
        scanRepo.save(log);
    }
}