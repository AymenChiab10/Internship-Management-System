package com.iit.internship.dto.response;

import java.time.LocalDateTime;

public record ProgressResponseDto(
        Long id,
        Long internshipId,
        Long stepId,
        String stepTitle,
        String title,
        String description,
        Integer completionPercentage,
        LocalDateTime declaredAt
) {
}

