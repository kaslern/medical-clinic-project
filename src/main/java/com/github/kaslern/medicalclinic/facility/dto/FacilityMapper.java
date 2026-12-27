package com.github.kaslern.medicalclinic.facility.dto;

import com.github.kaslern.medicalclinic.facility.Facility;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface FacilityMapper {
    FacilityDto toDto(Facility facility);
    @Mapping(target = "doctors", ignore = true)
    Facility toEntity(FacilityCreateCommand command);
}
