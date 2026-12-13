package com.github.kaslern.medicalclinic.account.dto;

import com.github.kaslern.medicalclinic.account.UserAccount;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface UserAccountMapper {
    UserAccountDto toDto(UserAccount userAccount);
    UserAccount toEntity(UserAccountCreateCommand command);
}
