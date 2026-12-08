package com.github.kaslern.medicalclinic.visit.dto;

import com.github.kaslern.medicalclinic.visit.Visit;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface VisitMapper {

    @Mapping(source = "patient.id", target = "patientId")
    VisitDto toDto(Visit visit);
    Visit toEntity(VisitCreateCommand command);
}
