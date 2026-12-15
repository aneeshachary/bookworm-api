package com.bookworm.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record AddressRequest(
        @NotBlank String firstName,
        @NotBlank String lastName,
        @NotBlank String addressLine1,
        String addressLine2,
        @NotBlank String city,
        @NotBlank @Pattern(regexp = "^\\d{6}$") String pin,
        @NotBlank String state,
        @NotBlank String country,
        @Email String email,
        @NotBlank String phone
) {}
