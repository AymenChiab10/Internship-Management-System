package com.iit.internship.controller.api;

import com.iit.internship.dto.response.DashboardStatsDto;
import com.iit.internship.service.DashboardStatsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stats")
@Tag(name = "Statistiques", description = "Indicateurs globaux du tableau de bord administrateur")
public class StatsApiController {

    private final DashboardStatsService dashboardStatsService;

    public StatsApiController(DashboardStatsService dashboardStatsService) {
        this.dashboardStatsService = dashboardStatsService;
    }

    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Obtenir les statistiques globales des stages et du suivi (Admin)")
    public DashboardStatsDto getDashboardStats() {
        return dashboardStatsService.getDashboardStats();
    }
}

