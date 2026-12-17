package com.college.exammanagement.controller;

import com.college.exammanagement.entity.ExamRegistration;
import com.college.exammanagement.service.DashboardService;
import com.college.exammanagement.service.ExamRegistrationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminDashboardController {

    private final DashboardService dashboardService;
    private final ExamRegistrationService registrationService;

    public AdminDashboardController(DashboardService dashboardService, ExamRegistrationService registrationService) {
        this.dashboardService = dashboardService;
        this.registrationService = registrationService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        List<ExamRegistration> recentRegs = dashboardService.getRecentRegistrations();
        model.addAttribute("activePage", "dashboard");
        model.addAttribute("stats", dashboardService.getAdminStats());
        model.addAttribute("recentRegistrations", recentRegs);
        model.addAttribute("regSubjectsMap", registrationService.mapSubjectsByRegistrationIds(recentRegs));
        model.addAttribute("upcomingExams", dashboardService.getUpcomingExaminations());
        model.addAttribute("recentNotifications", dashboardService.getRecentNotifications());
        return "admin/dashboard";
    }
}
