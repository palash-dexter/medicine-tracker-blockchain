package com.example.medicine_tracker_blockchain.organization;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
@RequestMapping("/api/v1/organizations")
public class OrganizationController {
    private OrganizationRepository repo;
    public OrganizationController(OrganizationRepository organizationRepository) {
        this.repo = organizationRepository;
    }

    @GetMapping
    public List<Organization> list(@RequestParam(required = false) String type){
        return type == null ? repo.findAll():repo.findByType(type);
    }
}
