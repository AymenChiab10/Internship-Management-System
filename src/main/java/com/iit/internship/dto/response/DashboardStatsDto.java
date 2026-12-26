package com.iit.internship.dto.response;

import java.util.Map;

public record DashboardStatsDto(
        long totalStudents,
        long totalTeachers,
        long totalCompanies,
        long totalInternships,
        long internshipsWithoutTeacher,
        long totalMeetingsScheduled,
        long totalSteps,
        long validatedSteps,
        double stepValidationRate,
        Map<String, Long> internshipsByStatus,
        Map<String, Long> internshipsByType
) {
}

