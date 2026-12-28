package com.iit.internship.service.impl;

import com.iit.internship.dto.request.DeliverableRequestDto;
import com.iit.internship.dto.response.DeliverableResponseDto;
import com.iit.internship.entity.Deliverable;
import com.iit.internship.entity.Internship;
import com.iit.internship.entity.InternshipStep;
import com.iit.internship.exception.BusinessRuleException;
import com.iit.internship.exception.ResourceNotFoundException;
import com.iit.internship.mapper.TrackingMapper;
import com.iit.internship.repository.DeliverableRepository;
import com.iit.internship.repository.InternshipRepository;
import com.iit.internship.repository.InternshipStepRepository;
import com.iit.internship.security.InternshipAccessGuard;
import com.iit.internship.service.DeliverableService;
import com.iit.internship.service.storage.DeliverableStorageAdapter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class DeliverableServiceImpl implements DeliverableService {

    private final DeliverableRepository deliverableRepository;
    private final InternshipRepository internshipRepository;
    private final InternshipStepRepository stepRepository;
    private final TrackingMapper trackingMapper;
    private final InternshipAccessGuard accessGuard;
    private final DeliverableStorageAdapter storageAdapter;

    public DeliverableServiceImpl(DeliverableRepository deliverableRepository,
                                  InternshipRepository internshipRepository,
                                  InternshipStepRepository stepRepository,
                                  TrackingMapper trackingMapper,
                                  InternshipAccessGuard accessGuard,
                                  DeliverableStorageAdapter storageAdapter) {
        this.deliverableRepository = deliverableRepository;
        this.internshipRepository = internshipRepository;
        this.stepRepository = stepRepository;
        this.trackingMapper = trackingMapper;
        this.accessGuard = accessGuard;
        this.storageAdapter = storageAdapter;
    }

    @Override
    public List<DeliverableResponseDto> findByInternship(Long internshipId) {
        Internship internship = internshipRepository.findWithDetailsById(internshipId)
                .orElseThrow(() -> new ResourceNotFoundException("Stage", internshipId));
        accessGuard.assertCanRead(internship);
        return deliverableRepository.findByInternshipIdOrderBySubmittedAtDesc(internshipId)
                .stream()
                .map(trackingMapper::toDeliverableDto)
                .toList();
    }

    @Override
    @Transactional
    public DeliverableResponseDto create(Long internshipId, DeliverableRequestDto dto) {
        Internship internship = internshipRepository.findWithDetailsById(internshipId)
                .orElseThrow(() -> new ResourceNotFoundException("Stage", internshipId));
        accessGuard.assertOwnerStudent(internship);

        InternshipStep step = null;
        if (dto.stepId() != null) {
            step = stepRepository.findWithDetailsById(dto.stepId())
                    .orElseThrow(() -> new ResourceNotFoundException("Etape", dto.stepId()));
            if (!step.getInternship().getId().equals(internshipId)) {
                throw new BusinessRuleException("L'etape selectionnee n'appartient pas a ce stage.");
            }
        }

        Deliverable deliverable = new Deliverable();
        deliverable.setInternship(internship);
        deliverable.setStep(step);
        deliverable.setTitle(dto.title().trim());
        deliverable.setDescription(dto.description() == null || dto.description().isBlank() ? null : dto.description().trim());
        deliverable.setType(dto.type());
        deliverable.setResourceUrl(storageAdapter.store(dto.resourceUrl()));

        return trackingMapper.toDeliverableDto(deliverableRepository.save(deliverable));
    }

    @Override
    @Transactional
    public void delete(Long deliverableId) {
        Deliverable deliverable = deliverableRepository.findWithDetailsById(deliverableId)
                .orElseThrow(() -> new ResourceNotFoundException("Livrable", deliverableId));
        Internship internship = internshipRepository.findWithDetailsById(deliverable.getInternship().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Stage", deliverable.getInternship().getId()));
        accessGuard.assertOwnerStudent(internship);
        storageAdapter.delete(deliverable.getResourceUrl());
        deliverableRepository.delete(deliverable);
    }
}

