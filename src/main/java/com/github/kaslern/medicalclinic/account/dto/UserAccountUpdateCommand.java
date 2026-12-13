package com.github.kaslern.medicalclinic.account.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record UserAccountUpdateCommand(
        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        String email
) {
}
