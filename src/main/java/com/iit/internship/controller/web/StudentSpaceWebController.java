package com.iit.internship.controller.web;

import com.iit.internship.service.InternshipService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import com.iit.internship.repository.InternshipStepRepository;
import com.iit.internship.repository.ProgressRepository;
import com.iit.internship.repository.MeetingRepository;
import com.iit.internship.entity.enums.StepStatus;
import java.time.LocalDateTime;

@Controller
@RequestMapping("/student")
public class StudentSpaceWebController {

    private final InternshipService internshipService;
    private final InternshipStepRepository stepRepository;
    private final ProgressRepository progressRepository;
    private final MeetingRepository meetingRepository;

    public StudentSpaceWebController(InternshipService internshipService,
                                     InternshipStepRepository stepRepository,
                                     ProgressRepository progressRepository,
                                     MeetingRepository meetingRepository) {
        this.internshipService = internshipService;
        this.stepRepository = stepRepository;
        this.progressRepository = progressRepository;
        this.meetingRepository = meetingRepository;
    }

    @GetMapping({"", "/", "/dashboard"})
    public String dashboard(Model model) {
        var internships = internshipService.findForCurrentStudent();
        var ids = internships.stream().map(item -> item.id()).toList();
        model.addAttribute("internships", internships);
        model.addAttribute("nextSteps", ids.isEmpty() ? java.util.List.of()
                : stepRepository.findByInternshipIdInAndStatusInOrderByDueDateAsc(ids,
                        java.util.List.of(StepStatus.PENDING, StepStatus.IN_PROGRESS, StepStatus.NEEDS_REVISION)).stream().limit(6).toList());
        model.addAttribute("recentProgress", ids.isEmpty() ? java.util.List.of()
                : progressRepository.findByInternshipIdInOrderByDeclaredAtDesc(ids).stream().limit(5).toList());
        model.addAttribute("upcomingMeetings", ids.isEmpty() ? java.util.List.of()
                : meetingRepository.findByInternshipIdInAndScheduledAtBetweenOrderByScheduledAtAsc(
                        ids, LocalDateTime.now(), LocalDateTime.now().plusDays(30)).stream().limit(5).toList());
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

