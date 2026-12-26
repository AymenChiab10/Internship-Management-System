package com.iit.internship.controller.api;

import com.iit.internship.dto.request.MeetingRequestDto;
import com.iit.internship.dto.response.MeetingResponseDto;
import com.iit.internship.service.MeetingService;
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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Reunions de suivi", description = "Planification et suivi des reunions d'encadrement")
public class MeetingApiController {

    private final MeetingService meetingService;

    public MeetingApiController(MeetingService meetingService) {
        this.meetingService = meetingService;
    }

    @GetMapping("/internships/{internshipId}/meetings")
    @Operation(summary = "Lister les reunions d'un stage")
    public List<MeetingResponseDto> findByInternship(@PathVariable Long internshipId) {
        return meetingService.findByInternship(internshipId);
    }

    @PostMapping("/internships/{internshipId}/meetings")
    @PreAuthorize("hasRole('TEACHER')")
    @Operation(summary = "Planifier une reunion (Enseignant affecte)")
    public ResponseEntity<MeetingResponseDto> create(@PathVariable Long internshipId,
                                                     @Valid @RequestBody MeetingRequestDto dto) {
        MeetingResponseDto created = meetingService.create(internshipId, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/meetings/{meetingId}")
    @PreAuthorize("hasRole('TEACHER')")
    @Operation(summary = "Mettre a jour une reunion ou son compte rendu (Enseignant affecte)")
    public MeetingResponseDto update(@PathVariable Long meetingId,
                                     @Valid @RequestBody MeetingRequestDto dto) {
        return meetingService.update(meetingId, dto);
    }

    @DeleteMapping("/meetings/{meetingId}")
    @PreAuthorize("hasRole('TEACHER')")
    @Operation(summary = "Supprimer une reunion (Enseignant affecte)")
    public ResponseEntity<Void> delete(@PathVariable Long meetingId) {
        meetingService.delete(meetingId);
        return ResponseEntity.noContent().build();
    }
}

