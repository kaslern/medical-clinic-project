package com.github.kaslern.medicalclinic.specialization.dto;

import com.github.kaslern.medicalclinic.specialization.Specialization;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface SpecializationMapper {
    SpecializationDto toDto(Specialization specialization);
    @Mapping(target = "doctors", ignore = true)
    Specialization toEntity(SpecializationCreateCommand command);
}
