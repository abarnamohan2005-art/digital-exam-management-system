package com.college.exammanagement.controller;

import com.college.exammanagement.entity.SubjectType;
import com.college.exammanagement.service.DepartmentService;
import com.college.exammanagement.service.SubjectService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/subjects")
public class AdminSubjectController {

    private final SubjectService subjectService;
    private final DepartmentService departmentService;

    public AdminSubjectController(SubjectService subjectService, DepartmentService departmentService) {
        this.subjectService = subjectService;
        this.departmentService = departmentService;
    }

    @GetMapping
    public String listSubjects(@RequestParam(required = false) Long departmentId,
                               @RequestParam(required = false) Integer semester,
                               @RequestParam(required = false) String keyword,
                               Model model) {
        model.addAttribute("activePage", "subjects");
        model.addAttribute("subjects", subjectService.searchAndFilter(departmentId, semester, keyword));
        model.addAttribute("departments", departmentService.findAll());
        model.addAttribute("subjectTypes", SubjectType.values());
        model.addAttribute("selectedDepartmentId", departmentId);
        model.addAttribute("selectedSemester", semester);
        model.addAttribute("keyword", keyword);
        return "admin/subjects";
    }

    @PostMapping("/save")
    public String saveSubject(@RequestParam(required = false) Long id,
                              @RequestParam String subjectCode,
                              @RequestParam String subjectName,
                              @RequestParam Long departmentId,
                              @RequestParam Integer semester,
                              @RequestParam SubjectType subjectType,
                              @RequestParam(required = false) Integer credits,
                              RedirectAttributes redirectAttributes) {
        try {
            subjectService.save(id, subjectCode, subjectName, departmentId, semester, subjectType, credits);
            redirectAttributes.addFlashAttribute("successMessage",
                    id == null ? "Subject added successfully." : "Subject updated successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/subjects";
    }

    @PostMapping("/delete/{id}")
    public String deleteSubject(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            subjectService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Subject deleted successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Cannot delete subject in use: " + e.getMessage());
        }
        return "redirect:/admin/subjects";
    }
}
