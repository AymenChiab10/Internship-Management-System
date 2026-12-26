package com.iit.internship.web;

import com.iit.internship.InternshipManagementApplication;
import com.iit.internship.entity.Company;
import com.iit.internship.entity.Internship;
import com.iit.internship.entity.Student;
import com.iit.internship.entity.Teacher;
import com.iit.internship.entity.User;
import com.iit.internship.entity.enums.InternshipStatus;
import com.iit.internship.entity.enums.InternshipType;
import com.iit.internship.entity.enums.Role;
import com.iit.internship.repository.CompanyRepository;
import com.iit.internship.repository.InternshipRepository;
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
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = InternshipManagementApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class WebMvcSecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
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

    private CustomUserDetails adminPrincipal;
    private CustomUserDetails teacher1Principal;
    private CustomUserDetails teacher2Principal;
    private CustomUserDetails student1Principal;
    private Internship internship;

    @BeforeEach
    void setUp() {
        User admin = userRepository.save(new User("admin.web@iit.tn", "$2a$10$hash", Role.ROLE_ADMIN, true));
        User t1 = userRepository.save(new User("prof1.web@iit.tn", "$2a$10$hash", Role.ROLE_TEACHER, true));
        User t2 = userRepository.save(new User("prof2.web@iit.tn", "$2a$10$hash", Role.ROLE_TEACHER, true));
        User s1 = userRepository.save(new User("etu1.web@iit.tn", "$2a$10$hash", Role.ROLE_STUDENT, true));

        adminPrincipal = new CustomUserDetails(admin);
        teacher1Principal = new CustomUserDetails(t1);
        teacher2Principal = new CustomUserDetails(t2);
        student1Principal = new CustomUserDetails(s1);

        Teacher teacher1 = teacherRepository.save(new Teacher("ENS-W1", "Salma", "Trabelsi", null, "Info", "Spring", t1));
        teacherRepository.save(new Teacher("ENS-W2", "Karim", "Ayari", null, "Info", "Cloud", t2));
        Student student1 = studentRepository.save(new Student("ETU-W1", "Ahmed", "Ben Ali", null, "GL", "3A", s1));
        Company company = companyRepository.save(new Company(
                "WebTestCo", "IT", null, "Sfax", "Tunisie", null, "Ali", "ali@webtest.tn", null
        ));

        internship = new Internship();
        internship.setTitle("Stage SSR/CSR Demo");
        internship.setAcademicYear("2026-2027");
        internship.setInternshipType(InternshipType.PFE);
        internship.setStartDate(LocalDate.of(2027, 2, 1));
        internship.setEndDate(LocalDate.of(2027, 6, 30));
        internship.setStatus(InternshipStatus.IN_PROGRESS);
        internship.setStudent(student1);
        internship.setTeacher(teacher1);
        internship.setCompany(company);
        internship = internshipRepository.save(internship);
    }

    @Test
    @DisplayName("SSR : GET /login affiche la page de connexion (200)")
    void shouldRenderLoginPage() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Internship Management System")));
    }

    @Test
    @DisplayName("Securite SSR : non authentifie sur /admin/dashboard redirige vers /login")
    void shouldRedirectUnauthenticatedToLogin() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @DisplayName("SSR Admin : toutes les vues principales rendent correctement (200)")
    void shouldRenderAdminPages() throws Exception {
        mockMvc.perform(get("/admin/dashboard").with(user(adminPrincipal))).andExpect(status().isOk());
        mockMvc.perform(get("/admin/students").with(user(adminPrincipal))).andExpect(status().isOk());
        mockMvc.perform(get("/admin/teachers").with(user(adminPrincipal))).andExpect(status().isOk());
        mockMvc.perform(get("/admin/companies").with(user(adminPrincipal))).andExpect(status().isOk());
        mockMvc.perform(get("/admin/internships").with(user(adminPrincipal))).andExpect(status().isOk());
        mockMvc.perform(get("/admin/internships/" + internship.getId()).with(user(adminPrincipal))).andExpect(status().isOk());
    }

    @Test
    @DisplayName("SSR Admin : POST /admin/companies cree l'entreprise et redirige")
    void shouldCreateCompanyViaSsrForm() throws Exception {
        mockMvc.perform(post("/admin/companies")
                        .with(user(adminPrincipal))
                        .with(csrf())
                        .param("name", "Nouvelle Entreprise IIT")
                        .param("sector", "Logiciel")
                        .param("city", "Sfax")
                        .param("country", "Tunisie")
                        .param("contactName", "Sami")
                        .param("contactEmail", "sami@entreprise.tn"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/companies"));
    }

    @Test
    @DisplayName("SSR RBAC & Ownership : espaces Enseignant et Etudiant proteges")
    void shouldRenderRoleSpacesAndBlockUnauthorized() throws Exception {
        mockMvc.perform(get("/teacher/dashboard").with(user(teacher1Principal))).andExpect(status().isOk());
        mockMvc.perform(get("/teacher/internships/" + internship.getId()).with(user(teacher1Principal))).andExpect(status().isOk());
        mockMvc.perform(get("/teacher/internships/" + internship.getId()).with(user(teacher2Principal))).andExpect(status().isForbidden());

        mockMvc.perform(get("/student/dashboard").with(user(student1Principal))).andExpect(status().isOk());
        mockMvc.perform(get("/student/internships/" + internship.getId()).with(user(student1Principal))).andExpect(status().isOk());
        mockMvc.perform(get("/admin/students").with(user(student1Principal))).andExpect(status().isForbidden());
    }
}

