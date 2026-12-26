package com.iit.internship.dto.request;

import com.iit.internship.entity.enums.MeetingMode;
import com.iit.internship.entity.enums.MeetingStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record MeetingRequestDto(
        @NotBlank(message = "Le titre de la reunion est obligatoire.")
        @Size(max = 150, message = "Le titre ne doit pas depasser 150 caracteres.")
        String title,

        @NotNull(message = "La date et l'heure sont obligatoires.")
        LocalDateTime scheduledAt,

        @NotNull(message = "La duree est obligatoire.")
        @Min(value = 15, message = "La duree minimale est de 15 minutes.")
        @Max(value = 240, message = "La duree maximale est de 240 minutes.")
        Integer durationMinutes,

        @NotNull(message = "Le mode de reunion est obligatoire.")
        MeetingMode mode,

        @Size(max = 255, message = "Le lieu ou lien ne doit pas depasser 255 caracteres.")
        String locationOrLink,

        String agenda,

        String summary,

        MeetingStatus status
) {
}

