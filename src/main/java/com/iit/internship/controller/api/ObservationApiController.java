package com.iit.internship.controller.api;

import com.iit.internship.dto.request.ObservationRequestDto;
import com.iit.internship.dto.response.ObservationResponseDto;
import com.iit.internship.service.ObservationService;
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
@Tag(name = "Observations", description = "Observations, recommandations et alertes des enseignants encadrants")
public class ObservationApiController {

    private final ObservationService observationService;

    public ObservationApiController(ObservationService observationService) {
        this.observationService = observationService;
    }

    @GetMapping("/internships/{internshipId}/observations")
    @Operation(summary = "Lister les observations d'un stage")
    public List<ObservationResponseDto> findByInternship(@PathVariable Long internshipId) {
        return observationService.findByInternship(internshipId);
    }

    @PostMapping("/internships/{internshipId}/observations")
    @PreAuthorize("hasRole('TEACHER')")
    @Operation(summary = "Ajouter une observation ou recommandation (Enseignant affecte)")
    public ResponseEntity<ObservationResponseDto> create(@PathVariable Long internshipId,
                                                         @Valid @RequestBody ObservationRequestDto dto) {
        ObservationResponseDto created = observationService.create(internshipId, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @DeleteMapping("/observations/{observationId}")
    @PreAuthorize("hasRole('TEACHER')")
    @Operation(summary = "Supprimer une observation (Enseignant affecte)")
    public ResponseEntity<Void> delete(@PathVariable Long observationId) {
        observationService.delete(observationId);
        return ResponseEntity.noContent().build();
    }
}

