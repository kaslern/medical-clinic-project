package com.github.kaslern.medicalclinic.visit.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record VisitBookCommand(
        @NotNull(message = "Patient id is required")
        UUID patientId
) {
}
