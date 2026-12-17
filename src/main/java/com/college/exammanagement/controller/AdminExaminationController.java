package com.college.exammanagement.controller;

import com.college.exammanagement.entity.Examination;
import com.college.exammanagement.service.ExaminationService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;

@Controller
@RequestMapping("/admin/examinations")
public class AdminExaminationController {

    private final ExaminationService examinationService;

    public AdminExaminationController(ExaminationService examinationService) {
        this.examinationService = examinationService;
    }

    @GetMapping
    public String listExaminations(Model model) {
        model.addAttribute("activePage", "examinations");
        model.addAttribute("examinations", examinationService.findAll());
        return "admin/examinations";
    }

    @PostMapping("/save")
    public String saveExamination(@RequestParam(required = false) Long id,
                                  @RequestParam String examName,
                                  @RequestParam String academicYear,
                                  @RequestParam Integer semester,
                                  @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate registrationStartDate,
                                  @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate registrationEndDate,
                                  @RequestParam BigDecimal examFee,
                                  @RequestParam(defaultValue = "false") boolean published,
                                  @RequestParam(required = false) String description,
                                  RedirectAttributes redirectAttributes) {
        try {
            Examination exam = new Examination();
            exam.setId(id);
            exam.setExamName(examName);
            exam.setAcademicYear(academicYear);
            exam.setSemester(semester);
            exam.setRegistrationStartDate(registrationStartDate);
            exam.setRegistrationEndDate(registrationEndDate);
            exam.setExamFee(examFee);
            exam.setPublished(published);
            exam.setDescription(description);
            examinationService.save(exam);
            redirectAttributes.addFlashAttribute("successMessage",
                    id == null ? "Examination created successfully." : "Examination updated successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/examinations";
    }

    @PostMapping("/toggle-publish/{id}")
    public String togglePublish(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            examinationService.togglePublish(id);
            redirectAttributes.addFlashAttribute("successMessage", "Examination publish status updated.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/examinations";
    }

    @PostMapping("/delete/{id}")
    public String deleteExamination(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            examinationService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Examination deleted successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Could not delete examination: " + e.getMessage());
        }
        return "redirect:/admin/examinations";
    }
}
