package com.iit.internship.service;

import com.iit.internship.dto.request.InternshipRequestDto;
import com.iit.internship.dto.response.InternshipDetailDto;
import com.iit.internship.dto.response.InternshipSummaryDto;
import com.iit.internship.entity.enums.InternshipStatus;
import com.iit.internship.entity.enums.InternshipType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface InternshipService {

    Page<InternshipSummaryDto> search(InternshipStatus status, InternshipType type,
                                      String academicYear, String keyword, Pageable pageable);

    List<String> findAcademicYears();

    List<InternshipSummaryDto> findForCurrentTeacher();

    List<InternshipSummaryDto> findForCurrentStudent();

    InternshipDetailDto findDetailById(Long id);

    InternshipDetailDto create(InternshipRequestDto dto);

    InternshipDetailDto update(Long id, InternshipRequestDto dto);

    InternshipDetailDto assignTeacher(Long internshipId, Long teacherId);

    void delete(Long id);
}

