package com.iit.internship.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TeacherRequestDto(
        @NotBlank(message = "Le matricule enseignant est obligatoire.")
        @Size(max = 30, message = "Le matricule ne doit pas depasser 30 caracteres.")
        String teacherCode,

        @NotBlank(message = "Le prenom est obligatoire.")
        @Size(max = 80, message = "Le prenom ne doit pas depasser 80 caracteres.")
        String firstName,

        @NotBlank(message = "Le nom est obligatoire.")
        @Size(max = 80, message = "Le nom ne doit pas depasser 80 caracteres.")
        String lastName,

        @NotBlank(message = "L'email est obligatoire.")
        @Email(message = "Format d'email invalide.")
        @Size(max = 150, message = "L'email ne doit pas depasser 150 caracteres.")
        String email,

        @Size(min = 6, max = 100, message = "Le mot de passe doit contenir au moins 6 caracteres.")
        String password,

        @Size(max = 30, message = "Le telephone ne doit pas depasser 30 caracteres.")
        String phone,

        @NotBlank(message = "Le departement est obligatoire.")
        @Size(max = 120, message = "Le departement ne doit pas depasser 120 caracteres.")
        String department,

        @Size(max = 120, message = "La specialite ne doit pas depasser 120 caracteres.")
        String specialty,

        Boolean enabled
) {
}

