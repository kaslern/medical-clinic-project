package com.github.kaslern.medicalclinic.facility.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record FacilityCreateCommand(
        @NotBlank
        String name,
        @NotBlank
        String city,
        @NotBlank
        String street,
        @NotBlank
        String buildingNumber,
        @NotBlank
        @Pattern(
                regexp = "[0-9]{2}-[0-9]{3}",
                message = "Zip code must be in XX-XXX format"
        )
        String zipCode
) {
}
