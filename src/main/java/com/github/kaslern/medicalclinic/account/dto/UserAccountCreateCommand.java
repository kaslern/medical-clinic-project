package com.github.kaslern.medicalclinic.account.dto;

import com.github.kaslern.medicalclinic.account.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;


public record UserAccountCreateCommand(
        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        String email,

        @NotBlank(message = "Password can not be empty")
        @Size(min = 6)
        String password,

        @NotNull(message = "Role is required")
        Role role) {

        @Override
        public String toString() {
                return "UserAccountCreateCommand[email=" + email
                        + ", password=***"
                        + ", role=" + role + "]";
        }
}
