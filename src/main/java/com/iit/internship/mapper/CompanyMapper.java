package com.iit.internship.mapper;

import com.iit.internship.dto.request.CompanyRequestDto;
import com.iit.internship.dto.response.CompanyResponseDto;
import com.iit.internship.entity.Company;
import org.springframework.stereotype.Component;

@Component
public class CompanyMapper {

    public CompanyResponseDto toDto(Company company) {
        return new CompanyResponseDto(
                company.getId(),
                company.getName(),
                company.getSector(),
                company.getAddress(),
                company.getCity(),
                company.getCountry(),
                company.getWebsite(),
                company.getContactName(),
                company.getContactEmail(),
                company.getContactPhone()
        );
    }

    public void updateEntity(Company company, CompanyRequestDto dto) {
        company.setName(dto.name().trim());
        company.setSector(dto.sector().trim());
        company.setAddress(trimOrNull(dto.address()));
        company.setCity(dto.city().trim());
        company.setCountry(dto.country() == null || dto.country().isBlank() ? "Tunisie" : dto.country().trim());
        company.setWebsite(trimOrNull(dto.website()));
        company.setContactName(dto.contactName().trim());
        company.setContactEmail(dto.contactEmail().trim());
        company.setContactPhone(trimOrNull(dto.contactPhone()));
    }

    private String trimOrNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}

