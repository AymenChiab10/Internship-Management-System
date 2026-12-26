package com.iit.internship.dto.request;

import com.iit.internship.entity.enums.DeliverableType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record DeliverableRequestDto(
        @NotBlank(message = "Le titre du livrable est obligatoire.")
        @Size(max = 150, message = "Le titre ne doit pas depasser 150 caracteres.")
        String title,

        String description,

        @NotNull(message = "Le type de livrable est obligatoire.")
        DeliverableType type,

        @NotBlank(message = "L'URL de la ressource est obligatoire.")
        @Pattern(regexp = "^https?://.+$", message = "L'URL doit commencer par http:// ou https://.")
        @Size(max = 500, message = "L'URL ne doit pas depasser 500 caracteres.")
        String resourceUrl,

        Long stepId
) {
}

