package com.bookworm.api.dto;

public record AddressDto(
        String addressId,
        String firstName,
        String lastName,
        String addressLine1,
        String addressLine2,
        String city,
        String pin,
        String state,
        String country,
        String email,
        String phone,
        boolean isDefault
) {}
