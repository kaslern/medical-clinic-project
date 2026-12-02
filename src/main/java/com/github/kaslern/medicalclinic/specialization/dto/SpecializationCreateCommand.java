package com.github.kaslern.medicalclinic.specialization.dto;

import jakarta.validation.constraints.NotBlank;

public record SpecializationCreateCommand(
        @NotBlank(message = "Specialization name is required")
        String name) {
}
