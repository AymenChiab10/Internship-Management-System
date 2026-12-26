package com.iit.internship.controller.web;

import com.iit.internship.controller.web.form.CompanyForm;
import com.iit.internship.dto.response.CompanyResponseDto;
import com.iit.internship.exception.BusinessRuleException;
import com.iit.internship.exception.ConflictException;
import com.iit.internship.service.CompanyService;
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
@RequestMapping("/admin/companies")
public class CompanyWebController {

    private final CompanyService companyService;

    public CompanyWebController(CompanyService companyService) {
        this.companyService = companyService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(defaultValue = "0") int page,
                       Model model) {
        model.addAttribute("companiesPage", companyService.search(keyword, PageRequest.of(Math.max(page, 0), 10)));
        model.addAttribute("keyword", keyword);
        model.addAttribute("activeMenu", "companies");
        return "admin/companies/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("companyForm", new CompanyForm());
        model.addAttribute("editMode", false);
        model.addAttribute("activeMenu", "companies");
        return "admin/companies/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("companyForm") CompanyForm form,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("editMode", false);
            model.addAttribute("activeMenu", "companies");
            return "admin/companies/form";
        }
        try {
            companyService.create(form.toRequestDto());
            redirectAttributes.addFlashAttribute("successMessage", "Entreprise creee avec succes.");
            return "redirect:/admin/companies";
        } catch (ConflictException | BusinessRuleException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("editMode", false);
            model.addAttribute("activeMenu", "companies");
            return "admin/companies/form";
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        CompanyResponseDto company = companyService.findById(id);
        model.addAttribute("companyForm", CompanyForm.fromDto(company));
        model.addAttribute("companyId", id);
        model.addAttribute("editMode", true);
        model.addAttribute("activeMenu", "companies");
        return "admin/companies/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("companyForm") CompanyForm form,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("companyId", id);
            model.addAttribute("editMode", true);
            model.addAttribute("activeMenu", "companies");
            return "admin/companies/form";
        }
        try {
            companyService.update(id, form.toRequestDto());
            redirectAttributes.addFlashAttribute("successMessage", "Entreprise mise a jour avec succes.");
            return "redirect:/admin/companies";
        } catch (ConflictException | BusinessRuleException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("companyId", id);
            model.addAttribute("editMode", true);
            model.addAttribute("activeMenu", "companies");
            return "admin/companies/form";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            companyService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Entreprise supprimee avec succes.");
        } catch (ConflictException | BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/companies";
    }
}

