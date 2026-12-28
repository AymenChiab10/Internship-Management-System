package com.iit.internship.event;

public record InternshipAssignedEvent(
        Long internshipId,
        String internshipTitle,
        String studentName,
        String studentEmail,
        String teacherName,
        String teacherEmail
) {
}
