package com.iit.internship.controller.api;

import com.iit.internship.dto.request.StepCreateRequestDto;
import com.iit.internship.dto.request.StepValidationRequestDto;
import com.iit.internship.dto.response.StepResponseDto;
import com.iit.internship.service.InternshipStepService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Etapes de progression", description = "Suivi, soumission et validation des etapes de stage")
public class StepApiController {

    private final InternshipStepService stepService;

    public StepApiController(InternshipStepService stepService) {
        this.stepService = stepService;
    }

    @GetMapping("/internships/{internshipId}/steps")
    @Operation(summary = "Lister les etapes d'un stage par ordre croissant")
    public List<StepResponseDto> findByInternship(@PathVariable Long internshipId) {
        return stepService.findByInternship(internshipId);
    }

    @PostMapping("/internships/{internshipId}/steps")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    @Operation(summary = "Ajouter une etape de progression (Admin ou enseignant affecte)")
    public ResponseEntity<StepResponseDto> create(@PathVariable Long internshipId,
                                                  @Valid @RequestBody StepCreateRequestDto dto) {
        StepResponseDto created = stepService.create(internshipId, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PatchMapping("/steps/{stepId}/submit")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Soumettre une etape pour validation (Etudiant proprietaire)")
    public StepResponseDto submitByStudent(@PathVariable Long stepId) {
        return stepService.submitByStudent(stepId);
    }

    @PatchMapping("/steps/{stepId}/validate")
    @PreAuthorize("hasRole('TEACHER')")
    @Operation(summary = "Valider ou demander une revision d'une etape (Enseignant affecte)")
    public StepResponseDto validateByTeacher(@PathVariable Long stepId,
                                             @Valid @RequestBody StepValidationRequestDto dto) {
        return stepService.validateByTeacher(stepId, dto);
    }

    @DeleteMapping("/steps/{stepId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    @Operation(summary = "Supprimer une etape (Admin ou enseignant affecte)")
    public ResponseEntity<Void> delete(@PathVariable Long stepId) {
        stepService.delete(stepId);
        return ResponseEntity.noContent().build();
    }
}

