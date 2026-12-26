package com.iit.internship.controller.web;

import com.iit.internship.service.InternshipService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/teacher")
public class TeacherSpaceWebController {

    private final InternshipService internshipService;

    public TeacherSpaceWebController(InternshipService internshipService) {
        this.internshipService = internshipService;
    }

    @GetMapping({"", "/", "/dashboard"})
    public String dashboard(Model model) {
        model.addAttribute("internships", internshipService.findForCurrentTeacher());
        model.addAttribute("activeMenu", "teacher-dashboard");
        return "teacher/dashboard";
    }

    @GetMapping("/internships/{id}")
    public String internshipTracking(@PathVariable Long id, Model model) {
        model.addAttribute("internship", internshipService.findDetailById(id));
        model.addAttribute("currentRole", "ROLE_TEACHER");
        model.addAttribute("activeMenu", "teacher-dashboard");
        return "teacher/internship-tracking";
    }
}

