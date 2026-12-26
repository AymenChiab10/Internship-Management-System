package com.iit.internship.service;

import com.iit.internship.dto.request.ObservationRequestDto;
import com.iit.internship.dto.request.StepValidationRequestDto;
import com.iit.internship.dto.response.StepResponseDto;
import com.iit.internship.entity.Company;
import com.iit.internship.entity.Internship;
import com.iit.internship.entity.InternshipStep;
import com.iit.internship.entity.Student;
import com.iit.internship.entity.Teacher;
import com.iit.internship.entity.User;
import com.iit.internship.entity.enums.ObservationType;
import com.iit.internship.entity.enums.Role;
import com.iit.internship.entity.enums.StepStatus;
import com.iit.internship.exception.BusinessRuleException;
import com.iit.internship.exception.ForbiddenAccessException;
import com.iit.internship.mapper.TrackingMapper;
import com.iit.internship.repository.InternshipRepository;
import com.iit.internship.repository.InternshipStepRepository;
import com.iit.internship.repository.MeetingRepository;
import com.iit.internship.repository.ObservationRepository;
import com.iit.internship.repository.TeacherRepository;
import com.iit.internship.security.CustomUserDetails;
import com.iit.internship.security.InternshipAccessGuard;
import com.iit.internship.service.impl.InternshipStepServiceImpl;
import com.iit.internship.service.impl.ObservationServiceImpl;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrackingSecurityAndRulesTest {

    @Mock
    private InternshipStepRepository stepRepository;
    @Mock
    private InternshipRepository internshipRepository;
    @Mock
    private TeacherRepository teacherRepository;
    @Mock
    private MeetingRepository meetingRepository;
    @Mock
    private ObservationRepository observationRepository;

    private InternshipAccessGuard accessGuard;
    private InternshipStepServiceImpl stepService;
    private ObservationServiceImpl observationService;

    private User assignedTeacherUser;
    private User otherTeacherUser;
    private User ownerStudentUser;
    private Teacher assignedTeacher;
    private Internship internship;
    private Internship otherInternship;

    @BeforeEach
    void setUp() {
        accessGuard = new InternshipAccessGuard();
        TrackingMapper mapper = new TrackingMapper();
        stepService = new InternshipStepServiceImpl(stepRepository, internshipRepository, teacherRepository, mapper, accessGuard);
        observationService = new ObservationServiceImpl(observationRepository, internshipRepository, stepRepository, meetingRepository, teacherRepository, mapper, accessGuard);

        assignedTeacherUser = new User("prof1@iit.tn", "h", Role.ROLE_TEACHER, true);
        assignedTeacherUser.setId(2L);
        otherTeacherUser = new User("prof2@iit.tn", "h", Role.ROLE_TEACHER, true);
        otherTeacherUser.setId(3L);
        ownerStudentUser = new User("etu1@iit.tn", "h", Role.ROLE_STUDENT, true);
        ownerStudentUser.setId(4L);

        assignedTeacher = new Teacher("ENS-1", "Salma", "Trabelsi", null, "Info", null, assignedTeacherUser);
        assignedTeacher.setId(20L);
        Student student = new Student("ETU-1", "Sami", "Haddad", null, "GL", "3A", ownerStudentUser);
        student.setId(40L);
        Company company = new Company("TechCo", "IT", null, "Tunis", "Tunisie", null, "Bob", "bob@tech.tn", null);

        internship = new Internship();
        internship.setId(100L);
        internship.setStudent(student);
        internship.setTeacher(assignedTeacher);
        internship.setCompany(company);

        otherInternship = new Internship();
        otherInternship.setId(200L);
        otherInternship.setStudent(student);
        otherInternship.setTeacher(assignedTeacher);
        otherInternship.setCompany(company);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private void authenticateAs(User user) {
        CustomUserDetails principal = new CustomUserDetails(user);
        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    @Test
    @DisplayName("RM-20 : un enseignant non affecte ne peut pas lire un autre stage (403)")
    void shouldDenyUnassignedTeacherAccess() {
        authenticateAs(otherTeacherUser);
        assertThatThrownBy(() -> accessGuard.assertCanRead(internship))
                .isInstanceOf(ForbiddenAccessException.class);
    }

    @Test
    @DisplayName("RM-19 : un etudiant proprietaire peut lire son stage mais ne peut pas valider une etape")
    void shouldAllowStudentReadButDenyStepValidation() {
        authenticateAs(ownerStudentUser);
        accessGuard.assertCanRead(internship);
        assertThatThrownBy(() -> accessGuard.assertAssignedTeacher(internship))
                .isInstanceOf(ForbiddenAccessException.class);
    }

    @Test
    @DisplayName("RM-13 : l'enseignant affecte peut valider une etape soumise")
    void shouldAllowAssignedTeacherToValidateStep() {
        authenticateAs(assignedTeacherUser);
        InternshipStep step = new InternshipStep(internship, "Conception", "UML", 2, LocalDate.of(2027, 3, 1));
        step.setId(7L);
        step.setStatus(StepStatus.SUBMITTED);

        when(stepRepository.findWithDetailsById(7L)).thenReturn(Optional.of(step));
        when(internshipRepository.findWithDetailsById(100L)).thenReturn(Optional.of(internship));
        when(teacherRepository.findByUserId(2L)).thenReturn(Optional.of(assignedTeacher));
        when(stepRepository.save(any(InternshipStep.class))).thenAnswer(inv -> inv.getArgument(0));

        StepResponseDto dto = stepService.validateByTeacher(7L, new StepValidationRequestDto(StepStatus.VALIDATED, "Tres bon travail"));
        assertThat(dto.status()).isEqualTo(StepStatus.VALIDATED);
        assertThat(dto.validatedAt()).isNotNull();
        assertThat(dto.validatedByTeacherId()).isEqualTo(20L);
    }

    @Test
    @DisplayName("RM-16 : doit refuser une observation referenceant une etape d'un autre stage")
    void shouldRejectCrossInternshipStepOnObservation() {
        authenticateAs(assignedTeacherUser);
        InternshipStep foreignStep = new InternshipStep(otherInternship, "Etape etrangere", null, 1, null);
        foreignStep.setId(99L);

        when(internshipRepository.findWithDetailsById(100L)).thenReturn(Optional.of(internship));
        when(stepRepository.findWithDetailsById(99L)).thenReturn(Optional.of(foreignStep));

        ObservationRequestDto req = new ObservationRequestDto(ObservationType.OBSERVATION, "Test", 99L, null);
        assertThatThrownBy(() -> observationService.create(100L, req))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("n'appartient pas a ce stage");
    }
}

