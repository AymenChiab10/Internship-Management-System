package com.iit.internship.service;

import com.iit.internship.dto.request.ObservationRequestDto;
import com.iit.internship.dto.response.ObservationResponseDto;

import java.util.List;

public interface ObservationService {

    List<ObservationResponseDto> findByInternship(Long internshipId);

    ObservationResponseDto create(Long internshipId, ObservationRequestDto dto);

    void delete(Long observationId);
}

