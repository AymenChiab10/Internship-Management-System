package com.iit.internship.event;

import java.time.LocalDateTime;

public record MeetingScheduledEvent(
        Long meetingId,
        Long internshipId,
        String meetingTitle,
        LocalDateTime scheduledAt,
        String studentEmail,
        String teacherEmail
) {
}
