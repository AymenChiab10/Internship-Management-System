package com.iit.internship.dto.request;

import com.iit.internship.entity.enums.StepStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record StepValidationRequestDto(
        @NotNull(message = "Le statut de validation est obligatoire.")
        StepStatus status,

        @Size(max = 500, message = "Le commentaire ne doit pas depasser 500 caracteres.")
        String validationComment
) {
}

