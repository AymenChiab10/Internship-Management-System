package com.iit.internship.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.iit.internship.InternshipManagementApplication;
import com.iit.internship.dto.request.DeliverableRequestDto;
import com.iit.internship.dto.request.InternshipRequestDto;
import com.iit.internship.dto.request.MeetingRequestDto;
import com.iit.internship.dto.request.ObservationRequestDto;
import com.iit.internship.dto.request.ProgressRequestDto;
import com.iit.internship.dto.request.StepValidationRequestDto;
import com.iit.internship.entity.Company;
import com.iit.internship.entity.Internship;
import com.iit.internship.entity.InternshipStep;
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
import com.iit.internship.repository.CompanyRepository;
import com.iit.internship.repository.InternshipRepository;
import com.iit.internship.repository.InternshipStepRepository;
import com.iit.internship.repository.StudentRepository;
import com.iit.internship.repository.TeacherRepository;
import com.iit.internship.repository.UserRepository;
import com.iit.internship.security.CustomUserDetails;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = InternshipManagementApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class RestApiSecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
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

    private CustomUserDetails adminPrincipal;
    private CustomUserDetails teacher1Principal;
    private CustomUserDetails teacher2Principal;
    private CustomUserDetails student1Principal;
    private CustomUserDetails student2Principal;

    private Student student2;
    private Teacher teacher1;
    private Company company;
    private Internship internship1;
    private InternshipStep step1;

    @BeforeEach
    void setUp() {
        User adminUser = userRepository.save(new User("admin.test@iit.tn", "$2a$10$hash", Role.ROLE_ADMIN, true));
        User t1User = userRepository.save(new User("prof1.test@iit.tn", "$2a$10$hash", Role.ROLE_TEACHER, true));
        User t2User = userRepository.save(new User("prof2.test@iit.tn", "$2a$10$hash", Role.ROLE_TEACHER, true));
        User s1User = userRepository.save(new User("etu1.test@iit.tn", "$2a$10$hash", Role.ROLE_STUDENT, true));
        User s2User = userRepository.save(new User("etu2.test@iit.tn", "$2a$10$hash", Role.ROLE_STUDENT, true));

        adminPrincipal = new CustomUserDetails(adminUser);
        teacher1Principal = new CustomUserDetails(t1User);
        teacher2Principal = new CustomUserDetails(t2User);
        student1Principal = new CustomUserDetails(s1User);
        student2Principal = new CustomUserDetails(s2User);

        teacher1 = teacherRepository.save(new Teacher("ENS-T1", "Salma", "Trabelsi", null, "Info", "Spring", t1User));
        teacherRepository.save(new Teacher("ENS-T2", "Karim", "Ayari", null, "Info", "Reseaux", t2User));

        Student student1 = studentRepository.save(new Student("ETU-S1", "Ahmed", "Ben Ali", null, "GL", "3A", s1User));
        student2 = studentRepository.save(new Student("ETU-S2", "Lina", "Gharbi", null, "GL", "3A", s2User));

        company = companyRepository.save(new Company(
                "TechNova Test", "IT", "Centre Ville", "Sfax", "Tunisie",
                "https://technova.example.tn", "Contact", "contact@technova.example.tn", "74000000"
        ));

        internship1 = new Internship();
        internship1.setTitle("Application de Gestion des Stages");
        internship1.setAcademicYear("2026-2027");
        internship1.setInternshipType(InternshipType.PFE);
        internship1.setStartDate(LocalDate.of(2027, 2, 1));
        internship1.setEndDate(LocalDate.of(2027, 6, 30));
        internship1.setStatus(InternshipStatus.IN_PROGRESS);
        internship1.setStudent(student1);
        internship1.setTeacher(teacher1);
        internship1.setCompany(company);
        internship1 = internshipRepository.save(internship1);

        step1 = new InternshipStep(internship1, "Cahier des charges", "Analyse", 1, LocalDate.of(2027, 2, 28));
        step1.setStatus(StepStatus.SUBMITTED);
        step1 = stepRepository.save(step1);
    }

    @Test
    @DisplayName("Non authentifie : GET /api/stats/dashboard doit retourner 401 JSON")
    void shouldReturn401JsonWhenUnauthenticated() throws Exception {
        mockMvc.perform(get("/api/stats/dashboard"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.path").value("/api/stats/dashboard"));
    }

    @Test
    @DisplayName("RBAC : un etudiant ne peut pas consulter les statistiques admin (403)")
    void shouldReturn403WhenStudentCallsStats() throws Exception {
        mockMvc.perform(get("/api/stats/dashboard").with(user(student1Principal)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    @DisplayName("Admin : GET /api/stats/dashboard retourne 200 avec compteurs exacts")
    void shouldReturnStatsForAdmin() throws Exception {
        mockMvc.perform(get("/api/stats/dashboard").with(user(adminPrincipal)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalStudents").value(2))
                .andExpect(jsonPath("$.totalTeachers").value(2))
                .andExpect(jsonPath("$.totalCompanies").value(1))
                .andExpect(jsonPath("$.totalInternships").value(1))
                .andExpect(jsonPath("$.totalSteps").value(1));
    }

    @Test
    @DisplayName("CSRF : POST /api/internships sans token CSRF doit retourner 403")
    void shouldRejectPostWithoutCsrf() throws Exception {
        InternshipRequestDto req = new InternshipRequestDto(
                "Stage sans CSRF", null, "2026-2027", InternshipType.INITIATION,
                LocalDate.of(2027, 7, 1), LocalDate.of(2027, 8, 1),
                InternshipStatus.PLANNED, null, null, student2.getId(), teacher1.getId(), company.getId()
        );

        mockMvc.perform(post("/api/internships")
                        .with(user(adminPrincipal))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Admin : POST /api/internships cree le stage (201) avec 5 etapes")
    void shouldCreateInternshipWithDefaultSteps() throws Exception {
        InternshipRequestDto req = new InternshipRequestDto(
                "Stage DevOps", "Pipeline CI/CD", "2026-2027", InternshipType.PFE,
                LocalDate.of(2027, 2, 1), LocalDate.of(2027, 6, 30),
                InternshipStatus.PLANNED, "Chef", "chef@technova.example.tn",
                student2.getId(), teacher1.getId(), company.getId()
        );

        mockMvc.perform(post("/api/internships")
                        .with(user(adminPrincipal))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Stage DevOps"))
                .andExpect(jsonPath("$.totalSteps").value(5));
    }

    @Test
    @DisplayName("Validation : POST /api/internships invalide retourne 400 avec fieldErrors")
    void shouldReturn400WithFieldErrorsOnInvalidInternship() throws Exception {
        InternshipRequestDto invalid = new InternshipRequestDto(
                "", null, "2026/2027", null,
                LocalDate.of(2027, 2, 1), LocalDate.of(2027, 6, 30),
                InternshipStatus.PLANNED, null, "not-an-email",
                null, null, null
        );

        mockMvc.perform(post("/api/internships")
                        .with(user(adminPrincipal))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors.title").exists())
                .andExpect(jsonPath("$.fieldErrors.academicYear").exists())
                .andExpect(jsonPath("$.fieldErrors.studentId").exists());
    }

    @Test
    @DisplayName("Ownership : un autre etudiant ou enseignant non affecte recoit 403")
    void shouldBlockUnauthorizedActorsOnInternshipDetail() throws Exception {
        mockMvc.perform(get("/api/internships/" + internship1.getId()).with(user(teacher2Principal)))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/internships/" + internship1.getId()).with(user(student2Principal)))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/internships/" + internship1.getId()).with(user(student1Principal)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(internship1.getId()));
    }

    @Test
    @DisplayName("Etudiant proprietaire : declare un avancement (201) et depose un livrable (201 / 400 URL invalide)")
    void shouldAllowStudentProgressAndDeliverable() throws Exception {
        ProgressRequestDto progressReq = new ProgressRequestDto(
                "Sprint 1 termine", "Entites et repositories completes", 35, step1.getId()
        );
        mockMvc.perform(post("/api/internships/" + internship1.getId() + "/progress")
                        .with(user(student1Principal))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(progressReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.completionPercentage").value(35));

        DeliverableRequestDto validDeliv = new DeliverableRequestDto(
                "Depot GitHub", "Code source", DeliverableType.CODE_REPO,
                "https://github.com/iit/internship-system", step1.getId()
        );
        mockMvc.perform(post("/api/internships/" + internship1.getId() + "/deliverables")
                        .with(user(student1Principal))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validDeliv)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("CODE_REPO"));

        DeliverableRequestDto badUrlDeliv = new DeliverableRequestDto(
                "Lien invalide", null, DeliverableType.OTHER, "ftp://invalid.local/file", null
        );
        mockMvc.perform(post("/api/internships/" + internship1.getId() + "/deliverables")
                        .with(user(student1Principal))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(badUrlDeliv)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.resourceUrl").exists());
    }

    @Test
    @DisplayName("Enseignant affecte : valide etape, planifie reunion et ajoute observation (etudiant refuse 403)")
    void shouldAllowAssignedTeacherTrackingActions() throws Exception {
        StepValidationRequestDto valReq = new StepValidationRequestDto(StepStatus.VALIDATED, "Conforme");
        mockMvc.perform(patch("/api/steps/" + step1.getId() + "/validate")
                        .with(user(student1Principal))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(valReq)))
                .andExpect(status().isForbidden());

        mockMvc.perform(patch("/api/steps/" + step1.getId() + "/validate")
                        .with(user(teacher1Principal))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(valReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("VALIDATED"));

        MeetingRequestDto meetingReq = new MeetingRequestDto(
                "Point S1", LocalDateTime.now().plusDays(4), 30,
                MeetingMode.ONLINE, "https://meet.example.com/s1", "Revue architecture", null, MeetingStatus.SCHEDULED
        );
        mockMvc.perform(post("/api/internships/" + internship1.getId() + "/meetings")
                        .with(user(teacher1Principal))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(meetingReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Point S1"));

        ObservationRequestDto obsReq = new ObservationRequestDto(
                ObservationType.RECOMMENDATION, "Ajouter tests de securite", step1.getId(), null
        );
        mockMvc.perform(post("/api/internships/" + internship1.getId() + "/observations")
                        .with(user(teacher1Principal))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(obsReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("RECOMMENDATION"));
    }
}

