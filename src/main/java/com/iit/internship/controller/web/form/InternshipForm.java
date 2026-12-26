package com.iit.internship.controller.web.form;

import com.iit.internship.dto.request.InternshipRequestDto;
import com.iit.internship.dto.response.InternshipDetailDto;
import com.iit.internship.entity.enums.InternshipStatus;
import com.iit.internship.entity.enums.InternshipType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public class InternshipForm {

    @NotBlank(message = "Le titre du stage est obligatoire.")
    @Size(max = 200)
    private String title;

    private String description;

    @NotBlank(message = "L'annee universitaire est obligatoire.")
    @Pattern(regexp = "^\\d{4}-\\d{4}$", message = "Format attendu : YYYY-YYYY (ex. 2026-2027).")
    private String academicYear = "2026-2027";

    @NotNull(message = "Le type de stage est obligatoire.")
    private InternshipType internshipType = InternshipType.PFE;

    @NotNull(message = "La date de debut est obligatoire.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;

    @NotNull(message = "La date de fin est obligatoire.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate endDate;

    private InternshipStatus status = InternshipStatus.PLANNED;

    @Size(max = 120)
    private String companySupervisorName;

    @Email(message = "Format d'email invalide.")
    @Size(max = 150)
    private String companySupervisorEmail;

    @NotNull(message = "L'etudiant est obligatoire.")
    private Long studentId;

    private Long teacherId;

    @NotNull(message = "L'entreprise d'accueil est obligatoire.")
    private Long companyId;

    public static InternshipForm fromDto(InternshipDetailDto dto) {
        InternshipForm form = new InternshipForm();
        form.setTitle(dto.title());
        form.setDescription(dto.description());
        form.setAcademicYear(dto.academicYear());
        form.setInternshipType(dto.internshipType());
        form.setStartDate(dto.startDate());
        form.setEndDate(dto.endDate());
        form.setStatus(dto.status());
        form.setCompanySupervisorName(dto.companySupervisorName());
        form.setCompanySupervisorEmail(dto.companySupervisorEmail());
        form.setStudentId(dto.studentId());
        form.setTeacherId(dto.teacherId());
        form.setCompanyId(dto.companyId());
        return form;
    }

    public InternshipRequestDto toRequestDto() {
        return new InternshipRequestDto(
                title, description, academicYear, internshipType, startDate, endDate, status,
                companySupervisorName, companySupervisorEmail, studentId, teacherId, companyId
        );
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getAcademicYear() { return academicYear; }
    public void setAcademicYear(String academicYear) { this.academicYear = academicYear; }
    public InternshipType getInternshipType() { return internshipType; }
    public void setInternshipType(InternshipType internshipType) { this.internshipType = internshipType; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public InternshipStatus getStatus() { return status; }
    public void setStatus(InternshipStatus status) { this.status = status; }
    public String getCompanySupervisorName() { return companySupervisorName; }
    public void setCompanySupervisorName(String companySupervisorName) { this.companySupervisorName = companySupervisorName; }
    public String getCompanySupervisorEmail() { return companySupervisorEmail; }
    public void setCompanySupervisorEmail(String companySupervisorEmail) { this.companySupervisorEmail = companySupervisorEmail; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public Long getTeacherId() { return teacherId; }
    public void setTeacherId(Long teacherId) { this.teacherId = teacherId; }
    public Long getCompanyId() { return companyId; }
    public void setCompanyId(Long companyId) { this.companyId = companyId; }
}

