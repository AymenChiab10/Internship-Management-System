package com.iit.internship.service.impl;

import com.iit.internship.dto.request.CompanyRequestDto;
import com.iit.internship.dto.response.CompanyResponseDto;
import com.iit.internship.entity.Company;
import com.iit.internship.exception.ConflictException;
import com.iit.internship.exception.ResourceNotFoundException;
import com.iit.internship.mapper.CompanyMapper;
import com.iit.internship.repository.CompanyRepository;
import com.iit.internship.repository.InternshipRepository;
import com.iit.internship.service.CompanyService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CompanyServiceImpl implements CompanyService {

    private final CompanyRepository companyRepository;
    private final InternshipRepository internshipRepository;
    private final CompanyMapper companyMapper;

    public CompanyServiceImpl(CompanyRepository companyRepository,
                              InternshipRepository internshipRepository,
                              CompanyMapper companyMapper) {
        this.companyRepository = companyRepository;
        this.internshipRepository = internshipRepository;
        this.companyMapper = companyMapper;
    }

    @Override
    public Page<CompanyResponseDto> search(String keyword, Pageable pageable) {
        return companyRepository.search(keyword, pageable).map(companyMapper::toDto);
    }

    @Override
    public List<CompanyResponseDto> findAll() {
        return companyRepository.findAllByOrderByNameAsc()
                .stream()
                .map(companyMapper::toDto)
                .toList();
    }

    @Override
    public CompanyResponseDto findById(Long id) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Entreprise", id));
        return companyMapper.toDto(company);
    }

    @Override
    @Transactional
    public CompanyResponseDto create(CompanyRequestDto dto) {
        String normalizedName = dto.name().trim();
        if (companyRepository.existsByNameIgnoreCase(normalizedName)) {
            throw new ConflictException("Une entreprise existe deja avec le nom : " + normalizedName);
        }
        Company company = new Company();
        companyMapper.updateEntity(company, dto);
        return companyMapper.toDto(companyRepository.save(company));
    }

    @Override
    @Transactional
    public CompanyResponseDto update(Long id, CompanyRequestDto dto) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Entreprise", id));
        if (companyRepository.existsByNameIgnoreCaseAndIdNot(dto.name().trim(), id)) {
            throw new ConflictException("Une autre entreprise porte deja le nom : " + dto.name().trim());
        }
        companyMapper.updateEntity(company, dto);
        return companyMapper.toDto(companyRepository.save(company));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Entreprise", id));
        if (internshipRepository.existsByCompanyId(id)) {
            throw new ConflictException("Impossible de supprimer cette entreprise car elle est referencee par au moins un stage.");
        }
        companyRepository.delete(company);
    }
}

