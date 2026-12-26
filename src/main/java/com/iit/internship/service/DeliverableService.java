package com.iit.internship.service;

import com.iit.internship.dto.request.DeliverableRequestDto;
import com.iit.internship.dto.response.DeliverableResponseDto;

import java.util.List;

public interface DeliverableService {

    List<DeliverableResponseDto> findByInternship(Long internshipId);

    DeliverableResponseDto create(Long internshipId, DeliverableRequestDto dto);

    void delete(Long deliverableId);
}

