package com.college.exammanagement.controller;

import com.college.exammanagement.dto.NotificationFormDto;
import com.college.exammanagement.entity.NotificationCategory;
import com.college.exammanagement.entity.TargetType;
import com.college.exammanagement.service.DepartmentService;
import com.college.exammanagement.service.NotificationService;
import com.college.exammanagement.service.StudentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/notifications")
public class AdminNotificationController {

    private final NotificationService notificationService;
    private final DepartmentService departmentService;
    private final StudentService studentService;

    public AdminNotificationController(NotificationService notificationService,
                                       DepartmentService departmentService,
                                       StudentService studentService) {
        this.notificationService = notificationService;
        this.departmentService = departmentService;
        this.studentService = studentService;
    }

    @GetMapping
    public String listNotifications(Model model) {
        model.addAttribute("activePage", "notifications");
        model.addAttribute("notifications", notificationService.findAllAdmin());
        model.addAttribute("departments", departmentService.findAll());
        model.addAttribute("students", studentService.findAll());
        model.addAttribute("categories", NotificationCategory.values());
        model.addAttribute("targetTypes", TargetType.values());
        return "admin/notifications";
    }

    @PostMapping("/save")
    public String saveNotification(@ModelAttribute NotificationFormDto dto, RedirectAttributes redirectAttributes) {
        try {
            if (dto.getId() == null) {
                notificationService.createAndDeliver(dto);
                redirectAttributes.addFlashAttribute("successMessage", "Notification created and delivered to targeted students.");
            } else {
                notificationService.updateNotification(dto.getId(), dto);
                redirectAttributes.addFlashAttribute("successMessage", "Notification updated successfully.");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/notifications";
    }

    @PostMapping("/toggle-publish/{id}")
    public String togglePublish(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            notificationService.togglePublish(id);
            redirectAttributes.addFlashAttribute("successMessage", "Notification publish status updated.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/notifications";
    }

    @PostMapping("/delete/{id}")
    public String deleteNotification(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            notificationService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Notification deleted successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/notifications";
    }
}
