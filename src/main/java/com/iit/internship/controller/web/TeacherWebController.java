package com.iit.internship.controller.web;

import com.iit.internship.controller.web.form.TeacherForm;
import com.iit.internship.dto.response.TeacherResponseDto;
import com.iit.internship.exception.BusinessRuleException;
import com.iit.internship.exception.ConflictException;
import com.iit.internship.service.TeacherService;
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
@RequestMapping("/admin/teachers")
public class TeacherWebController {

    private final TeacherService teacherService;

    public TeacherWebController(TeacherService teacherService) {
        this.teacherService = teacherService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(defaultValue = "0") int page,
                       Model model) {
        model.addAttribute("teachersPage", teacherService.search(keyword, PageRequest.of(Math.max(page, 0), 10)));
        model.addAttribute("keyword", keyword);
        model.addAttribute("activeMenu", "teachers");
        return "admin/teachers/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("teacherForm", new TeacherForm());
        model.addAttribute("editMode", false);
        model.addAttribute("activeMenu", "teachers");
        return "admin/teachers/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("teacherForm") TeacherForm form,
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
            model.addAttribute("activeMenu", "teachers");
            return "admin/teachers/form";
        }
        try {
            teacherService.create(form.toRequestDto());
            redirectAttributes.addFlashAttribute("successMessage", "Enseignant cree avec succes.");
            return "redirect:/admin/teachers";
        } catch (ConflictException | BusinessRuleException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("editMode", false);
            model.addAttribute("activeMenu", "teachers");
            return "admin/teachers/form";
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        TeacherResponseDto teacher = teacherService.findById(id);
        model.addAttribute("teacherForm", TeacherForm.fromDto(teacher));
        model.addAttribute("teacherId", id);
        model.addAttribute("editMode", true);
        model.addAttribute("activeMenu", "teachers");
        return "admin/teachers/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("teacherForm") TeacherForm form,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (form.getPassword() != null && !form.getPassword().isBlank() && form.getPassword().length() < 6) {
            bindingResult.rejectValue("password", "min", "Le mot de passe doit contenir au moins 6 caracteres.");
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("teacherId", id);
            model.addAttribute("editMode", true);
            model.addAttribute("activeMenu", "teachers");
            return "admin/teachers/form";
        }
        try {
            teacherService.update(id, form.toRequestDto());
            redirectAttributes.addFlashAttribute("successMessage", "Enseignant mis a jour avec succes.");
            return "redirect:/admin/teachers";
        } catch (ConflictException | BusinessRuleException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("teacherId", id);
            model.addAttribute("editMode", true);
            model.addAttribute("activeMenu", "teachers");
            return "admin/teachers/form";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            teacherService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Enseignant supprime avec succes.");
        } catch (ConflictException | BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/teachers";
    }
}

