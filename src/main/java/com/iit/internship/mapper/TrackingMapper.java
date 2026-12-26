package com.iit.internship.mapper;

import com.iit.internship.dto.response.DeliverableResponseDto;
import com.iit.internship.dto.response.MeetingResponseDto;
import com.iit.internship.dto.response.ObservationResponseDto;
import com.iit.internship.dto.response.ProgressResponseDto;
import com.iit.internship.dto.response.StepResponseDto;
import com.iit.internship.entity.Deliverable;
import com.iit.internship.entity.InternshipStep;
import com.iit.internship.entity.Meeting;
import com.iit.internship.entity.Observation;
import com.iit.internship.entity.Progress;
import org.springframework.stereotype.Component;

@Component
public class TrackingMapper {

    public StepResponseDto toStepDto(InternshipStep step) {
        return new StepResponseDto(
                step.getId(),
                step.getInternship().getId(),
                step.getTitle(),
                step.getDescription(),
                step.getOrderIndex(),
                step.getDueDate(),
                step.getStatus(),
                step.getValidatedAt(),
                step.getValidatedBy() != null ? step.getValidatedBy().getId() : null,
                step.getValidatedBy() != null ? step.getValidatedBy().getFullName() : null,
                step.getValidationComment()
        );
    }

    public MeetingResponseDto toMeetingDto(Meeting meeting) {
        return new MeetingResponseDto(
                meeting.getId(),
                meeting.getInternship().getId(),
                meeting.getTeacher().getId(),
                meeting.getTeacher().getFullName(),
                meeting.getTitle(),
                meeting.getScheduledAt(),
                meeting.getDurationMinutes(),
                meeting.getMode(),
                meeting.getLocationOrLink(),
                meeting.getAgenda(),
                meeting.getSummary(),
                meeting.getStatus()
        );
    }

    public ProgressResponseDto toProgressDto(Progress progress) {
        return new ProgressResponseDto(
                progress.getId(),
                progress.getInternship().getId(),
                progress.getStep() != null ? progress.getStep().getId() : null,
                progress.getStep() != null ? progress.getStep().getTitle() : null,
                progress.getTitle(),
                progress.getDescription(),
                progress.getCompletionPercentage(),
                progress.getDeclaredAt()
        );
    }

    public DeliverableResponseDto toDeliverableDto(Deliverable deliverable) {
        return new DeliverableResponseDto(
                deliverable.getId(),
                deliverable.getInternship().getId(),
                deliverable.getStep() != null ? deliverable.getStep().getId() : null,
                deliverable.getStep() != null ? deliverable.getStep().getTitle() : null,
                deliverable.getTitle(),
                deliverable.getDescription(),
                deliverable.getType(),
                deliverable.getResourceUrl(),
                deliverable.getSubmittedAt()
        );
    }

    public ObservationResponseDto toObservationDto(Observation observation) {
        return new ObservationResponseDto(
                observation.getId(),
                observation.getInternship().getId(),
                observation.getAuthorTeacher().getId(),
                observation.getAuthorTeacher().getFullName(),
                observation.getStep() != null ? observation.getStep().getId() : null,
                observation.getStep() != null ? observation.getStep().getTitle() : null,
                observation.getMeeting() != null ? observation.getMeeting().getId() : null,
                observation.getMeeting() != null ? observation.getMeeting().getTitle() : null,
                observation.getType(),
                observation.getContent(),
                observation.getCreatedAt()
        );
    }
}

