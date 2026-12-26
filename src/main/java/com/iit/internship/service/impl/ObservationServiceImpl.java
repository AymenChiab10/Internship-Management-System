package com.iit.internship.service.impl;

import com.iit.internship.dto.request.ObservationRequestDto;
import com.iit.internship.dto.response.ObservationResponseDto;
import com.iit.internship.entity.Internship;
import com.iit.internship.entity.InternshipStep;
import com.iit.internship.entity.Meeting;
import com.iit.internship.entity.Observation;
import com.iit.internship.entity.Teacher;
import com.iit.internship.exception.BusinessRuleException;
import com.iit.internship.exception.ResourceNotFoundException;
import com.iit.internship.mapper.TrackingMapper;
import com.iit.internship.repository.InternshipRepository;
import com.iit.internship.repository.InternshipStepRepository;
import com.iit.internship.repository.MeetingRepository;
import com.iit.internship.repository.ObservationRepository;
import com.iit.internship.repository.TeacherRepository;
import com.iit.internship.security.CustomUserDetails;
import com.iit.internship.security.InternshipAccessGuard;
import com.iit.internship.service.ObservationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ObservationServiceImpl implements ObservationService {

    private final ObservationRepository observationRepository;
    private final InternshipRepository internshipRepository;
    private final InternshipStepRepository stepRepository;
    private final MeetingRepository meetingRepository;
    private final TeacherRepository teacherRepository;
    private final TrackingMapper trackingMapper;
    private final InternshipAccessGuard accessGuard;

    public ObservationServiceImpl(ObservationRepository observationRepository,
                                  InternshipRepository internshipRepository,
                                  InternshipStepRepository stepRepository,
                                  MeetingRepository meetingRepository,
                                  TeacherRepository teacherRepository,
                                  TrackingMapper trackingMapper,
                                  InternshipAccessGuard accessGuard) {
        this.observationRepository = observationRepository;
        this.internshipRepository = internshipRepository;
        this.stepRepository = stepRepository;
        this.meetingRepository = meetingRepository;
        this.teacherRepository = teacherRepository;
        this.trackingMapper = trackingMapper;
        this.accessGuard = accessGuard;
    }

    @Override
    public List<ObservationResponseDto> findByInternship(Long internshipId) {
        Internship internship = internshipRepository.findWithDetailsById(internshipId)
                .orElseThrow(() -> new ResourceNotFoundException("Stage", internshipId));
        accessGuard.assertCanRead(internship);
        return observationRepository.findByInternshipIdOrderByCreatedAtDesc(internshipId)
                .stream()
                .map(trackingMapper::toObservationDto)
                .toList();
    }

    @Override
    @Transactional
    public ObservationResponseDto create(Long internshipId, ObservationRequestDto dto) {
        Internship internship = internshipRepository.findWithDetailsById(internshipId)
                .orElseThrow(() -> new ResourceNotFoundException("Stage", internshipId));
        accessGuard.assertAssignedTeacher(internship);

        InternshipStep step = null;
        if (dto.stepId() != null) {
            step = stepRepository.findWithDetailsById(dto.stepId())
                    .orElseThrow(() -> new ResourceNotFoundException("Etape", dto.stepId()));
            if (!step.getInternship().getId().equals(internshipId)) {
                throw new BusinessRuleException("L'etape selectionnee n'appartient pas a ce stage.");
            }
        }

        Meeting meeting = null;
        if (dto.meetingId() != null) {
            meeting = meetingRepository.findWithDetailsById(dto.meetingId())
                    .orElseThrow(() -> new ResourceNotFoundException("Reunion", dto.meetingId()));
            if (!meeting.getInternship().getId().equals(internshipId)) {
                throw new BusinessRuleException("La reunion selectionnee n'appartient pas a ce stage.");
            }
        }

        CustomUserDetails currentUser = accessGuard.requireCurrentUser();
        Teacher teacher = teacherRepository.findByUserId(currentUser.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Profil enseignant introuvable."));

        Observation observation = new Observation();
        observation.setInternship(internship);
        observation.setAuthorTeacher(teacher);
        observation.setStep(step);
        observation.setMeeting(meeting);
        observation.setType(dto.type());
        observation.setContent(dto.content().trim());

        return trackingMapper.toObservationDto(observationRepository.save(observation));
    }

    @Override
    @Transactional
    public void delete(Long observationId) {
        Observation observation = observationRepository.findWithDetailsById(observationId)
                .orElseThrow(() -> new ResourceNotFoundException("Observation", observationId));
        Internship internship = internshipRepository.findWithDetailsById(observation.getInternship().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Stage", observation.getInternship().getId()));
        accessGuard.assertAssignedTeacher(internship);
        observationRepository.delete(observation);
    }
}

