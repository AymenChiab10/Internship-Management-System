package com.iit.internship.service.impl;

import com.iit.internship.dto.request.StepCreateRequestDto;
import com.iit.internship.dto.request.StepValidationRequestDto;
import com.iit.internship.dto.response.StepResponseDto;
import com.iit.internship.entity.Internship;
import com.iit.internship.entity.InternshipStep;
import com.iit.internship.entity.Teacher;
import com.iit.internship.entity.enums.StepStatus;
import com.iit.internship.exception.BusinessRuleException;
import com.iit.internship.exception.ConflictException;
import com.iit.internship.exception.ResourceNotFoundException;
import com.iit.internship.mapper.TrackingMapper;
import com.iit.internship.repository.InternshipRepository;
import com.iit.internship.repository.InternshipStepRepository;
import com.iit.internship.repository.TeacherRepository;
import com.iit.internship.security.CustomUserDetails;
import com.iit.internship.security.InternshipAccessGuard;
import com.iit.internship.service.InternshipStepService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class InternshipStepServiceImpl implements InternshipStepService {

    private final InternshipStepRepository stepRepository;
    private final InternshipRepository internshipRepository;
    private final TeacherRepository teacherRepository;
    private final TrackingMapper trackingMapper;
    private final InternshipAccessGuard accessGuard;

    public InternshipStepServiceImpl(InternshipStepRepository stepRepository,
                                     InternshipRepository internshipRepository,
                                     TeacherRepository teacherRepository,
                                     TrackingMapper trackingMapper,
                                     InternshipAccessGuard accessGuard) {
        this.stepRepository = stepRepository;
        this.internshipRepository = internshipRepository;
        this.teacherRepository = teacherRepository;
        this.trackingMapper = trackingMapper;
        this.accessGuard = accessGuard;
    }

    @Override
    public List<StepResponseDto> findByInternship(Long internshipId) {
        Internship internship = internshipRepository.findWithDetailsById(internshipId)
                .orElseThrow(() -> new ResourceNotFoundException("Stage", internshipId));
        accessGuard.assertCanRead(internship);
        return stepRepository.findByInternshipIdOrderByOrderIndexAsc(internshipId)
                .stream()
                .map(trackingMapper::toStepDto)
                .toList();
    }

    @Override
    @Transactional
    public StepResponseDto create(Long internshipId, StepCreateRequestDto dto) {
        Internship internship = internshipRepository.findWithDetailsById(internshipId)
                .orElseThrow(() -> new ResourceNotFoundException("Stage", internshipId));
        accessGuard.assertAssignedTeacherOrAdmin(internship);

        if (stepRepository.existsByInternshipIdAndOrderIndex(internshipId, dto.orderIndex())) {
            throw new ConflictException("Une etape avec l'ordre " + dto.orderIndex() + " existe deja pour ce stage.");
        }

        InternshipStep step = new InternshipStep(
                internship,
                dto.title().trim(),
                dto.description(),
                dto.orderIndex(),
                dto.dueDate()
        );
        return trackingMapper.toStepDto(stepRepository.save(step));
    }

    @Override
    @Transactional
    public StepResponseDto submitByStudent(Long stepId) {
        InternshipStep step = stepRepository.findWithDetailsById(stepId)
                .orElseThrow(() -> new ResourceNotFoundException("Etape", stepId));
        Internship internship = internshipRepository.findWithDetailsById(step.getInternship().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Stage", step.getInternship().getId()));
        accessGuard.assertOwnerStudent(internship);

        if (step.getStatus() == StepStatus.VALIDATED) {
            throw new BusinessRuleException("Une etape deja validee ne peut plus etre soumise.");
        }
        step.setStatus(StepStatus.SUBMITTED);
        return trackingMapper.toStepDto(stepRepository.save(step));
    }

    @Override
    @Transactional
    public StepResponseDto validateByTeacher(Long stepId, StepValidationRequestDto dto) {
        InternshipStep step = stepRepository.findWithDetailsById(stepId)
                .orElseThrow(() -> new ResourceNotFoundException("Etape", stepId));
        Internship internship = internshipRepository.findWithDetailsById(step.getInternship().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Stage", step.getInternship().getId()));
        accessGuard.assertAssignedTeacher(internship);

        if (dto.status() != StepStatus.VALIDATED && dto.status() != StepStatus.NEEDS_REVISION) {
            throw new BusinessRuleException(
                    "Statut de validation invalide. Valeurs autorisees : VALIDATED ou NEEDS_REVISION."
            );
        }

        CustomUserDetails currentUser = accessGuard.requireCurrentUser();
        Teacher teacher = teacherRepository.findByUserId(currentUser.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Profil enseignant introuvable."));

        step.setStatus(dto.status());
        step.setValidationComment(dto.validationComment());
        step.setValidatedBy(teacher);
        step.setValidatedAt(dto.status() == StepStatus.VALIDATED ? LocalDateTime.now() : null);

        return trackingMapper.toStepDto(stepRepository.save(step));
    }

    @Override
    @Transactional
    public void delete(Long stepId) {
        InternshipStep step = stepRepository.findWithDetailsById(stepId)
                .orElseThrow(() -> new ResourceNotFoundException("Etape", stepId));
        Internship internship = internshipRepository.findWithDetailsById(step.getInternship().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Stage", step.getInternship().getId()));
        accessGuard.assertAssignedTeacherOrAdmin(internship);
        stepRepository.delete(step);
    }
}

