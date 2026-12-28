package com.iit.internship.controller.web;

import com.iit.internship.service.InternshipService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import com.iit.internship.repository.InternshipStepRepository;
import com.iit.internship.repository.MeetingRepository;
import com.iit.internship.repository.ProgressRepository;
import com.iit.internship.entity.enums.StepStatus;
import java.time.LocalDateTime;

@Controller
@RequestMapping("/teacher")
public class TeacherSpaceWebController {

    private final InternshipService internshipService;
    private final InternshipStepRepository stepRepository;
    private final MeetingRepository meetingRepository;
    private final ProgressRepository progressRepository;

    public TeacherSpaceWebController(InternshipService internshipService,
                                     InternshipStepRepository stepRepository,
                                     MeetingRepository meetingRepository,
                                     ProgressRepository progressRepository) {
        this.internshipService = internshipService;
        this.stepRepository = stepRepository;
        this.meetingRepository = meetingRepository;
        this.progressRepository = progressRepository;
    }

    @GetMapping({"", "/", "/dashboard"})
    public String dashboard(Model model) {
        var internships = internshipService.findForCurrentTeacher();
        var ids = internships.stream().map(item -> item.id()).toList();
        model.addAttribute("internships", internships);
        model.addAttribute("submittedSteps", ids.isEmpty() ? java.util.List.of()
                : stepRepository.findByInternshipIdInAndStatusInOrderByDueDateAsc(ids, java.util.List.of(StepStatus.SUBMITTED)));
        model.addAttribute("upcomingMeetings", ids.isEmpty() ? java.util.List.of()
                : meetingRepository.findByInternshipIdInAndScheduledAtBetweenOrderByScheduledAtAsc(
                        ids, LocalDateTime.now(), LocalDateTime.now().plusDays(30)).stream().limit(5).toList());
        model.addAttribute("recentProgress", ids.isEmpty() ? java.util.List.of()
                : progressRepository.findByInternshipIdInOrderByDeclaredAtDesc(ids).stream().limit(5).toList());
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

