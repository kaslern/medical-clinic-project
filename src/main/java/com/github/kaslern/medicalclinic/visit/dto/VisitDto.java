package com.github.kaslern.medicalclinic.visit.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record VisitDto(Long id, LocalDateTime startTime, LocalDateTime endTime, UUID patientId, UUID doctorId) {
}
