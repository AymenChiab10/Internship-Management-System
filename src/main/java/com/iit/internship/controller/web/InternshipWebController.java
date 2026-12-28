package com.iit.internship.controller.web;

import com.iit.internship.controller.web.form.InternshipForm;
import com.iit.internship.dto.response.InternshipDetailDto;
import com.iit.internship.entity.enums.InternshipStatus;
import com.iit.internship.entity.enums.InternshipType;
import com.iit.internship.exception.BusinessRuleException;
import com.iit.internship.exception.ConflictException;
import com.iit.internship.service.CompanyService;
import com.iit.internship.service.InternshipService;
import com.iit.internship.service.StudentService;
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
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

@Controller
@RequestMapping("/admin/internships")
public class InternshipWebController {

    private final InternshipService internshipService;
    private final StudentService studentService;
    private final TeacherService teacherService;
    private final CompanyService companyService;

    public InternshipWebController(InternshipService internshipService,
                                   StudentService studentService,
                                   TeacherService teacherService,
                                   CompanyService companyService) {
        this.internshipService = internshipService;
        this.studentService = studentService;
        this.teacherService = teacherService;
        this.companyService = companyService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) InternshipStatus status,
                       @RequestParam(required = false) InternshipType type,
                       @RequestParam(required = false) String academicYear,
                       @RequestParam(required = false) String keyword,
                       @RequestParam(defaultValue = "0") int page,
                       Model model) {
        model.addAttribute("internshipsPage", internshipService.search(
                status, type, academicYear, keyword, PageRequest.of(Math.max(page, 0), 10)
        ));
        model.addAttribute("statuses", InternshipStatus.values());
        model.addAttribute("types", InternshipType.values());
        model.addAttribute("academicYears", internshipService.findAcademicYears());
        model.addAttribute("selectedStatus", status);
        model.addAttribute("selectedType", type);
        model.addAttribute("selectedYear", academicYear);
        model.addAttribute("keyword", keyword);
        model.addAttribute("activeMenu", "internships");
        return "admin/internships/list";
    }

    @GetMapping(value = "/export", produces = "text/csv;charset=UTF-8")
    public ResponseEntity<String> export(@RequestParam(required = false) InternshipStatus status,
                                         @RequestParam(required = false) InternshipType type,
                                         @RequestParam(required = false) String academicYear,
                                         @RequestParam(required = false) String keyword) {
        var rows = internshipService.search(status, type, academicYear, keyword, PageRequest.of(0, 10000)).getContent();
        StringBuilder csv = new StringBuilder("\uFEFFTitre;Étudiant;Entreprise;Encadrant;Type;Année;Début;Fin;Statut\n");
        for (var row : rows) {
            csv.append(csvCell(row.title())).append(';')
                    .append(csvCell(row.studentFullName())).append(';')
                    .append(csvCell(row.companyName())).append(';')
                    .append(csvCell(row.teacherFullName())).append(';')
                    .append(csvCell(row.internshipType())).append(';')
                    .append(csvCell(row.academicYear())).append(';')
                    .append(csvCell(row.startDate())).append(';')
                    .append(csvCell(row.endDate())).append(';')
                    .append(csvCell(row.status())).append('\n');
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=stages.csv")
                .contentType(MediaType.parseMediaType("text/csv;charset=UTF-8"))
                .body(csv.toString());
    }

    private String csvCell(Object value) {
        String text = value == null ? "" : value.toString();
        return "\"" + text.replace("\"", "\"\"") + "\"";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("internshipForm", new InternshipForm());
        populateReferenceLists(model);
        model.addAttribute("editMode", false);
        model.addAttribute("activeMenu", "internships");
        return "admin/internships/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("internshipForm") InternshipForm form,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            populateReferenceLists(model);
            model.addAttribute("editMode", false);
            model.addAttribute("activeMenu", "internships");
            return "admin/internships/form";
        }
        try {
            InternshipDetailDto created = internshipService.create(form.toRequestDto());
            redirectAttributes.addFlashAttribute("successMessage",
                    "Stage cree avec succes (5 etapes de progression generees).");
            return "redirect:/admin/internships/" + created.id();
        } catch (ConflictException | BusinessRuleException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            populateReferenceLists(model);
            model.addAttribute("editMode", false);
            model.addAttribute("activeMenu", "internships");
            return "admin/internships/form";
        }
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("internship", internshipService.findDetailById(id));
        model.addAttribute("teachers", teacherService.findAll());
        model.addAttribute("currentRole", "ROLE_ADMIN");
        model.addAttribute("activeMenu", "internships");
        return "admin/internships/detail";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        InternshipDetailDto detail = internshipService.findDetailById(id);
        model.addAttribute("internshipForm", InternshipForm.fromDto(detail));
        model.addAttribute("internshipId", id);
        populateReferenceLists(model);
        model.addAttribute("editMode", true);
        model.addAttribute("activeMenu", "internships");
        return "admin/internships/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("internshipForm") InternshipForm form,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("internshipId", id);
            populateReferenceLists(model);
            model.addAttribute("editMode", true);
            model.addAttribute("activeMenu", "internships");
            return "admin/internships/form";
        }
        try {
            internshipService.update(id, form.toRequestDto());
            redirectAttributes.addFlashAttribute("successMessage", "Stage mis a jour avec succes.");
            return "redirect:/admin/internships/" + id;
        } catch (ConflictException | BusinessRuleException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("internshipId", id);
            populateReferenceLists(model);
            model.addAttribute("editMode", true);
            model.addAttribute("activeMenu", "internships");
            return "admin/internships/form";
        }
    }

    @PostMapping("/{id}/assign-teacher")
    public String assignTeacher(@PathVariable Long id,
                                @RequestParam Long teacherId,
                                RedirectAttributes redirectAttributes) {
        try {
            internshipService.assignTeacher(id, teacherId);
            redirectAttributes.addFlashAttribute("successMessage", "Enseignant encadrant affecte avec succes.");
        } catch (BusinessRuleException | ConflictException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/internships/" + id;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            internshipService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Stage supprime avec succes.");
        } catch (BusinessRuleException | ConflictException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/internships";
    }

    private void populateReferenceLists(Model model) {
        model.addAttribute("students", studentService.findAll());
        model.addAttribute("teachers", teacherService.findAll());
        model.addAttribute("companies", companyService.findAll());
        model.addAttribute("statuses", InternshipStatus.values());
        model.addAttribute("types", InternshipType.values());
    }
}

