package com.example.medicine_tracker_blockchain.config;

import com.example.medicine_tracker_blockchain.organization.Organization;
import com.example.medicine_tracker_blockchain.organization.OrganizationRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DemoDataSeeder implements CommandLineRunner {

    private final OrganizationRepository organizationRepository;

    public DemoDataSeeder(OrganizationRepository organizationRepository) {
        this.organizationRepository = organizationRepository;
    }

    @Override
    public void run(String... args) {
        if (organizationRepository.count() == 0) {
            save("ABC Pharma", "MANUFACTURER");
            save("MediDist", "DISTRIBUTOR");
            save("CityCare Pharmacy", "PHARMACY");
            save("Drug Regulatory Authority", "REGULATOR");
        }
    }

    private void save(String name, String type) {
        Organization organization = new Organization();
        organization.setName(name);
        organization.setType(type);
        organizationRepository.save(organization);
    }
}