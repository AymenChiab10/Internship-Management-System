package com.iit.internship.dto.response;

import com.iit.internship.entity.enums.ObservationType;

import java.time.LocalDateTime;

public record ObservationResponseDto(
        Long id,
        Long internshipId,
        Long authorTeacherId,
        String authorTeacherName,
        Long stepId,
        String stepTitle,
        Long meetingId,
        String meetingTitle,
        ObservationType type,
        String content,
        LocalDateTime createdAt
) {
}

