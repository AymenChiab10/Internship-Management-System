package com.iit.internship.mapper;

import com.iit.internship.dto.response.InternshipDetailDto;
import com.iit.internship.dto.response.InternshipSummaryDto;
import com.iit.internship.entity.Internship;
import org.springframework.stereotype.Component;

@Component
public class InternshipMapper {

    public InternshipSummaryDto toSummaryDto(Internship internship) {
        return new InternshipSummaryDto(
                internship.getId(),
                internship.getTitle(),
                internship.getAcademicYear(),
                internship.getInternshipType(),
                internship.getStartDate(),
                internship.getEndDate(),
                internship.getStatus(),
                internship.getStudent().getId(),
                internship.getStudent().getFullName(),
                internship.getStudent().getStudentCode(),
                internship.getTeacher() != null ? internship.getTeacher().getId() : null,
                internship.getTeacher() != null ? internship.getTeacher().getFullName() : null,
                internship.getCompany().getId(),
                internship.getCompany().getName()
        );
    }

    public InternshipDetailDto toDetailDto(Internship internship, int totalSteps,
                                           int validatedSteps, int latestProgressPercentage) {
        return new InternshipDetailDto(
                internship.getId(),
                internship.getTitle(),
                internship.getDescription(),
                internship.getAcademicYear(),
                internship.getInternshipType(),
                internship.getStartDate(),
                internship.getEndDate(),
                internship.getStatus(),
                internship.getCompanySupervisorName(),
                internship.getCompanySupervisorEmail(),
                internship.getStudent().getId(),
                internship.getStudent().getStudentCode(),
                internship.getStudent().getFullName(),
                internship.getStudent().getUser().getEmail(),
                internship.getStudent().getProgram(),
                internship.getTeacher() != null ? internship.getTeacher().getId() : null,
                internship.getTeacher() != null ? internship.getTeacher().getFullName() : null,
                internship.getTeacher() != null ? internship.getTeacher().getUser().getEmail() : null,
                internship.getCompany().getId(),
                internship.getCompany().getName(),
                internship.getCompany().getCity(),
                internship.getCompany().getSector(),
                totalSteps,
                validatedSteps,
                latestProgressPercentage,
                internship.getCreatedAt(),
                internship.getUpdatedAt()
        );
    }
}

