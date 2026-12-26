package com.iit.internship.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record StepCreateRequestDto(
        @NotBlank(message = "Le titre de l'etape est obligatoire.")
        @Size(max = 150, message = "Le titre ne doit pas depasser 150 caracteres.")
        String title,

        String description,

        @NotNull(message = "L'ordre de l'etape est obligatoire.")
        @Min(value = 1, message = "L'ordre doit etre superieur ou egal a 1.")
        Integer orderIndex,

        LocalDate dueDate
) {
}

