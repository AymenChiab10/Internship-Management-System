package com.iit.internship.service;

import com.iit.internship.dto.request.StepCreateRequestDto;
import com.iit.internship.dto.request.StepValidationRequestDto;
import com.iit.internship.dto.response.StepResponseDto;

import java.util.List;

public interface InternshipStepService {

    List<StepResponseDto> findByInternship(Long internshipId);

    StepResponseDto create(Long internshipId, StepCreateRequestDto dto);

    StepResponseDto submitByStudent(Long stepId);

    StepResponseDto validateByTeacher(Long stepId, StepValidationRequestDto dto);

    void delete(Long stepId);
}

