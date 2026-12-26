package com.iit.internship.dto.response;

import com.iit.internship.entity.enums.InternshipStatus;
import com.iit.internship.entity.enums.InternshipType;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record InternshipDetailDto(
        Long id,
        String title,
        String description,
        String academicYear,
        InternshipType internshipType,
        LocalDate startDate,
        LocalDate endDate,
        InternshipStatus status,
        String companySupervisorName,
        String companySupervisorEmail,
        Long studentId,
        String studentCode,
        String studentFullName,
        String studentEmail,
        String studentProgram,
        Long teacherId,
        String teacherFullName,
        String teacherEmail,
        Long companyId,
        String companyName,
        String companyCity,
        String companySector,
        int totalSteps,
        int validatedSteps,
        int latestProgressPercentage,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}

