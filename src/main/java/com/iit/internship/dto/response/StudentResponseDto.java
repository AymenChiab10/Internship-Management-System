package com.iit.internship.dto.response;

public record StudentResponseDto(
        Long id,
        String studentCode,
        String firstName,
        String lastName,
        String fullName,
        String email,
        String phone,
        String program,
        String academicLevel,
        boolean enabled
) {
}

