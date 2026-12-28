package com.iit.internship.controller.web;

import com.iit.internship.entity.Student;
import com.iit.internship.entity.Teacher;
import com.iit.internship.entity.enums.Role;
import com.iit.internship.repository.StudentRepository;
import com.iit.internship.repository.TeacherRepository;
import com.iit.internship.security.CustomUserDetails;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ProfileWebController {

    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;

    public ProfileWebController(StudentRepository studentRepository, TeacherRepository teacherRepository) {
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
    }

    @GetMapping("/profile")
    public String profile(Authentication authentication, Model model) {
        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
        String email = user.getUsername();
        String displayName = email;
        Student student = null;
        Teacher teacher = null;

        if (user.getRole() == Role.ROLE_STUDENT) {
            student = studentRepository.findByUserId(user.getUserId()).orElse(null);
            if (student != null) {
                displayName = student.getFullName();
            }
        } else if (user.getRole() == Role.ROLE_TEACHER) {
            teacher = teacherRepository.findByUserId(user.getUserId()).orElse(null);
            if (teacher != null) {
                displayName = teacher.getFullName();
            }
        } else {
            displayName = "Administrateur";
        }

        model.addAttribute("activeMenu", "profile");
        model.addAttribute("displayName", displayName);
        model.addAttribute("initials", initials(displayName));
        model.addAttribute("email", email);
        model.addAttribute("roleLabel", roleLabel(user.getRole()));
        model.addAttribute("profileEnabled", user.isEnabled());
        model.addAttribute("studentProfile", student);
        model.addAttribute("teacherProfile", teacher);
        return "profile";
    }

    private String roleLabel(Role role) {
        return switch (role) {
            case ROLE_ADMIN -> "Administrateur pédagogique";
            case ROLE_TEACHER -> "Enseignant encadrant";
            case ROLE_STUDENT -> "Étudiant stagiaire";
        };
    }

    private String initials(String name) {
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, 1).toUpperCase();
        }
        return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase();
    }
}
