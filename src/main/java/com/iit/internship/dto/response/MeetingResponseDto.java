package com.iit.internship.dto.response;

import com.iit.internship.entity.enums.MeetingMode;
import com.iit.internship.entity.enums.MeetingStatus;

import java.time.LocalDateTime;

public record MeetingResponseDto(
        Long id,
        Long internshipId,
        Long teacherId,
        String teacherFullName,
        String title,
        LocalDateTime scheduledAt,
        Integer durationMinutes,
        MeetingMode mode,
        String locationOrLink,
        String agenda,
        String summary,
        MeetingStatus status
) {
}

