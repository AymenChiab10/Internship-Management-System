package com.iit.internship.dto.request;

import jakarta.validation.constraints.NotNull;

public record AssignTeacherRequestDto(
        @NotNull(message = "L'identifiant de l'enseignant est obligatoire.")
        Long teacherId
) {
}

