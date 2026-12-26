package com.iit.internship.controller.api;

import com.iit.internship.dto.request.AssignTeacherRequestDto;
import com.iit.internship.dto.request.InternshipRequestDto;
import com.iit.internship.dto.response.InternshipDetailDto;
import com.iit.internship.dto.response.InternshipSummaryDto;
import com.iit.internship.entity.enums.InternshipStatus;
import com.iit.internship.entity.enums.InternshipType;
import com.iit.internship.service.InternshipService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/internships")
@Tag(name = "Stages", description = "Consultation et gestion REST des stages et affectations")
public class InternshipApiController {

    private final InternshipService internshipService;

    public InternshipApiController(InternshipService internshipService) {
        this.internshipService = internshipService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Rechercher les stages avec filtres et pagination (Admin)")
    public Page<InternshipSummaryDto> search(
            @RequestParam(required = false) InternshipStatus status,
            @RequestParam(required = false) InternshipType type,
            @RequestParam(required = false) String academicYear,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        int safeSize = Math.min(Math.max(size, 1), 100);
        Pageable pageable = PageRequest.of(Math.max(page, 0), safeSize);
        return internshipService.search(status, type, academicYear, keyword, pageable);
    }

    @GetMapping("/teacher/mine")
    @PreAuthorize("hasRole('TEACHER')")
    @Operation(summary = "Lister les stages affectes a l'enseignant connecte")
    public List<InternshipSummaryDto> findForTeacher() {
        return internshipService.findForCurrentTeacher();
    }

    @GetMapping("/student/mine")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Lister les stages de l'etudiant connecte")
    public List<InternshipSummaryDto> findForStudent() {
        return internshipService.findForCurrentStudent();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter le detail d'un stage (controle d'acces par affectation)")
    public InternshipDetailDto findById(@PathVariable Long id) {
        return internshipService.findDetailById(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Creer un stage et generer les 5 etapes standard (Admin)")
    public ResponseEntity<InternshipDetailDto> create(@Valid @RequestBody InternshipRequestDto dto) {
        InternshipDetailDto created = internshipService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Mettre a jour un stage (Admin)")
    public InternshipDetailDto update(@PathVariable Long id, @Valid @RequestBody InternshipRequestDto dto) {
        return internshipService.update(id, dto);
    }

    @PatchMapping("/{id}/teacher")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Affecter ou reaffecter un enseignant encadrant (Admin)")
    public InternshipDetailDto assignTeacher(@PathVariable Long id,
                                             @Valid @RequestBody AssignTeacherRequestDto dto) {
        return internshipService.assignTeacher(id, dto.teacherId());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Supprimer un stage PLANNED ou CANCELLED (Admin)")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        internshipService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

