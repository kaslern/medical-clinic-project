package com.github.kaslern.medicalclinic.visit.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.UUID;

public record VisitTransferCommand(
        @NotNull
        UUID sourceDoctorId,

        @NotNull
        UUID targetDoctorId,

        @NotNull
        @FutureOrPresent
        LocalDate date

) {
}
