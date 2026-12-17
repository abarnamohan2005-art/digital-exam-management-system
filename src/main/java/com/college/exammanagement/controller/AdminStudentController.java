package com.college.exammanagement.controller;

import com.college.exammanagement.dto.StudentFormDto;
import com.college.exammanagement.service.DepartmentService;
import com.college.exammanagement.service.StudentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/students")
public class AdminStudentController {

    private final StudentService studentService;
    private final DepartmentService departmentService;

    public AdminStudentController(StudentService studentService, DepartmentService departmentService) {
        this.studentService = studentService;
        this.departmentService = departmentService;
    }

    @GetMapping
    public String listStudents(@RequestParam(required = false) String keyword,
                               @RequestParam(required = false) Long departmentId,
                               @RequestParam(required = false) Integer semester,
                               Model model) {
        model.addAttribute("activePage", "students");
        model.addAttribute("students", studentService.searchAndFilter(keyword, departmentId, semester));
        model.addAttribute("departments", departmentService.findAll());
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedDepartmentId", departmentId);
        model.addAttribute("selectedSemester", semester);
        return "admin/students";
    }

    @PostMapping("/save")
    public String saveStudent(@ModelAttribute StudentFormDto dto, RedirectAttributes redirectAttributes) {
        try {
            if (dto.getId() == null) {
                studentService.createStudent(dto);
                redirectAttributes.addFlashAttribute("successMessage", "Student record and login account created successfully.");
            } else {
                studentService.updateStudent(dto.getId(), dto);
                redirectAttributes.addFlashAttribute("successMessage", "Student record updated successfully.");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/students";
    }

    @PostMapping("/delete/{id}")
    public String deleteStudent(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            studentService.deleteStudent(id);
            redirectAttributes.addFlashAttribute("successMessage", "Student record deleted successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Could not delete student: " + e.getMessage());
        }
        return "redirect:/admin/students";
    }
}
