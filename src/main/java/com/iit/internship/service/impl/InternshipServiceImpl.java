package com.iit.internship.service.impl;

import com.iit.internship.dto.request.InternshipRequestDto;
import com.iit.internship.dto.response.InternshipDetailDto;
import com.iit.internship.dto.response.InternshipSummaryDto;
import com.iit.internship.entity.Company;
import com.iit.internship.entity.Internship;
import com.iit.internship.entity.InternshipStep;
import com.iit.internship.entity.Progress;
import com.iit.internship.entity.Student;
import com.iit.internship.entity.Teacher;
import com.iit.internship.entity.enums.InternshipStatus;
import com.iit.internship.entity.enums.StepStatus;
import com.iit.internship.exception.BusinessRuleException;
import com.iit.internship.exception.ConflictException;
import com.iit.internship.exception.ResourceNotFoundException;
import com.iit.internship.mapper.InternshipMapper;
import com.iit.internship.repository.CompanyRepository;
import com.iit.internship.repository.InternshipRepository;
import com.iit.internship.repository.InternshipStepRepository;
import com.iit.internship.repository.ProgressRepository;
import com.iit.internship.repository.StudentRepository;
import com.iit.internship.repository.TeacherRepository;
import com.iit.internship.security.CustomUserDetails;
import com.iit.internship.security.InternshipAccessGuard;
import com.iit.internship.service.InternshipService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class InternshipServiceImpl implements InternshipService {

    private static final List<InternshipStatus> ACTIVE_STATUSES =
            List.of(InternshipStatus.PLANNED, InternshipStatus.IN_PROGRESS);

    private static final List<String> DEFAULT_STEP_TITLES = List.of(
            "Cahier des charges",
            "Conception",
            "Developpement",
            "Tests et Validation",
            "Rapport final"
    );

    private static final List<String> DEFAULT_STEP_DESCRIPTIONS = List.of(
            "Analyse des besoins fonctionnels et redaction du cahier des charges.",
            "Modelisation UML, architecture logicielle et conception de la base de donnees.",
            "Implementation iterative des fonctionnalites demandees.",
            "Tests unitaires, tests d'integration et validation technique.",
            "Redaction du rapport final et preparation de la soutenance."
    );

    private final InternshipRepository internshipRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final CompanyRepository companyRepository;
    private final InternshipStepRepository stepRepository;
    private final ProgressRepository progressRepository;
    private final InternshipMapper internshipMapper;
    private final InternshipAccessGuard accessGuard;

    public InternshipServiceImpl(InternshipRepository internshipRepository,
                                 StudentRepository studentRepository,
                                 TeacherRepository teacherRepository,
                                 CompanyRepository companyRepository,
                                 InternshipStepRepository stepRepository,
                                 ProgressRepository progressRepository,
                                 InternshipMapper internshipMapper,
                                 InternshipAccessGuard accessGuard) {
        this.internshipRepository = internshipRepository;
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
        this.companyRepository = companyRepository;
        this.stepRepository = stepRepository;
        this.progressRepository = progressRepository;
        this.internshipMapper = internshipMapper;
        this.accessGuard = accessGuard;
    }

    @Override
    public Page<InternshipSummaryDto> search(InternshipStatus status,
                                             com.iit.internship.entity.enums.InternshipType type,
                                             String academicYear, String keyword, Pageable pageable) {
        return internshipRepository.search(status, type, academicYear, keyword, pageable)
                .map(internshipMapper::toSummaryDto);
    }

    @Override
    public List<String> findAcademicYears() {
        return internshipRepository.findDistinctAcademicYears();
    }

    @Override
    public List<InternshipSummaryDto> findForCurrentTeacher() {
        CustomUserDetails currentUser = accessGuard.requireCurrentUser();
        return internshipRepository.findByTeacherUserIdOrderByStartDateDesc(currentUser.getUserId())
                .stream()
                .map(internshipMapper::toSummaryDto)
                .toList();
    }

    @Override
    public List<InternshipSummaryDto> findForCurrentStudent() {
        CustomUserDetails currentUser = accessGuard.requireCurrentUser();
        return internshipRepository.findByStudentUserIdOrderByStartDateDesc(currentUser.getUserId())
                .stream()
                .map(internshipMapper::toSummaryDto)
                .toList();
    }

    @Override
    public InternshipDetailDto findDetailById(Long id) {
        Internship internship = internshipRepository.findWithDetailsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Stage", id));
        accessGuard.assertCanRead(internship);
        return buildDetailDto(internship);
    }

    @Override
    @Transactional
    public InternshipDetailDto create(InternshipRequestDto dto) {
        accessGuard.assertAdmin();
        validateDates(dto.startDate(), dto.endDate());

        Student student = studentRepository.findWithUserById(dto.studentId())
                .orElseThrow(() -> new ResourceNotFoundException("Etudiant", dto.studentId()));
        Company company = companyRepository.findById(dto.companyId())
                .orElseThrow(() -> new ResourceNotFoundException("Entreprise", dto.companyId()));
        Teacher teacher = resolveTeacher(dto.teacherId());

        InternshipStatus initialStatus = dto.status() != null ? dto.status() : InternshipStatus.PLANNED;
        if (initialStatus == InternshipStatus.COMPLETED) {
            throw new BusinessRuleException("Un stage ne peut pas etre cree directement avec le statut COMPLETED.");
        }

        if (ACTIVE_STATUSES.contains(initialStatus)
                && internshipRepository.existsByStudentIdAndAcademicYearAndInternshipTypeAndStatusIn(
                student.getId(), dto.academicYear(), dto.internshipType(), ACTIVE_STATUSES)) {
            throw new ConflictException(
                    "Cet etudiant possede deja un stage actif de type " + dto.internshipType()
                            + " pour l'annee " + dto.academicYear() + "."
            );
        }

        Internship internship = new Internship();
        applyFields(internship, dto, student, teacher, company, initialStatus);
        internship = internshipRepository.save(internship);

        createDefaultSteps(internship);
        return buildDetailDto(internship);
    }

    @Override
    @Transactional
    public InternshipDetailDto update(Long id, InternshipRequestDto dto) {
        accessGuard.assertAdmin();
        Internship internship = internshipRepository.findWithDetailsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Stage", id));
        validateDates(dto.startDate(), dto.endDate());

        Student student = studentRepository.findWithUserById(dto.studentId())
                .orElseThrow(() -> new ResourceNotFoundException("Etudiant", dto.studentId()));
        Company company = companyRepository.findById(dto.companyId())
                .orElseThrow(() -> new ResourceNotFoundException("Entreprise", dto.companyId()));
        Teacher teacher = resolveTeacher(dto.teacherId());

        InternshipStatus targetStatus = dto.status() != null ? dto.status() : internship.getStatus();
        if (targetStatus == InternshipStatus.COMPLETED) {
            validateCanComplete(internship.getId());
        }

        if (ACTIVE_STATUSES.contains(targetStatus)
                && internshipRepository.existsByStudentIdAndAcademicYearAndInternshipTypeAndStatusInAndIdNot(
                student.getId(), dto.academicYear(), dto.internshipType(), ACTIVE_STATUSES, id)) {
            throw new ConflictException(
                    "Cet etudiant possede deja un autre stage actif de type " + dto.internshipType()
                            + " pour l'annee " + dto.academicYear() + "."
            );
        }

        applyFields(internship, dto, student, teacher, company, targetStatus);
        internship = internshipRepository.save(internship);
        return buildDetailDto(internship);
    }

    @Override
    @Transactional
    public InternshipDetailDto assignTeacher(Long internshipId, Long teacherId) {
        accessGuard.assertAdmin();
        Internship internship = internshipRepository.findWithDetailsById(internshipId)
                .orElseThrow(() -> new ResourceNotFoundException("Stage", internshipId));
        Teacher teacher = teacherRepository.findWithUserById(teacherId)
                .orElseThrow(() -> new ResourceNotFoundException("Enseignant", teacherId));

        internship.setTeacher(teacher);
        internship = internshipRepository.save(internship);
        return buildDetailDto(internship);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        accessGuard.assertAdmin();
        Internship internship = internshipRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Stage", id));
        if (internship.getStatus() != InternshipStatus.PLANNED && internship.getStatus() != InternshipStatus.CANCELLED) {
            throw new BusinessRuleException(
                    "Seuls les stages au statut PLANNED ou CANCELLED peuvent etre supprimes."
            );
        }
        internshipRepository.delete(internship);
    }

    private void validateDates(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null || !endDate.isAfter(startDate)) {
            throw new BusinessRuleException("La date de fin doit etre strictement posterieure a la date de debut.");
        }
    }

    private void validateCanComplete(Long internshipId) {
        long totalSteps = stepRepository.countByInternshipId(internshipId);
        if (totalSteps == 0) {
            throw new BusinessRuleException("Un stage ne peut pas etre cloture sans etape de progression.");
        }
        long validatedSteps = stepRepository.countByInternshipIdAndStatus(internshipId, StepStatus.VALIDATED);
        if (validatedSteps < totalSteps) {
            throw new BusinessRuleException(
                    "Impossible de cloturer le stage : toutes les etapes doivent etre validees ("
                            + validatedSteps + "/" + totalSteps + ")."
            );
        }
    }

    private Teacher resolveTeacher(Long teacherId) {
        if (teacherId == null) {
            return null;
        }
        return teacherRepository.findWithUserById(teacherId)
                .orElseThrow(() -> new ResourceNotFoundException("Enseignant", teacherId));
    }

    private void applyFields(Internship internship, InternshipRequestDto dto, Student student,
                             Teacher teacher, Company company, InternshipStatus status) {
        internship.setTitle(dto.title().trim());
        internship.setDescription(trimOrNull(dto.description()));
        internship.setAcademicYear(dto.academicYear().trim());
        internship.setInternshipType(dto.internshipType());
        internship.setStartDate(dto.startDate());
        internship.setEndDate(dto.endDate());
        internship.setStatus(status);
        internship.setCompanySupervisorName(trimOrNull(dto.companySupervisorName()));
        internship.setCompanySupervisorEmail(trimOrNull(dto.companySupervisorEmail()));
        internship.setStudent(student);
        internship.setTeacher(teacher);
        internship.setCompany(company);
    }

    private void createDefaultSteps(Internship internship) {
        long totalDays = Math.max(5, ChronoUnit.DAYS.between(internship.getStartDate(), internship.getEndDate()));
        for (int i = 0; i < DEFAULT_STEP_TITLES.size(); i++) {
            long offsetDays = (totalDays * (i + 1)) / DEFAULT_STEP_TITLES.size();
            LocalDate dueDate = internship.getStartDate().plusDays(offsetDays);
            if (dueDate.isAfter(internship.getEndDate())) {
                dueDate = internship.getEndDate();
            }
            InternshipStep step = new InternshipStep(
                    internship,
                    DEFAULT_STEP_TITLES.get(i),
                    DEFAULT_STEP_DESCRIPTIONS.get(i),
                    i + 1,
                    dueDate
            );
            stepRepository.save(step);
        }
    }

    private InternshipDetailDto buildDetailDto(Internship internship) {
        long totalSteps = stepRepository.countByInternshipId(internship.getId());
        long validatedSteps = stepRepository.countByInternshipIdAndStatus(internship.getId(), StepStatus.VALIDATED);
        int latestProgress = progressRepository.findFirstByInternshipIdOrderByDeclaredAtDesc(internship.getId())
                .map(Progress::getCompletionPercentage)
                .orElse(0);
        return internshipMapper.toDetailDto(internship, (int) totalSteps, (int) validatedSteps, latestProgress);
    }

    private String trimOrNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}

