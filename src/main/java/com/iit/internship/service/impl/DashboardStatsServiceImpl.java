package com.iit.internship.service.impl;

import com.iit.internship.dto.response.DashboardStatsDto;
import com.iit.internship.entity.enums.InternshipStatus;
import com.iit.internship.entity.enums.InternshipType;
import com.iit.internship.entity.enums.MeetingStatus;
import com.iit.internship.entity.enums.StepStatus;
import com.iit.internship.repository.CompanyRepository;
import com.iit.internship.repository.InternshipRepository;
import com.iit.internship.repository.InternshipStepRepository;
import com.iit.internship.repository.MeetingRepository;
import com.iit.internship.repository.StudentRepository;
import com.iit.internship.repository.TeacherRepository;
import com.iit.internship.service.DashboardStatsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class DashboardStatsServiceImpl implements DashboardStatsService {

    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final CompanyRepository companyRepository;
    private final InternshipRepository internshipRepository;
    private final InternshipStepRepository stepRepository;
    private final MeetingRepository meetingRepository;

    public DashboardStatsServiceImpl(StudentRepository studentRepository,
                                     TeacherRepository teacherRepository,
                                     CompanyRepository companyRepository,
                                     InternshipRepository internshipRepository,
                                     InternshipStepRepository stepRepository,
                                     MeetingRepository meetingRepository) {
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
        this.companyRepository = companyRepository;
        this.internshipRepository = internshipRepository;
        this.stepRepository = stepRepository;
        this.meetingRepository = meetingRepository;
    }

    @Override
    public DashboardStatsDto getDashboardStats() {
        long totalStudents = studentRepository.count();
        long totalTeachers = teacherRepository.count();
        long totalCompanies = companyRepository.count();
        long totalInternships = internshipRepository.count();
        long internshipsWithoutTeacher = internshipRepository.countByTeacherIsNull();
        long totalMeetingsScheduled = meetingRepository.countByStatus(MeetingStatus.SCHEDULED);
        long totalSteps = stepRepository.count();
        long validatedSteps = stepRepository.countByStatus(StepStatus.VALIDATED);
        double stepValidationRate = totalSteps == 0 ? 0.0
                : Math.round((validatedSteps * 1000.0) / totalSteps) / 10.0;

        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (InternshipStatus status : InternshipStatus.values()) {
            byStatus.put(status.name(), 0L);
        }
        for (Object[] row : internshipRepository.countGroupedByStatus()) {
            byStatus.put(row[0].toString(), (Long) row[1]);
        }

        Map<String, Long> byType = new LinkedHashMap<>();
        for (InternshipType type : InternshipType.values()) {
            byType.put(type.name(), 0L);
        }
        for (Object[] row : internshipRepository.countGroupedByType()) {
            byType.put(row[0].toString(), (Long) row[1]);
        }

        return new DashboardStatsDto(
                totalStudents,
                totalTeachers,
                totalCompanies,
                totalInternships,
                internshipsWithoutTeacher,
                totalMeetingsScheduled,
                totalSteps,
                validatedSteps,
                stepValidationRate,
                byStatus,
                byType
        );
    }
}

