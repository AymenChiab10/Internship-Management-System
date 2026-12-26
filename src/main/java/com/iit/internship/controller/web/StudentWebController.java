package com.iit.internship.controller.web;

import com.iit.internship.controller.web.form.StudentForm;
import com.iit.internship.dto.response.StudentResponseDto;
import com.iit.internship.exception.BusinessRuleException;
import com.iit.internship.exception.ConflictException;
import com.iit.internship.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/students")
public class StudentWebController {

    private final StudentService studentService;

    public StudentWebController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(defaultValue = "0") int page,
                       Model model) {
        model.addAttribute("studentsPage", studentService.search(keyword, PageRequest.of(Math.max(page, 0), 10)));
        model.addAttribute("keyword", keyword);
        model.addAttribute("activeMenu", "students");
        return "admin/students/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("studentForm", new StudentForm());
        model.addAttribute("editMode", false);
        model.addAttribute("activeMenu", "students");
        return "admin/students/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("studentForm") StudentForm form,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (form.getPassword() == null || form.getPassword().isBlank()) {
            bindingResult.rejectValue("password", "required", "Le mot de passe est obligatoire.");
        } else if (form.getPassword().length() < 6) {
            bindingResult.rejectValue("password", "min", "Le mot de passe doit contenir au moins 6 caracteres.");
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("editMode", false);
            model.addAttribute("activeMenu", "students");
            return "admin/students/form";
        }
        try {
            studentService.create(form.toRequestDto());
            redirectAttributes.addFlashAttribute("successMessage", "Etudiant cree avec succes.");
            return "redirect:/admin/students";
        } catch (ConflictException | BusinessRuleException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("editMode", false);
            model.addAttribute("activeMenu", "students");
            return "admin/students/form";
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        StudentResponseDto student = studentService.findById(id);
        model.addAttribute("studentForm", StudentForm.fromDto(student));
        model.addAttribute("studentId", id);
        model.addAttribute("editMode", true);
        model.addAttribute("activeMenu", "students");
        return "admin/students/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("studentForm") StudentForm form,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (form.getPassword() != null && !form.getPassword().isBlank() && form.getPassword().length() < 6) {
            bindingResult.rejectValue("password", "min", "Le mot de passe doit contenir au moins 6 caracteres.");
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("studentId", id);
            model.addAttribute("editMode", true);
            model.addAttribute("activeMenu", "students");
            return "admin/students/form";
        }
        try {
            studentService.update(id, form.toRequestDto());
            redirectAttributes.addFlashAttribute("successMessage", "Etudiant mis a jour avec succes.");
            return "redirect:/admin/students";
        } catch (ConflictException | BusinessRuleException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("studentId", id);
            model.addAttribute("editMode", true);
            model.addAttribute("activeMenu", "students");
            return "admin/students/form";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            studentService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Etudiant supprime avec succes.");
        } catch (ConflictException | BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/students";
    }
}

