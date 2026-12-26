package com.iit.internship.dto.response;

public record CompanyResponseDto(
        Long id,
        String name,
        String sector,
        String address,
        String city,
        String country,
        String website,
        String contactName,
        String contactEmail,
        String contactPhone
) {
}

