package com.iit.internship.service;

import com.iit.internship.dto.request.CompanyRequestDto;
import com.iit.internship.dto.response.CompanyResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface CompanyService {

    Page<CompanyResponseDto> search(String keyword, Pageable pageable);

    List<CompanyResponseDto> findAll();

    CompanyResponseDto findById(Long id);

    CompanyResponseDto create(CompanyRequestDto dto);

    CompanyResponseDto update(Long id, CompanyRequestDto dto);

    void delete(Long id);
}

