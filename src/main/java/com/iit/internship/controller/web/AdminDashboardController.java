package com.iit.internship.controller.web;

import com.iit.internship.service.DashboardStatsService;
import com.iit.internship.service.InternshipService;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AdminDashboardController {

    private final DashboardStatsService statsService;
    private final InternshipService internshipService;

    public AdminDashboardController(DashboardStatsService statsService,
                                    InternshipService internshipService) {
        this.statsService = statsService;
        this.internshipService = internshipService;
    }

    @GetMapping({"", "/", "/dashboard"})
    public String dashboard(Model model) {
        model.addAttribute("stats", statsService.getDashboardStats());
        model.addAttribute("recentInternships",
                internshipService.search(null, null, null, null, PageRequest.of(0, 5)).getContent());
        model.addAttribute("activeMenu", "dashboard");
        return "admin/dashboard";
    }
}

