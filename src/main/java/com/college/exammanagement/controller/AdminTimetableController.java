package com.college.exammanagement.controller;

import com.college.exammanagement.dto.TimetableFormDto;
import com.college.exammanagement.entity.Department;
import com.college.exammanagement.entity.ExamTimetable;
import com.college.exammanagement.entity.Subject;
import com.college.exammanagement.service.DepartmentService;
import com.college.exammanagement.service.ExamTimetableService;
import com.college.exammanagement.service.PdfService;
import com.college.exammanagement.service.SubjectService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin/timetables")
public class AdminTimetableController {

    private final ExamTimetableService timetableService;
    private final DepartmentService departmentService;
    private final SubjectService subjectService;
    private final PdfService pdfService;

    public AdminTimetableController(ExamTimetableService timetableService,
                                    DepartmentService departmentService,
                                    SubjectService subjectService,
                                    PdfService pdfService) {
        this.timetableService = timetableService;
        this.departmentService = departmentService;
        this.subjectService = subjectService;
        this.pdfService = pdfService;
    }

    @GetMapping
    public String listTimetables(@RequestParam(required = false) Long departmentId,
                                 @RequestParam(required = false) Integer semester,
                                 Model model) {
        model.addAttribute("activePage", "timetables");
        model.addAttribute("timetables", timetableService.findByFilter(departmentId, semester));
        model.addAttribute("departments", departmentService.findAll());
        model.addAttribute("allSubjects", subjectService.findAll());
        model.addAttribute("selectedDepartmentId", departmentId);
        model.addAttribute("selectedSemester", semester);
        return "admin/timetables";
    }

    @GetMapping("/subjects")
    @ResponseBody
    public List<Map<String, Object>> getSubjectsByDeptAndSem(@RequestParam Long departmentId,
                                                             @RequestParam Integer semester) {
        List<Subject> subjects = subjectService.findByDepartmentAndSemester(departmentId, semester);
        return subjects.stream()
                .map(s -> Map.<String, Object>of(
                        "id", s.getId(),
                        "subjectCode", s.getSubjectCode(),
                        "subjectName", s.getSubjectName(),
                        "subjectType", s.getSubjectType().name()
                ))
                .toList();
    }

    @PostMapping("/save")
    public String saveEntry(@ModelAttribute TimetableFormDto dto, RedirectAttributes redirectAttributes) {
        try {
            boolean isNew = dto.getId() == null;
            timetableService.save(dto);
            redirectAttributes.addFlashAttribute("successMessage",
                    isNew ? "Timetable entry added successfully." : "Timetable entry updated successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/timetables";
    }

    @PostMapping("/delete/{id}")
    public String deleteEntry(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            timetableService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Timetable entry deleted successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/timetables";
    }

    @PostMapping("/publish")
    public String publishTimetable(@RequestParam Long departmentId,
                                   @RequestParam Integer semester,
                                   RedirectAttributes redirectAttributes) {
        try {
            int count = timetableService.publishDepartmentSemesterTimetable(departmentId, semester);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Published " + count + " timetable entries and sent notifications to eligible students.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/timetables?departmentId=" + departmentId + "&semester=" + semester;
    }

    @GetMapping("/preview")
    public String previewTimetable(@RequestParam Long departmentId,
                                   @RequestParam Integer semester,
                                   Model model,
                                   RedirectAttributes redirectAttributes) {
        List<ExamTimetable> entries = timetableService.findByFilter(departmentId, semester);
        if (entries.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "No timetable entries found for selected department and semester.");
            return "redirect:/admin/timetables";
        }
        Department dept = departmentService.findById(departmentId);
        model.addAttribute("activePage", "timetables");
        model.addAttribute("department", dept);
        model.addAttribute("semester", semester);
        model.addAttribute("entries", entries);
        return "admin/timetable-preview";
    }

    @GetMapping("/download")
    public ResponseEntity<byte[]> downloadTimetablePdf(@RequestParam Long departmentId,
                                                       @RequestParam Integer semester) {
        Department dept = departmentService.findById(departmentId);
        List<ExamTimetable> entries = timetableService.findByFilter(departmentId, semester);
        byte[] pdfBytes = pdfService.generateTimetablePdf(dept, semester, entries);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"Timetable_" + dept.getCode() + "_Sem" + semester + ".pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }
}
