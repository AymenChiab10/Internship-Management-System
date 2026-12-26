package com.iit.internship.controller.web.form;

import com.iit.internship.dto.request.CompanyRequestDto;
import com.iit.internship.dto.response.CompanyResponseDto;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class CompanyForm {

    @NotBlank(message = "Le nom de l'entreprise est obligatoire.")
    @Size(max = 150)
    private String name;

    @NotBlank(message = "Le secteur d'activite est obligatoire.")
    @Size(max = 120)
    private String sector;

    @Size(max = 255)
    private String address;

    @NotBlank(message = "La ville est obligatoire.")
    @Size(max = 100)
    private String city;

    @Size(max = 100)
    private String country = "Tunisie";

    @Pattern(regexp = "^$|^https?://.+$", message = "Le site web doit commencer par http:// ou https://.")
    @Size(max = 255)
    private String website;

    @NotBlank(message = "Le nom du contact est obligatoire.")
    @Size(max = 120)
    private String contactName;

    @NotBlank(message = "L'email du contact est obligatoire.")
    @Email(message = "Format d'email invalide.")
    @Size(max = 150)
    private String contactEmail;

    @Size(max = 30)
    private String contactPhone;

    public static CompanyForm fromDto(CompanyResponseDto dto) {
        CompanyForm form = new CompanyForm();
        form.setName(dto.name());
        form.setSector(dto.sector());
        form.setAddress(dto.address());
        form.setCity(dto.city());
        form.setCountry(dto.country());
        form.setWebsite(dto.website());
        form.setContactName(dto.contactName());
        form.setContactEmail(dto.contactEmail());
        form.setContactPhone(dto.contactPhone());
        return form;
    }

    public CompanyRequestDto toRequestDto() {
        return new CompanyRequestDto(name, sector, address, city, country, website, contactName, contactEmail, contactPhone);
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSector() { return sector; }
    public void setSector(String sector) { this.sector = sector; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
    public String getWebsite() { return website; }
    public void setWebsite(String website) { this.website = website; }
    public String getContactName() { return contactName; }
    public void setContactName(String contactName) { this.contactName = contactName; }
    public String getContactEmail() { return contactEmail; }
    public void setContactEmail(String contactEmail) { this.contactEmail = contactEmail; }
    public String getContactPhone() { return contactPhone; }
    public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }
}

