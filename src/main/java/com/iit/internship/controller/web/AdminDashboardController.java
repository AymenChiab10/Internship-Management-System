package com.iit.internship.controller.web;

import com.iit.internship.service.DashboardStatsService;
import com.iit.internship.service.InternshipService;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import com.iit.internship.repository.InternshipRepository;
import com.iit.internship.entity.enums.InternshipStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminDashboardController {

    private final DashboardStatsService statsService;
    private final InternshipService internshipService;
    private final InternshipRepository internshipRepository;

    public AdminDashboardController(DashboardStatsService statsService,
                                    InternshipService internshipService,
                                    InternshipRepository internshipRepository) {
        this.statsService = statsService;
        this.internshipService = internshipService;
        this.internshipRepository = internshipRepository;
    }

    @GetMapping({"", "/", "/dashboard"})
    public String dashboard(Model model) {
        model.addAttribute("stats", statsService.getDashboardStats());
        model.addAttribute("recentInternships",
                internshipService.search(null, null, null, null, PageRequest.of(0, 5)).getContent());
        model.addAttribute("activeMenu", "dashboard");
        model.addAttribute("academicYears", internshipService.findAcademicYears());
        model.addAttribute("upcomingEndDates", internshipRepository.findByEndDateBetweenOrderByEndDateAsc(
                LocalDate.now(), LocalDate.now().plusDays(14)));
        model.addAttribute("staleInternships", internshipRepository.findByUpdatedAtBeforeAndStatusInOrderByUpdatedAtAsc(
                LocalDateTime.now().minusDays(7), List.of(InternshipStatus.PLANNED, InternshipStatus.IN_PROGRESS))
                .stream().limit(5).toList());
        return "admin/dashboard";
    }
}

