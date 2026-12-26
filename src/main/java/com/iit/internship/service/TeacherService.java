package com.iit.internship.service;

import com.iit.internship.dto.request.TeacherRequestDto;
import com.iit.internship.dto.response.TeacherResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface TeacherService {

    Page<TeacherResponseDto> search(String keyword, Pageable pageable);

    List<TeacherResponseDto> findAll();

    TeacherResponseDto findById(Long id);

    TeacherResponseDto create(TeacherRequestDto dto);

    TeacherResponseDto update(Long id, TeacherRequestDto dto);

    void delete(Long id);
}

