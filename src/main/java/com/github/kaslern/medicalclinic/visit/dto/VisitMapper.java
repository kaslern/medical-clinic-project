package com.github.kaslern.medicalclinic.visit.dto;

import com.github.kaslern.medicalclinic.doctor.Doctor;
import com.github.kaslern.medicalclinic.visit.Visit;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface VisitMapper {

    @Mapping(source = "patient.id", target = "patientId")
    @Mapping(source = "doctor.id", target = "doctorId")
    VisitDto toDto(Visit visit);

    @Mapping(source = "doctor", target = "doctor")
    Visit toEntity(VisitCreateCommand command, Doctor doctor);
}
