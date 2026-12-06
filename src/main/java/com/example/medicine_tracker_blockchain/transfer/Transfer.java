package com.example.medicine_tracker_blockchain.transfer;

import com.example.medicine_tracker_blockchain.batch.Batch;
import com.example.medicine_tracker_blockchain.organization.Organization;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Getter
@Setter
public class Transfer {
    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne
    private Batch batch;

    @ManyToOne
    private Organization fromOrg;

    @ManyToOne
    private Organization toOrg;


    @Enumerated(EnumType.STRING)
    private TransferStatus status;

    private Instant createdAt;
    private Instant confirmedAt;



}
