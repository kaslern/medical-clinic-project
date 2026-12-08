package com.github.kaslern.medicalclinic.visit.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record VisitCreateCommand(

        @NotNull
        LocalDateTime startTime,

        @NotNull
        LocalDateTime endTime
) {
}
