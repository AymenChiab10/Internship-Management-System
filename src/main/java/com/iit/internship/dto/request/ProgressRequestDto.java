package com.iit.internship.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProgressRequestDto(
        @NotBlank(message = "Le titre de l'avancement est obligatoire.")
        @Size(max = 150, message = "Le titre ne doit pas depasser 150 caracteres.")
        String title,

        @NotBlank(message = "La description de l'avancement est obligatoire.")
        String description,

        @NotNull(message = "Le pourcentage d'avancement est obligatoire.")
        @Min(value = 0, message = "Le pourcentage doit etre compris entre 0 et 100.")
        @Max(value = 100, message = "Le pourcentage doit etre compris entre 0 et 100.")
        Integer completionPercentage,

        Long stepId
) {
}

