package com.example.medicine_tracker_blockchain;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
@RequestMapping("/api/v1/organizations")
public class OrganizationController {
    private OrganizationRepository repo;
    public OrganizationController(OrganizationRepository organizationRepository) {
        this.repo = organizationRepository;
    }

    @PostMapping
    public  Organization create(@RequestBody Organization org){
        org.setStatus("Pending");
        return repo.save(org);
    }
    @GetMapping
    public List<Organization> list(){
        return repo.findAll();
    }


}
