package com.iit.internship.controller.web;

import com.iit.internship.service.InternshipService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/student")
public class StudentSpaceWebController {

    private final InternshipService internshipService;

    public StudentSpaceWebController(InternshipService internshipService) {
        this.internshipService = internshipService;
    }

    @GetMapping({"", "/", "/dashboard"})
    public String dashboard(Model model) {
        model.addAttribute("internships", internshipService.findForCurrentStudent());
        model.addAttribute("activeMenu", "student-dashboard");
        return "student/dashboard";
    }

    @GetMapping("/internships/{id}")
    public String myInternship(@PathVariable Long id, Model model) {
        model.addAttribute("internship", internshipService.findDetailById(id));
        model.addAttribute("currentRole", "ROLE_STUDENT");
        model.addAttribute("activeMenu", "student-dashboard");
        return "student/my-internship";
    }
}

