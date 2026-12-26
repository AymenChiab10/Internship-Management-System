package com.iit.internship.service;

import com.iit.internship.dto.request.StudentRequestDto;
import com.iit.internship.dto.response.StudentResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface StudentService {

    Page<StudentResponseDto> search(String keyword, Pageable pageable);

    List<StudentResponseDto> findAll();

    StudentResponseDto findById(Long id);

    StudentResponseDto create(StudentRequestDto dto);

    StudentResponseDto update(Long id, StudentRequestDto dto);

    void delete(Long id);
}

