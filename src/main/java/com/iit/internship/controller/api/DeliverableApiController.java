package com.iit.internship.controller.api;

import com.iit.internship.dto.request.DeliverableRequestDto;
import com.iit.internship.dto.response.DeliverableResponseDto;
import com.iit.internship.service.DeliverableService;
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
@Tag(name = "Livrables", description = "Depot et consultation des livrables et liens de realisations")
public class DeliverableApiController {

    private final DeliverableService deliverableService;

    public DeliverableApiController(DeliverableService deliverableService) {
        this.deliverableService = deliverableService;
    }

    @GetMapping("/internships/{internshipId}/deliverables")
    @Operation(summary = "Lister les livrables d'un stage")
    public List<DeliverableResponseDto> findByInternship(@PathVariable Long internshipId) {
        return deliverableService.findByInternship(internshipId);
    }

    @PostMapping("/internships/{internshipId}/deliverables")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Deposer un livrable (Etudiant proprietaire)")
    public ResponseEntity<DeliverableResponseDto> create(@PathVariable Long internshipId,
                                                         @Valid @RequestBody DeliverableRequestDto dto) {
        DeliverableResponseDto created = deliverableService.create(internshipId, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @DeleteMapping("/deliverables/{deliverableId}")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Supprimer un livrable (Etudiant proprietaire)")
    public ResponseEntity<Void> delete(@PathVariable Long deliverableId) {
        deliverableService.delete(deliverableId);
        return ResponseEntity.noContent().build();
    }
}

