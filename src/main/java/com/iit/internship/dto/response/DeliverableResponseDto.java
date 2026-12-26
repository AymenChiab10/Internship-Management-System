package com.iit.internship.dto.response;

import com.iit.internship.entity.enums.DeliverableType;

import java.time.LocalDateTime;

public record DeliverableResponseDto(
        Long id,
        Long internshipId,
        Long stepId,
        String stepTitle,
        String title,
        String description,
        DeliverableType type,
        String resourceUrl,
        LocalDateTime submittedAt
) {
}

