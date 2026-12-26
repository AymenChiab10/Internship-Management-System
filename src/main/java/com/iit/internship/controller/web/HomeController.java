package com.iit.internship.controller.web;

import com.iit.internship.entity.enums.Role;
import com.iit.internship.security.CustomUserDetails;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails user) {
            Role role = user.getRole();
            return switch (role) {
                case ROLE_ADMIN -> "redirect:/admin/dashboard";
                case ROLE_TEACHER -> "redirect:/teacher/dashboard";
                case ROLE_STUDENT -> "redirect:/student/dashboard";
            };
        }
        return "redirect:/login";
    }

    @GetMapping("/error/403")
    public String error403() {
        return "error/403";
    }

    @GetMapping("/error/404")
    public String error404() {
        return "error/404";
    }

    @GetMapping("/error/500")
    public String error500() {
        return "error/500";
    }
}

