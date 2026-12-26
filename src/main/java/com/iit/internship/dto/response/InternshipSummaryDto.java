package com.iit.internship.dto.response;

import com.iit.internship.entity.enums.InternshipStatus;
import com.iit.internship.entity.enums.InternshipType;

import java.time.LocalDate;

public record InternshipSummaryDto(
        Long id,
        String title,
        String academicYear,
        InternshipType internshipType,
        LocalDate startDate,
        LocalDate endDate,
        InternshipStatus status,
        Long studentId,
        String studentFullName,
        String studentCode,
        Long teacherId,
        String teacherFullName,
        Long companyId,
        String companyName
) {
}

