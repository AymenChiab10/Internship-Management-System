package com.iit.internship.repository;

import com.iit.internship.InternshipManagementApplication;
import com.iit.internship.entity.Company;
import com.iit.internship.entity.Deliverable;
import com.iit.internship.entity.Internship;
import com.iit.internship.entity.InternshipStep;
import com.iit.internship.entity.Meeting;
import com.iit.internship.entity.Observation;
import com.iit.internship.entity.Progress;
import com.iit.internship.entity.Student;
import com.iit.internship.entity.Teacher;
import com.iit.internship.entity.User;
import com.iit.internship.entity.enums.DeliverableType;
import com.iit.internship.entity.enums.InternshipStatus;
import com.iit.internship.entity.enums.InternshipType;
import com.iit.internship.entity.enums.MeetingMode;
import com.iit.internship.entity.enums.MeetingStatus;
import com.iit.internship.entity.enums.ObservationType;
import com.iit.internship.entity.enums.Role;
import com.iit.internship.entity.enums.StepStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@ActiveProfiles("test")
@ContextConfiguration(classes = InternshipManagementApplication.class)
class InternshipRepositoryTest {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private StudentRepository studentRepository;
    @Autowired
    private TeacherRepository teacherRepository;
    @Autowired
    private CompanyRepository companyRepository;
    @Autowired
    private InternshipRepository internshipRepository;
    @Autowired
    private InternshipStepRepository stepRepository;
    @Autowired
    private MeetingRepository meetingRepository;
    @Autowired
    private ProgressRepository progressRepository;
    @Autowired
    private DeliverableRepository deliverableRepository;
    @Autowired
    private ObservationRepository observationRepository;

    private User studentUser;
    private User teacherUser;
    private Student student;
    private Teacher teacher;
    private Company company;
    private Internship internship;

    @BeforeEach
    void setUp() {
        studentUser = userRepository.save(new User("ahmed@iit.tn", "hash1", Role.ROLE_STUDENT, true));
        teacherUser = userRepository.save(new User("salma@iit.tn", "hash2", Role.ROLE_TEACHER, true));

        student = studentRepository.save(new Student(
                "ETU-2026-001", "Ahmed", "Ben Ali", "22111222",
                "Genie Informatique", "Ingenieur 3A", studentUser
        ));

        teacher = teacherRepository.save(new Teacher(
                "ENS-2026-001", "Salma", "Trabelsi", "22333444",
                "Informatique", "Architecture Logicielle", teacherUser
        ));

        company = companyRepository.save(new Company(
                "TechNova", "Developpement Logiciel", "Route de Tunis km 3",
                "Sfax", "Tunisie", "https://technova.example.tn",
                "Karim Mansour", "karim@technova.example.tn", "74000111"
        ));

        internship = new Internship();
        internship.setTitle("Plateforme Cloud de Suivi des Stages");
        internship.setDescription("Conception et developpement Spring Boot");
        internship.setAcademicYear("2026-2027");
        internship.setInternshipType(InternshipType.PFE);
        internship.setStartDate(LocalDate.of(2027, 2, 1));
        internship.setEndDate(LocalDate.of(2027, 6, 30));
        internship.setStatus(InternshipStatus.IN_PROGRESS);
        internship.setCompanySupervisorName("Karim Mansour");
        internship.setCompanySupervisorEmail("karim@technova.example.tn");
        internship.setStudent(student);
        internship.setTeacher(teacher);
        internship.setCompany(company);
        internship = internshipRepository.save(internship);
    }

    @Test
    @DisplayName("Doit refuser deux utilisateurs avec le meme email (contrainte unique)")
    void shouldRejectDuplicateUserEmail() {
        User duplicate = new User("ahmed@iit.tn", "otherHash", Role.ROLE_STUDENT, true);
        assertThatThrownBy(() -> userRepository.saveAndFlush(duplicate))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @DisplayName("Doit retrouver un stage avec ses details et filtrer par enseignant/etudiant")
    void shouldFindInternshipWithDetailsAndFilterByActors() {
        Internship found = internshipRepository.findWithDetailsById(internship.getId()).orElseThrow();
        assertThat(found.getStudent().getUser().getEmail()).isEqualTo("ahmed@iit.tn");
        assertThat(found.getTeacher().getUser().getEmail()).isEqualTo("salma@iit.tn");
        assertThat(found.getCompany().getName()).isEqualTo("TechNova");

        assertThat(internshipRepository.findByStudentUserIdOrderByStartDateDesc(studentUser.getId())).hasSize(1);
        assertThat(internshipRepository.findByTeacherUserIdOrderByStartDateDesc(teacherUser.getId())).hasSize(1);
        assertThat(internshipRepository.existsByStudentIdAndAcademicYearAndInternshipTypeAndStatusIn(
                student.getId(),
                "2026-2027",
                InternshipType.PFE,
                List.of(InternshipStatus.PLANNED, InternshipStatus.IN_PROGRESS)
        )).isTrue();
    }

    @Test
    @DisplayName("Doit rechercher et calculer les statistiques des stages")
    void shouldSearchAndComputeStats() {
        Page<Internship> page = internshipRepository.search(
                InternshipStatus.IN_PROGRESS,
                InternshipType.PFE,
                "2026-2027",
                "Cloud",
                PageRequest.of(0, 10)
        );
        assertThat(page.getTotalElements()).isEqualTo(1);
        assertThat(internshipRepository.countByStatus(InternshipStatus.IN_PROGRESS)).isEqualTo(1);
        assertThat(internshipRepository.countByInternshipType(InternshipType.PFE)).isEqualTo(1);
        assertThat(internshipRepository.countByTeacherIsNull()).isZero();
        assertThat(internshipRepository.findDistinctAcademicYears()).containsExactly("2026-2027");
    }

    @Test
    @DisplayName("Doit refuser deux etapes avec le meme orderIndex dans un meme stage")
    void shouldRejectDuplicateStepOrderWithinInternship() {
        InternshipStep step1 = new InternshipStep(internship, "Cahier des charges", null, 1, LocalDate.of(2027, 2, 20));
        InternshipStep stepDuplicate = new InternshipStep(internship, "Conception", null, 1, LocalDate.of(2027, 3, 10));
        stepRepository.saveAndFlush(step1);

        assertThatThrownBy(() -> stepRepository.saveAndFlush(stepDuplicate))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @DisplayName("Doit persister et relire etapes, reunions, avancements, livrables et observations")
    void shouldPersistFullTrackingWorkflow() {
        InternshipStep step1 = new InternshipStep(internship, "Cahier des charges", "Analyse", 1, LocalDate.of(2027, 2, 20));
        step1.setStatus(StepStatus.VALIDATED);
        step1.setValidatedBy(teacher);
        step1.setValidatedAt(LocalDateTime.now());
        step1 = stepRepository.save(step1);

        InternshipStep step2 = stepRepository.save(
                new InternshipStep(internship, "Conception", "UML", 2, LocalDate.of(2027, 3, 15))
        );

        Meeting meeting = new Meeting();
        meeting.setInternship(internship);
        meeting.setTeacher(teacher);
        meeting.setTitle("Point d'avancement S2");
        meeting.setScheduledAt(LocalDateTime.now().plusDays(3));
        meeting.setDurationMinutes(45);
        meeting.setMode(MeetingMode.ONLINE);
        meeting.setLocationOrLink("https://meet.example.com/iit-stage");
        meeting.setStatus(MeetingStatus.SCHEDULED);
        meeting = meetingRepository.save(meeting);

        Progress progress = new Progress();
        progress.setInternship(internship);
        progress.setStep(step2);
        progress.setTitle("Diagrammes UML");
        progress.setDescription("Classes et paquetages finalises");
        progress.setCompletionPercentage(40);
        progressRepository.save(progress);

        Deliverable deliverable = new Deliverable();
        deliverable.setInternship(internship);
        deliverable.setStep(step2);
        deliverable.setTitle("Depot GitHub v0.2");
        deliverable.setType(DeliverableType.CODE_REPO);
        deliverable.setResourceUrl("https://github.com/iit/internship-system");
        deliverableRepository.save(deliverable);

        Observation observation = new Observation();
        observation.setInternship(internship);
        observation.setAuthorTeacher(teacher);
        observation.setStep(step2);
        observation.setMeeting(meeting);
        observation.setType(ObservationType.RECOMMENDATION);
        observation.setContent("Ajouter un diagramme de sequence CSR");
        observationRepository.save(observation);

        assertThat(stepRepository.findByInternshipIdOrderByOrderIndexAsc(internship.getId()))
                .extracting(InternshipStep::getOrderIndex)
                .containsExactly(1, 2);
        assertThat(stepRepository.countByInternshipIdAndStatus(internship.getId(), StepStatus.VALIDATED)).isEqualTo(1);
        assertThat(meetingRepository.findByInternshipIdOrderByScheduledAtDesc(internship.getId())).hasSize(1);
        assertThat(progressRepository.findByInternshipIdOrderByDeclaredAtDesc(internship.getId())).hasSize(1);
        assertThat(deliverableRepository.findByInternshipIdOrderBySubmittedAtDesc(internship.getId())).hasSize(1);
        assertThat(observationRepository.findByInternshipIdOrderByCreatedAtDesc(internship.getId()))
                .singleElement()
                .satisfies(obs -> {
                    assertThat(obs.getAuthorTeacher().getFullName()).isEqualTo("Salma Trabelsi");
                    assertThat(obs.getMeeting().getTitle()).isEqualTo("Point d'avancement S2");
                    assertThat(obs.getStep().getId()).isEqualTo(step2.getId());
                });
        assertThat(step1.getValidatedBy().getId()).isEqualTo(teacher.getId());
    }
}

