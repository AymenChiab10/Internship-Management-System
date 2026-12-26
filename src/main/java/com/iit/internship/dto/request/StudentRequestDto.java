package com.iit.internship.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record StudentRequestDto(
        @NotBlank(message = "Le matricule etudiant est obligatoire.")
        @Size(max = 30, message = "Le matricule ne doit pas depasser 30 caracteres.")
        String studentCode,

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

        @NotBlank(message = "La filiere est obligatoire.")
        @Size(max = 120, message = "La filiere ne doit pas depasser 120 caracteres.")
        String program,

        @NotBlank(message = "Le niveau academique est obligatoire.")
        @Size(max = 50, message = "Le niveau ne doit pas depasser 50 caracteres.")
        String academicLevel,

        Boolean enabled
) {
}

