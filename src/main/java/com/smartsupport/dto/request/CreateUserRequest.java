package com.smartsupport.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.smartsupport.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Internal user creation by an administrator. */
public record CreateUserRequest(
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Email @Size(max = 255) String email,
        @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
        @NotBlank @Size(min = 12, max = 255) String password,
        @NotNull Role role
) {
    @Override
    public String toString() {
        return "CreateUserRequest[role=" + role + "]";
    }
}
