package com.iit.internship.service.impl;

import com.iit.internship.dto.request.ProgressRequestDto;
import com.iit.internship.dto.response.ProgressResponseDto;
import com.iit.internship.entity.Internship;
import com.iit.internship.entity.InternshipStep;
import com.iit.internship.entity.Progress;
import com.iit.internship.entity.enums.StepStatus;
import com.iit.internship.exception.BusinessRuleException;
import com.iit.internship.exception.ResourceNotFoundException;
import com.iit.internship.mapper.TrackingMapper;
import com.iit.internship.repository.InternshipRepository;
import com.iit.internship.repository.InternshipStepRepository;
import com.iit.internship.repository.ProgressRepository;
import com.iit.internship.security.InternshipAccessGuard;
import com.iit.internship.service.ProgressService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ProgressServiceImpl implements ProgressService {

    private final ProgressRepository progressRepository;
    private final InternshipRepository internshipRepository;
    private final InternshipStepRepository stepRepository;
    private final TrackingMapper trackingMapper;
    private final InternshipAccessGuard accessGuard;

    public ProgressServiceImpl(ProgressRepository progressRepository,
                               InternshipRepository internshipRepository,
                               InternshipStepRepository stepRepository,
                               TrackingMapper trackingMapper,
                               InternshipAccessGuard accessGuard) {
        this.progressRepository = progressRepository;
        this.internshipRepository = internshipRepository;
        this.stepRepository = stepRepository;
        this.trackingMapper = trackingMapper;
        this.accessGuard = accessGuard;
    }

    @Override
    public List<ProgressResponseDto> findByInternship(Long internshipId) {
        Internship internship = internshipRepository.findWithDetailsById(internshipId)
                .orElseThrow(() -> new ResourceNotFoundException("Stage", internshipId));
        accessGuard.assertCanRead(internship);
        return progressRepository.findByInternshipIdOrderByDeclaredAtDesc(internshipId)
                .stream()
                .map(trackingMapper::toProgressDto)
                .toList();
    }

    @Override
    @Transactional
    public ProgressResponseDto create(Long internshipId, ProgressRequestDto dto) {
        Internship internship = internshipRepository.findWithDetailsById(internshipId)
                .orElseThrow(() -> new ResourceNotFoundException("Stage", internshipId));
        accessGuard.assertOwnerStudent(internship);

        InternshipStep step = resolveAndVerifyStep(dto.stepId(), internshipId);
        if (step != null && step.getStatus() == StepStatus.PENDING) {
            step.setStatus(StepStatus.IN_PROGRESS);
            stepRepository.save(step);
        }

        Progress progress = new Progress();
        progress.setInternship(internship);
        progress.setStep(step);
        progress.setTitle(dto.title().trim());
        progress.setDescription(dto.description().trim());
        progress.setCompletionPercentage(dto.completionPercentage());

        return trackingMapper.toProgressDto(progressRepository.save(progress));
    }

    @Override
    @Transactional
    public void delete(Long progressId) {
        Progress progress = progressRepository.findWithDetailsById(progressId)
                .orElseThrow(() -> new ResourceNotFoundException("Avancement", progressId));
        Internship internship = internshipRepository.findWithDetailsById(progress.getInternship().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Stage", progress.getInternship().getId()));
        accessGuard.assertOwnerStudent(internship);
        progressRepository.delete(progress);
    }

    private InternshipStep resolveAndVerifyStep(Long stepId, Long internshipId) {
        if (stepId == null) {
            return null;
        }
        InternshipStep step = stepRepository.findWithDetailsById(stepId)
                .orElseThrow(() -> new ResourceNotFoundException("Etape", stepId));
        if (!step.getInternship().getId().equals(internshipId)) {
            throw new BusinessRuleException("L'etape selectionnee n'appartient pas a ce stage.");
        }
        return step;
    }
}

