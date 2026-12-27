package com.github.kaslern.medicalclinic.doctor.dto;

import com.github.kaslern.medicalclinic.account.UserAccount;
import com.github.kaslern.medicalclinic.doctor.Doctor;
import com.github.kaslern.medicalclinic.facility.dto.FacilityMapper;
import com.github.kaslern.medicalclinic.specialization.dto.SpecializationMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR,
        uses = {SpecializationMapper.class, FacilityMapper.class}
)
public interface DoctorMapper {
    @Mapping(source = "userAccount.email", target = "email")
    DoctorDto toDto(Doctor doctor);
    @Mapping(target = "specializations", ignore = true)
    @Mapping(target = "facilities", ignore = true)
    Doctor toEntity(DoctorCreateCommand command, UserAccount userAccount);
}
