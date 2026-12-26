package com.iit.internship.service;

import com.iit.internship.dto.request.ProgressRequestDto;
import com.iit.internship.dto.response.ProgressResponseDto;

import java.util.List;

public interface ProgressService {

    List<ProgressResponseDto> findByInternship(Long internshipId);

    ProgressResponseDto create(Long internshipId, ProgressRequestDto dto);

    void delete(Long progressId);
}

