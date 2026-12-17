package com.college.exammanagement.controller;

import com.college.exammanagement.entity.ExamRegistration;
import com.college.exammanagement.entity.RegistrationStatus;
import com.college.exammanagement.service.DepartmentService;
import com.college.exammanagement.service.ExamRegistrationService;
import com.college.exammanagement.service.ExaminationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/registrations")
public class AdminRegistrationController {

    private final ExamRegistrationService registrationService;
    private final DepartmentService departmentService;
    private final ExaminationService examinationService;

    public AdminRegistrationController(ExamRegistrationService registrationService,
                                       DepartmentService departmentService,
                                       ExaminationService examinationService) {
        this.registrationService = registrationService;
        this.departmentService = departmentService;
        this.examinationService = examinationService;
    }

    @GetMapping
    public String listRegistrations(@RequestParam(required = false) Long departmentId,
                                    @RequestParam(required = false) RegistrationStatus status,
                                    @RequestParam(required = false) Long examinationId,
                                    @RequestParam(required = false) String keyword,
                                    Model model) {
        List<ExamRegistration> registrations = registrationService.findAllAdmin(departmentId, status, examinationId, keyword);
        model.addAttribute("activePage", "registrations");
        model.addAttribute("registrations", registrations);
        model.addAttribute("regSubjectsMap", registrationService.mapSubjectsByRegistrationIds(registrations));
        model.addAttribute("departments", departmentService.findAll());
        model.addAttribute("examinations", examinationService.findAll());
        model.addAttribute("statuses", RegistrationStatus.values());
        model.addAttribute("selectedDepartmentId", departmentId);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("selectedExaminationId", examinationId);
        model.addAttribute("keyword", keyword);
        return "admin/registrations";
    }

    @PostMapping("/approve/{id}")
    public String approve(@PathVariable Long id,
                          @RequestParam(required = false) String remarks,
                          RedirectAttributes redirectAttributes) {
        try {
            registrationService.approveRegistration(id, remarks);
            redirectAttributes.addFlashAttribute("successMessage", "Registration approved and student notified.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/registrations";
    }

    @PostMapping("/reject/{id}")
    public String reject(@PathVariable Long id,
                         @RequestParam(required = false) String remarks,
                         RedirectAttributes redirectAttributes) {
        try {
            registrationService.rejectRegistration(id, remarks);
            redirectAttributes.addFlashAttribute("successMessage", "Registration rejected and student notified.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/registrations";
    }
}
