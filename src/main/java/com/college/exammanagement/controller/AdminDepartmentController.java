package com.college.exammanagement.controller;

import com.college.exammanagement.entity.Department;
import com.college.exammanagement.repository.StudentRepository;
import com.college.exammanagement.repository.SubjectRepository;
import com.college.exammanagement.service.DepartmentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin/departments")
public class AdminDepartmentController {

    private final DepartmentService departmentService;
    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;

    public AdminDepartmentController(DepartmentService departmentService,
                                     StudentRepository studentRepository,
                                     SubjectRepository subjectRepository) {
        this.departmentService = departmentService;
        this.studentRepository = studentRepository;
        this.subjectRepository = subjectRepository;
    }

    @GetMapping
    public String listDepartments(Model model) {
        List<Department> departments = departmentService.findAll();
        Map<Long, Long> studentCounts = new HashMap<>();
        Map<Long, Long> subjectCounts = new HashMap<>();
        for (Department d : departments) {
            studentCounts.put(d.getId(), studentRepository.countByDepartmentId(d.getId()));
            subjectCounts.put(d.getId(), subjectRepository.countByDepartmentId(d.getId()));
        }
        model.addAttribute("activePage", "departments");
        model.addAttribute("departments", departments);
        model.addAttribute("studentCounts", studentCounts);
        model.addAttribute("subjectCounts", subjectCounts);
        return "admin/departments";
    }

    @PostMapping("/save")
    public String saveDepartment(@ModelAttribute Department department, RedirectAttributes redirectAttributes) {
        try {
            boolean isNew = department.getId() == null;
            departmentService.save(department);
            redirectAttributes.addFlashAttribute("successMessage",
                    isNew ? "Department added successfully." : "Department updated successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/departments";
    }

    @PostMapping("/delete/{id}")
    public String deleteDepartment(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            departmentService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Department deleted successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/departments";
    }
}
