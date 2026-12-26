package com.iit.internship.controller.api;

import com.iit.internship.dto.request.ProgressRequestDto;
import com.iit.internship.dto.response.ProgressResponseDto;
import com.iit.internship.service.ProgressService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Avancements", description = "Declarations periodiques d'avancement par l'etudiant")
public class ProgressApiController {

    private final ProgressService progressService;

    public ProgressApiController(ProgressService progressService) {
        this.progressService = progressService;
    }

    @GetMapping("/internships/{internshipId}/progress")
    @Operation(summary = "Lister les declarations d'avancement d'un stage")
    public List<ProgressResponseDto> findByInternship(@PathVariable Long internshipId) {
        return progressService.findByInternship(internshipId);
    }

    @PostMapping("/internships/{internshipId}/progress")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Declarer un avancement (Etudiant proprietaire)")
    public ResponseEntity<ProgressResponseDto> create(@PathVariable Long internshipId,
                                                      @Valid @RequestBody ProgressRequestDto dto) {
        ProgressResponseDto created = progressService.create(internshipId, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @DeleteMapping("/progress/{progressId}")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Supprimer une declaration d'avancement (Etudiant proprietaire)")
    public ResponseEntity<Void> delete(@PathVariable Long progressId) {
        progressService.delete(progressId);
        return ResponseEntity.noContent().build();
    }
}

