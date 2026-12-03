package com.example.medicine_tracker_blockchain.DTO;
import jakarta.validation.constraints.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterOrganizationRequest() {
    @NotBlank String orgName,
    @NotBlank String orgType,          // MANUFACTURER, DISTRIBUTOR, PHARMACY
    @NotBlank @Email String email,
    @NotBlank @Size(min = 8) String password;

}
