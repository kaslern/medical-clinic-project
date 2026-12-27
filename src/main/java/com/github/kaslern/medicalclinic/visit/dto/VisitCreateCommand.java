package com.github.kaslern.medicalclinic.visit.dto;

import com.github.kaslern.medicalclinic.doctor.Doctor;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.UUID;

public record VisitCreateCommand(

        @NotNull
        LocalDateTime startTime,

        @NotNull
        LocalDateTime endTime,

        @NotNull
        UUID doctorId
) {
}
