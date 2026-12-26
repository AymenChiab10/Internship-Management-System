package com.iit.internship.dto.response;

import com.iit.internship.entity.enums.StepStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record StepResponseDto(
        Long id,
        Long internshipId,
        String title,
        String description,
        Integer orderIndex,
        LocalDate dueDate,
        StepStatus status,
        LocalDateTime validatedAt,
        Long validatedByTeacherId,
        String validatedByTeacherName,
        String validationComment
) {
}

