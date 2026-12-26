package com.iit.internship.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CompanyRequestDto(
        @NotBlank(message = "Le nom de l'entreprise est obligatoire.")
        @Size(max = 150, message = "Le nom ne doit pas depasser 150 caracteres.")
        String name,

        @NotBlank(message = "Le secteur d'activite est obligatoire.")
        @Size(max = 120, message = "Le secteur ne doit pas depasser 120 caracteres.")
        String sector,

        @Size(max = 255, message = "L'adresse ne doit pas depasser 255 caracteres.")
        String address,

        @NotBlank(message = "La ville est obligatoire.")
        @Size(max = 100, message = "La ville ne doit pas depasser 100 caracteres.")
        String city,

        @Size(max = 100, message = "Le pays ne doit pas depasser 100 caracteres.")
        String country,

        @Pattern(regexp = "^$|^https?://.+$", message = "Le site web doit commencer par http:// ou https://.")
        @Size(max = 255, message = "L'URL du site web ne doit pas depasser 255 caracteres.")
        String website,

        @NotBlank(message = "Le nom du contact est obligatoire.")
        @Size(max = 120, message = "Le nom du contact ne doit pas depasser 120 caracteres.")
        String contactName,

        @NotBlank(message = "L'email du contact est obligatoire.")
        @Email(message = "Format d'email de contact invalide.")
        @Size(max = 150, message = "L'email du contact ne doit pas depasser 150 caracteres.")
        String contactEmail,

        @Size(max = 30, message = "Le telephone ne doit pas depasser 30 caracteres.")
        String contactPhone
) {
}

