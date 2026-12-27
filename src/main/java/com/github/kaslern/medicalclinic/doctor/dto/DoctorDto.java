package com.github.kaslern.medicalclinic.doctor.dto;

import com.github.kaslern.medicalclinic.facility.dto.FacilityDto;
import com.github.kaslern.medicalclinic.specialization.dto.SpecializationDto;

import java.util.Set;
import java.util.UUID;

public record DoctorDto(UUID id, String email, String firstName, String lastName,  Set<SpecializationDto> specializations,
                        Set<FacilityDto> facilities) {
}
