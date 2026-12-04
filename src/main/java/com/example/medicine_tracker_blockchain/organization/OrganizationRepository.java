package com.example.medicine_tracker_blockchain.organization;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
public interface OrganizationRepository extends JpaRepository<Organization,UUID> {

    List<Organization> findByType(String type);
}
