package com.iit.internship.dto.request;

import com.iit.internship.entity.enums.ObservationType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ObservationRequestDto(
        @NotNull(message = "Le type d'observation est obligatoire.")
        ObservationType type,

        @NotBlank(message = "Le contenu de l'observation est obligatoire.")
        String content,

        Long stepId,

        Long meetingId
) {
}

