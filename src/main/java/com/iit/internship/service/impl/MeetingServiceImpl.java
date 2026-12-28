package com.iit.internship.service.impl;

import com.iit.internship.dto.request.MeetingRequestDto;
import com.iit.internship.dto.response.MeetingResponseDto;
import com.iit.internship.entity.Internship;
import com.iit.internship.entity.Meeting;
import com.iit.internship.entity.Teacher;
import com.iit.internship.entity.enums.MeetingStatus;
import com.iit.internship.event.MeetingScheduledEvent;
import com.iit.internship.exception.BusinessRuleException;
import com.iit.internship.exception.ResourceNotFoundException;
import com.iit.internship.mapper.TrackingMapper;
import com.iit.internship.repository.InternshipRepository;
import com.iit.internship.repository.MeetingRepository;
import com.iit.internship.repository.TeacherRepository;
import com.iit.internship.security.CustomUserDetails;
import com.iit.internship.security.InternshipAccessGuard;
import com.iit.internship.service.MeetingService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class MeetingServiceImpl implements MeetingService {

    private final MeetingRepository meetingRepository;
    private final InternshipRepository internshipRepository;
    private final TeacherRepository teacherRepository;
    private final TrackingMapper trackingMapper;
    private final InternshipAccessGuard accessGuard;
    private final ApplicationEventPublisher eventPublisher;

    public MeetingServiceImpl(MeetingRepository meetingRepository,
                              InternshipRepository internshipRepository,
                              TeacherRepository teacherRepository,
                              TrackingMapper trackingMapper,
                              InternshipAccessGuard accessGuard,
                              ApplicationEventPublisher eventPublisher) {
        this.meetingRepository = meetingRepository;
        this.internshipRepository = internshipRepository;
        this.teacherRepository = teacherRepository;
        this.trackingMapper = trackingMapper;
        this.accessGuard = accessGuard;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public List<MeetingResponseDto> findByInternship(Long internshipId) {
        Internship internship = internshipRepository.findWithDetailsById(internshipId)
                .orElseThrow(() -> new ResourceNotFoundException("Stage", internshipId));
        accessGuard.assertCanRead(internship);
        return meetingRepository.findByInternshipIdOrderByScheduledAtDesc(internshipId)
                .stream()
                .map(trackingMapper::toMeetingDto)
                .toList();
    }

    @Override
    @Transactional
    public MeetingResponseDto create(Long internshipId, MeetingRequestDto dto) {
        Internship internship = internshipRepository.findWithDetailsById(internshipId)
                .orElseThrow(() -> new ResourceNotFoundException("Stage", internshipId));
        accessGuard.assertAssignedTeacher(internship);

        if (dto.scheduledAt().isBefore(LocalDateTime.now())) {
            throw new BusinessRuleException("La date d'une nouvelle reunion doit etre dans le futur.");
        }

        CustomUserDetails currentUser = accessGuard.requireCurrentUser();
        Teacher teacher = teacherRepository.findByUserId(currentUser.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Profil enseignant introuvable."));

        Meeting meeting = new Meeting();
        meeting.setInternship(internship);
        meeting.setTeacher(teacher);
        applyFields(meeting, dto, dto.status() != null ? dto.status() : MeetingStatus.SCHEDULED);

        meeting = meetingRepository.save(meeting);
        eventPublisher.publishEvent(new MeetingScheduledEvent(
                meeting.getId(),
                internship.getId(),
                meeting.getTitle(),
                meeting.getScheduledAt(),
                internship.getStudent().getUser().getEmail(),
                teacher.getUser().getEmail()
        ));
        return trackingMapper.toMeetingDto(meeting);
    }

    @Override
    @Transactional
    public MeetingResponseDto update(Long meetingId, MeetingRequestDto dto) {
        Meeting meeting = meetingRepository.findWithDetailsById(meetingId)
                .orElseThrow(() -> new ResourceNotFoundException("Reunion", meetingId));
        Internship internship = internshipRepository.findWithDetailsById(meeting.getInternship().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Stage", meeting.getInternship().getId()));
        accessGuard.assertAssignedTeacher(internship);

        MeetingStatus targetStatus = dto.status() != null ? dto.status() : meeting.getStatus();
        applyFields(meeting, dto, targetStatus);
        return trackingMapper.toMeetingDto(meetingRepository.save(meeting));
    }

    @Override
    @Transactional
    public void delete(Long meetingId) {
        Meeting meeting = meetingRepository.findWithDetailsById(meetingId)
                .orElseThrow(() -> new ResourceNotFoundException("Reunion", meetingId));
        Internship internship = internshipRepository.findWithDetailsById(meeting.getInternship().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Stage", meeting.getInternship().getId()));
        accessGuard.assertAssignedTeacher(internship);
        meetingRepository.delete(meeting);
    }

    private void applyFields(Meeting meeting, MeetingRequestDto dto, MeetingStatus status) {
        meeting.setTitle(dto.title().trim());
        meeting.setScheduledAt(dto.scheduledAt());
        meeting.setDurationMinutes(dto.durationMinutes());
        meeting.setMode(dto.mode());
        meeting.setLocationOrLink(trimOrNull(dto.locationOrLink()));
        meeting.setAgenda(trimOrNull(dto.agenda()));
        meeting.setSummary(trimOrNull(dto.summary()));
        meeting.setStatus(status);
    }

    private String trimOrNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}

