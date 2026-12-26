package com.iit.internship.dto.response;

public record TeacherResponseDto(
        Long id,
        String teacherCode,
        String firstName,
        String lastName,
        String fullName,
        String email,
        String phone,
        String department,
        String specialty,
        boolean enabled
) {
}

