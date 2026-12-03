package com.example.medicine_tracker_blockchain;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
public interface OrganizationRepository extends  JpaRepository<Organization, UUID>{

}
