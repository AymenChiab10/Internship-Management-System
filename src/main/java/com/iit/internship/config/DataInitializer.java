package com.iit.internship.config;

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
import com.iit.internship.repository.CompanyRepository;
import com.iit.internship.repository.DeliverableRepository;
import com.iit.internship.repository.InternshipRepository;
import com.iit.internship.repository.InternshipStepRepository;
import com.iit.internship.repository.MeetingRepository;
import com.iit.internship.repository.ObservationRepository;
import com.iit.internship.repository.ProgressRepository;
import com.iit.internship.repository.StudentRepository;
import com.iit.internship.repository.TeacherRepository;
import com.iit.internship.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Initialise un jeu de donnees de demonstration idempotent pour les profils dev et docker.
 */
@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final CompanyRepository companyRepository;
    private final InternshipRepository internshipRepository;
    private final InternshipStepRepository stepRepository;
    private final MeetingRepository meetingRepository;
    private final ProgressRepository progressRepository;
    private final DeliverableRepository deliverableRepository;
    private final ObservationRepository observationRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           StudentRepository studentRepository,
                           TeacherRepository teacherRepository,
                           CompanyRepository companyRepository,
                           InternshipRepository internshipRepository,
                           InternshipStepRepository stepRepository,
                           MeetingRepository meetingRepository,
                           ProgressRepository progressRepository,
                           DeliverableRepository deliverableRepository,
                           ObservationRepository observationRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
        this.companyRepository = companyRepository;
        this.internshipRepository = internshipRepository;
        this.stepRepository = stepRepository;
        this.meetingRepository = meetingRepository;
        this.progressRepository = progressRepository;
        this.deliverableRepository = deliverableRepository;
        this.observationRepository = observationRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            log.info("Donnees deja presentes en base — initialisation ignoree.");
            return;
        }

        log.info("Initialisation des donnees de demonstration IIT...");

        // Admin
        userRepository.save(new User("admin@iit.tn", passwordEncoder.encode("admin123"), Role.ROLE_ADMIN, true));

        // Enseignants
        User t1User = userRepository.save(new User("salma.trabelsi@iit.tn", passwordEncoder.encode("prof123"), Role.ROLE_TEACHER, true));
        User t2User = userRepository.save(new User("karim.ayari@iit.tn", passwordEncoder.encode("prof123"), Role.ROLE_TEACHER, true));
        Teacher teacher1 = teacherRepository.save(new Teacher(
                "ENS-2026-001", "Salma", "Trabelsi", "22333444",
                "Genie Informatique", "Architecture Logicielle & Spring", t1User
        ));
        Teacher teacher2 = teacherRepository.save(new Teacher(
                "ENS-2026-002", "Karim", "Ayari", "22555666",
                "Reseaux & Cloud", "DevOps & Securite", t2User
        ));

        // Etudiants
        User s1User = userRepository.save(new User("ahmed.benali@iit.tn", passwordEncoder.encode("etu123"), Role.ROLE_STUDENT, true));
        User s2User = userRepository.save(new User("lina.gharbi@iit.tn", passwordEncoder.encode("etu123"), Role.ROLE_STUDENT, true));
        User s3User = userRepository.save(new User("youssef.kammoun@iit.tn", passwordEncoder.encode("etu123"), Role.ROLE_STUDENT, true));
        Student student1 = studentRepository.save(new Student(
                "ETU-2026-001", "Ahmed", "Ben Ali", "55111222",
                "Genie Logiciel", "Ingenieur 3A", s1User
        ));
        Student student2 = studentRepository.save(new Student(
                "ETU-2026-002", "Lina", "Gharbi", "55333444",
                "Genie Informatique", "Ingenieur 3A", s2User
        ));
        studentRepository.save(new Student(
                "ETU-2026-003", "Youssef", "Kammoun", "55555666",
                "Business Intelligence", "Ingenieur 2A", s3User
        ));

        // Entreprises
        Company c1 = companyRepository.save(new Company(
                "TechNova Solutions", "Developpement Logiciel", "Route de Tunis km 4",
                "Sfax", "Tunisie", "https://technova.example.tn",
                "Amine Mansour", "amine@technova.example.tn", "74123456"
        ));
        Company c2 = companyRepository.save(new Company(
                "CloudScale Tunisia", "Cloud & DevOps", "Les Berges du Lac 2",
                "Tunis", "Tunisie", "https://cloudscale.example.tn",
                "Sonia Haddad", "sonia@cloudscale.example.tn", "71987654"
        ));
        companyRepository.save(new Company(
                "DataPulse Analytics", "Data & IA", "Technopole El Ghazala",
                "Ariana", "Tunisie", "https://datapulse.example.tn",
                "Mehdi Chaari", "mehdi@datapulse.example.tn", "71222333"
        ));

        // Stage 1 (IN_PROGRESS, assigne a teacher1 et student1)
        Internship i1 = new Internship();
        i1.setTitle("Plateforme Hybride SSR/CSR de Gestion des Stages");
        i1.setDescription("Conception et realisation d'une application Spring Boot 3 avec Thymeleaf, REST API et Docker.");
        i1.setAcademicYear("2026-2027");
        i1.setInternshipType(InternshipType.PFE);
        i1.setStartDate(LocalDate.of(2027, 2, 1));
        i1.setEndDate(LocalDate.of(2027, 6, 30));
        i1.setStatus(InternshipStatus.IN_PROGRESS);
        i1.setCompanySupervisorName("Amine Mansour");
        i1.setCompanySupervisorEmail("amine@technova.example.tn");
        i1.setStudent(student1);
        i1.setTeacher(teacher1);
        i1.setCompany(c1);
        i1 = internshipRepository.save(i1);

        List<InternshipStep> i1Steps = createSteps(i1);
        i1Steps.get(0).setStatus(StepStatus.VALIDATED);
        i1Steps.get(0).setValidatedBy(teacher1);
        i1Steps.get(0).setValidatedAt(LocalDateTime.now().minusDays(10));
        i1Steps.get(0).setValidationComment("Cahier des charges clair et complet.");
        stepRepository.save(i1Steps.get(0));

        i1Steps.get(1).setStatus(StepStatus.SUBMITTED);
        stepRepository.save(i1Steps.get(1));

        Meeting m1 = new Meeting();
        m1.setInternship(i1);
        m1.setTeacher(teacher1);
        m1.setTitle("Reunion de lancement et cadrage");
        m1.setScheduledAt(LocalDateTime.now().minusDays(12));
        m1.setDurationMinutes(45);
        m1.setMode(MeetingMode.IN_PERSON);
        m1.setLocationOrLink("Salle B204 - IIT");
        m1.setAgenda("Validation du perimetre fonctionnel et de la stack Spring Boot.");
        m1.setSummary("Perimetre valide, passage a la modelisation UML.");
        m1.setStatus(MeetingStatus.COMPLETED);
        m1 = meetingRepository.save(m1);

        Meeting m2 = new Meeting();
        m2.setInternship(i1);
        m2.setTeacher(teacher1);
        m2.setTitle("Revue de conception UML et API REST");
        m2.setScheduledAt(LocalDateTime.now().plusDays(5));
        m2.setDurationMinutes(30);
        m2.setMode(MeetingMode.ONLINE);
        m2.setLocationOrLink("https://meet.example.com/iit-pfe-001");
        m2.setAgenda("Validation des diagrammes de classes, paquetages et endpoints REST.");
        m2.setStatus(MeetingStatus.SCHEDULED);
        meetingRepository.save(m2);

        Progress p1 = new Progress();
        p1.setInternship(i1);
        p1.setStep(i1Steps.get(0));
        p1.setTitle("Analyse fonctionnelle terminee");
        p1.setDescription("Redaction des cas d'utilisation et des regles metier RM-01 a RM-20.");
        p1.setCompletionPercentage(25);
        progressRepository.save(p1);

        Progress p2 = new Progress();
        p2.setInternship(i1);
        p2.setStep(i1Steps.get(1));
        p2.setTitle("Modelisation BDD et API REST");
        p2.setDescription("Creation du schema Flyway V1, des entites JPA et des DTO Java records.");
        p2.setCompletionPercentage(45);
        progressRepository.save(p2);

        Deliverable d1 = new Deliverable();
        d1.setInternship(i1);
        d1.setStep(i1Steps.get(0));
        d1.setTitle("Cahier des charges v1.0");
        d1.setDescription("Specification detaillee du besoin et planning previsionnel.");
        d1.setType(DeliverableType.REPORT);
        d1.setResourceUrl("https://example.com/docs/cahier-des-charges-v1.pdf");
        deliverableRepository.save(d1);

        Deliverable d2 = new Deliverable();
        d2.setInternship(i1);
        d2.setStep(i1Steps.get(1));
        d2.setTitle("Depot GitHub du projet");
        d2.setDescription("Code source Spring Boot 3, Thymeleaf et migrations Flyway.");
        d2.setType(DeliverableType.CODE_REPO);
        d2.setResourceUrl("https://github.com/iit/internship-management-system");
        deliverableRepository.save(d2);

        Observation o1 = new Observation();
        o1.setInternship(i1);
        o1.setAuthorTeacher(teacher1);
        o1.setStep(i1Steps.get(0));
        o1.setMeeting(m1);
        o1.setType(ObservationType.OBSERVATION);
        o1.setContent("Tres bon demarrage, les responsabilites entre SSR et CSR sont bien definies.");
        observationRepository.save(o1);

        Observation o2 = new Observation();
        o2.setInternship(i1);
        o2.setAuthorTeacher(teacher1);
        o2.setStep(i1Steps.get(1));
        o2.setType(ObservationType.RECOMMENDATION);
        o2.setContent("Penser a inclure deux diagrammes de sequence (SSR et CSR) dans le rapport final.");
        observationRepository.save(o2);

        // Stage 2 (PLANNED, sans enseignant pour illustrer l'affectation admin)
        Internship i2 = new Internship();
        i2.setTitle("Automatisation CI/CD et Observabilite Kubernetes");
        i2.setDescription("Mise en place d'une chaine DevOps complete avec Docker, GitHub Actions et Prometheus.");
        i2.setAcademicYear("2026-2027");
        i2.setInternshipType(InternshipType.PERFECTIONNEMENT);
        i2.setStartDate(LocalDate.of(2027, 7, 1));
        i2.setEndDate(LocalDate.of(2027, 8, 31));
        i2.setStatus(InternshipStatus.PLANNED);
        i2.setCompanySupervisorName("Sonia Haddad");
        i2.setCompanySupervisorEmail("sonia@cloudscale.example.tn");
        i2.setStudent(student2);
        i2.setTeacher(null);
        i2.setCompany(c2);
        i2 = internshipRepository.save(i2);
        createSteps(i2);

        log.info("Donnees demo creees : admin@iit.tn / admin123 | salma.trabelsi@iit.tn / prof123 | ahmed.benali@iit.tn / etu123");
    }

    private List<InternshipStep> createSteps(Internship internship) {
        return List.of(
                stepRepository.save(new InternshipStep(internship, "Cahier des charges", "Analyse et specifications.", 1, internship.getStartDate().plusDays(14))),
                stepRepository.save(new InternshipStep(internship, "Conception", "Diagrammes UML et schema BDD.", 2, internship.getStartDate().plusDays(35))),
                stepRepository.save(new InternshipStep(internship, "Developpement", "Implementation iterative.", 3, internship.getStartDate().plusDays(85))),
                stepRepository.save(new InternshipStep(internship, "Tests et Validation", "Tests unitaires, integration et securite.", 4, internship.getStartDate().plusDays(115))),
                stepRepository.save(new InternshipStep(internship, "Rapport final", "Redaction du rapport et soutenance.", 5, internship.getEndDate()))
        );
    }
}

