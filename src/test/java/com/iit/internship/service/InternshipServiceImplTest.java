package com.iit.internship.service;

import com.iit.internship.dto.request.InternshipRequestDto;
import com.iit.internship.dto.response.InternshipDetailDto;
import com.iit.internship.entity.Company;
import com.iit.internship.entity.Internship;
import com.iit.internship.entity.InternshipStep;
import com.iit.internship.entity.Student;
import com.iit.internship.entity.Teacher;
import com.iit.internship.entity.User;
import com.iit.internship.entity.enums.InternshipStatus;
import com.iit.internship.entity.enums.InternshipType;
import com.iit.internship.entity.enums.Role;
import com.iit.internship.entity.enums.StepStatus;
import com.iit.internship.exception.BusinessRuleException;
import com.iit.internship.exception.ConflictException;
import com.iit.internship.mapper.InternshipMapper;
import com.iit.internship.repository.CompanyRepository;
import com.iit.internship.repository.InternshipRepository;
import com.iit.internship.repository.InternshipStepRepository;
import com.iit.internship.repository.ProgressRepository;
import com.iit.internship.repository.StudentRepository;
import com.iit.internship.repository.TeacherRepository;
import com.iit.internship.security.InternshipAccessGuard;
import com.iit.internship.service.impl.InternshipServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InternshipServiceImplTest {

    @Mock
    private InternshipRepository internshipRepository;
    @Mock
    private StudentRepository studentRepository;
    @Mock
    private TeacherRepository teacherRepository;
    @Mock
    private CompanyRepository companyRepository;
    @Mock
    private InternshipStepRepository stepRepository;
    @Mock
    private ProgressRepository progressRepository;
    @Mock
    private InternshipAccessGuard accessGuard;

    private InternshipServiceImpl internshipService;

    private Student student;
    private Teacher teacher;
    private Company company;

    @BeforeEach
    void setUp() {
        internshipService = new InternshipServiceImpl(
                internshipRepository,
                studentRepository,
                teacherRepository,
                companyRepository,
                stepRepository,
                progressRepository,
                new InternshipMapper(),
                accessGuard
        );

        User studentUser = new User("etudiant@iit.tn", "hash", Role.ROLE_STUDENT, true);
        studentUser.setId(10L);
        student = new Student("ETU-001", "Youssef", "Kammoun", null, "GL", "3A", studentUser);
        student.setId(1L);

        User teacherUser = new User("prof@iit.tn", "hash", Role.ROLE_TEACHER, true);
        teacherUser.setId(20L);
        teacher = new Teacher("ENS-001", "Amira", "Gharbi", null, "Info", "Spring", teacherUser);
        teacher.setId(2L);

        company = new Company("SoftLab", "IT", null, "Sfax", "Tunisie", null, "Ali", "ali@softlab.tn", null);
        company.setId(3L);
    }

    @Test
    @DisplayName("RM-08 : doit creer un stage valide et generer 5 etapes standard")
    void shouldCreateInternshipAndGenerateFiveDefaultSteps() {
        InternshipRequestDto dto = new InternshipRequestDto(
                "API Gestion RH", "Description", "2026-2027", InternshipType.PFE,
                LocalDate.of(2027, 2, 1), LocalDate.of(2027, 6, 30),
                InternshipStatus.PLANNED, "Ali", "ali@softlab.tn", 1L, 2L, 3L
        );

        when(studentRepository.findWithUserById(1L)).thenReturn(Optional.of(student));
        when(companyRepository.findById(3L)).thenReturn(Optional.of(company));
        when(teacherRepository.findWithUserById(2L)).thenReturn(Optional.of(teacher));
        when(internshipRepository.existsByStudentIdAndAcademicYearAndInternshipTypeAndStatusIn(
                eq(1L), eq("2026-2027"), eq(InternshipType.PFE), anyCollection())).thenReturn(false);
        when(internshipRepository.save(any(Internship.class))).thenAnswer(inv -> {
            Internship i = inv.getArgument(0);
            i.setId(100L);
            return i;
        });
        when(stepRepository.countByInternshipId(100L)).thenReturn(5L);
        when(stepRepository.countByInternshipIdAndStatus(100L, StepStatus.VALIDATED)).thenReturn(0L);
        when(progressRepository.findFirstByInternshipIdOrderByDeclaredAtDesc(100L)).thenReturn(Optional.empty());

        InternshipDetailDto result = internshipService.create(dto);

        assertThat(result.id()).isEqualTo(100L);
        assertThat(result.totalSteps()).isEqualTo(5);
        assertThat(result.teacherId()).isEqualTo(2L);
        verify(stepRepository, times(5)).save(any(InternshipStep.class));
    }

    @Test
    @DisplayName("RM-05 : doit refuser une date de fin anterieure ou egale a la date de debut")
    void shouldRejectInvalidDates() {
        InternshipRequestDto dto = new InternshipRequestDto(
                "Stage invalide", null, "2026-2027", InternshipType.PFE,
                LocalDate.of(2027, 6, 1), LocalDate.of(2027, 5, 1),
                InternshipStatus.PLANNED, null, null, 1L, null, 3L
        );

        assertThatThrownBy(() -> internshipService.create(dto))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("date de fin");
        verify(internshipRepository, never()).save(any());
    }

    @Test
    @DisplayName("RM-06 : doit refuser un second stage actif du meme type et meme annee")
    void shouldRejectDuplicateActiveInternship() {
        InternshipRequestDto dto = new InternshipRequestDto(
                "Stage doublon", null, "2026-2027", InternshipType.PFE,
                LocalDate.of(2027, 2, 1), LocalDate.of(2027, 6, 30),
                InternshipStatus.IN_PROGRESS, null, null, 1L, null, 3L
        );

        when(studentRepository.findWithUserById(1L)).thenReturn(Optional.of(student));
        when(companyRepository.findById(3L)).thenReturn(Optional.of(company));
        when(internshipRepository.existsByStudentIdAndAcademicYearAndInternshipTypeAndStatusIn(
                eq(1L), eq("2026-2027"), eq(InternshipType.PFE), anyCollection())).thenReturn(true);

        assertThatThrownBy(() -> internshipService.create(dto))
                .isInstanceOf(ConflictException.class);
        verify(internshipRepository, never()).save(any());
    }

    @Test
    @DisplayName("RM-09 : doit refuser la cloture si toutes les etapes ne sont pas validees")
    void shouldRejectCompletionWhenStepsNotAllValidated() {
        Internship existing = new Internship();
        existing.setId(50L);
        existing.setStatus(InternshipStatus.IN_PROGRESS);
        existing.setStudent(student);
        existing.setCompany(company);

        InternshipRequestDto dto = new InternshipRequestDto(
                "Stage", null, "2026-2027", InternshipType.PFE,
                LocalDate.of(2027, 2, 1), LocalDate.of(2027, 6, 30),
                InternshipStatus.COMPLETED, null, null, 1L, null, 3L
        );

        when(internshipRepository.findWithDetailsById(50L)).thenReturn(Optional.of(existing));
        when(studentRepository.findWithUserById(1L)).thenReturn(Optional.of(student));
        when(companyRepository.findById(3L)).thenReturn(Optional.of(company));
        when(stepRepository.countByInternshipId(50L)).thenReturn(5L);
        when(stepRepository.countByInternshipIdAndStatus(50L, StepStatus.VALIDATED)).thenReturn(3L);

        assertThatThrownBy(() -> internshipService.update(50L, dto))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("3/5");
        verify(internshipRepository, never()).save(any());
    }

    @Test
    @DisplayName("RM-11 : doit refuser la suppression d'un stage IN_PROGRESS")
    void shouldRejectDeletingInProgressInternship() {
        Internship existing = new Internship();
        existing.setId(60L);
        existing.setStatus(InternshipStatus.IN_PROGRESS);

        when(internshipRepository.findById(60L)).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> internshipService.delete(60L))
                .isInstanceOf(BusinessRuleException.class);
        verify(internshipRepository, never()).delete(org.mockito.ArgumentMatchers.<Internship>any());
    }
}

