package com.github.kaslern.medicalclinic.account.dto;

import com.github.kaslern.medicalclinic.account.Role;

import java.util.UUID;

public record UserAccountDto(UUID id, String email, Role role) {
}
