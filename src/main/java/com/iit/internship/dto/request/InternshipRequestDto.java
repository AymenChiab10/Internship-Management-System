package com.iit.internship.dto.request;

import com.iit.internship.entity.enums.InternshipStatus;
import com.iit.internship.entity.enums.InternshipType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record InternshipRequestDto(
        @NotBlank(message = "Le titre du stage est obligatoire.")
        @Size(max = 200, message = "Le titre ne doit pas depasser 200 caracteres.")
        String title,

        String description,

        @NotBlank(message = "L'annee universitaire est obligatoire.")
        @Pattern(regexp = "^\\d{4}-\\d{4}$", message = "Format attendu : YYYY-YYYY (ex. 2026-2027).")
        String academicYear,

        @NotNull(message = "Le type de stage est obligatoire.")
        InternshipType internshipType,

        @NotNull(message = "La date de debut est obligatoire.")
        LocalDate startDate,

        @NotNull(message = "La date de fin est obligatoire.")
        LocalDate endDate,

        InternshipStatus status,

        @Size(max = 120, message = "Le nom de l'encadrant entreprise ne doit pas depasser 120 caracteres.")
        String companySupervisorName,

        @Email(message = "Format d'email invalide.")
        @Size(max = 150, message = "L'email ne doit pas depasser 150 caracteres.")
        String companySupervisorEmail,

        @NotNull(message = "L'etudiant est obligatoire.")
        Long studentId,

        Long teacherId,

        @NotNull(message = "L'entreprise d'accueil est obligatoire.")
        Long companyId
) {
}

