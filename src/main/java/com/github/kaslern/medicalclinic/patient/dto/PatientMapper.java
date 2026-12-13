package com.github.kaslern.medicalclinic.patient.dto;

import com.github.kaslern.medicalclinic.account.UserAccount;
import com.github.kaslern.medicalclinic.patient.Patient;
import org.mapstruct.Mapper;

import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface PatientMapper {
    @Mapping(source = "userAccount.email", target = "email")
    PatientDto toDto(Patient patient);
    Patient toEntity(PatientCreateCommand command, UserAccount userAccount);

    @Mapping(target = "idCardNo", ignore = true)
    void update(PatientUpdateCommand command, @MappingTarget Patient patient);
}

