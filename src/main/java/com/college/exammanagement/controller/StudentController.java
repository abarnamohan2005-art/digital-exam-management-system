package com.college.exammanagement.controller;

import com.college.exammanagement.dto.HallTicketSubjectDto;
import com.college.exammanagement.dto.PasswordChangeDto;
import com.college.exammanagement.dto.ProfileUpdateDto;
import com.college.exammanagement.entity.*;
import com.college.exammanagement.service.*;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/student")
public class StudentController {

    private final StudentService studentService;
    private final ExaminationService examinationService;
    private final SubjectService subjectService;
    private final ExamRegistrationService registrationService;
    private final ExamTimetableService timetableService;
    private final HallTicketService hallTicketService;
    private final NotificationService notificationService;
    private final PdfService pdfService;

    public StudentController(StudentService studentService,
                             ExaminationService examinationService,
                             SubjectService subjectService,
                             ExamRegistrationService registrationService,
                             ExamTimetableService timetableService,
                             HallTicketService hallTicketService,
                             NotificationService notificationService,
                             PdfService pdfService) {
        this.studentService = studentService;
        this.examinationService = examinationService;
        this.subjectService = subjectService;
        this.registrationService = registrationService;
        this.timetableService = timetableService;
        this.hallTicketService = hallTicketService;
        this.notificationService = notificationService;
        this.pdfService = pdfService;
    }

    private Student getCurrentStudent(Authentication authentication) {
        return studentService.findByUsername(authentication.getName());
    }

    @ModelAttribute(name = "currentStudent", binding = false)
    public Student populateStudent(Authentication authentication) {
        return getCurrentStudent(authentication);
    }

    @ModelAttribute(name = "unreadNotificationCount", binding = false)
    public long populateUnreadCount(Authentication authentication) {
        Student student = getCurrentStudent(authentication);
        return notificationService.countUnreadForStudent(student.getId());
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        Student student = getCurrentStudent(authentication);
        List<Examination> availableExams = examinationService.findPublishedForSemester(student.getSemester());
        List<ExamRegistration> myRegistrations = registrationService.findByStudent(student.getId());
        List<ExamTimetable> timetable = timetableService.findPublishedForStudent(student.getDepartment().getId(), student.getSemester());
        List<HallTicket> hallTickets = hallTicketService.findPublishedForStudent(student.getId());
        List<StudentNotification> notifications = notificationService.findForStudent(student.getId()).stream().limit(5).toList();

        model.addAttribute("activePage", "dashboard");
        model.addAttribute("availableExams", availableExams);
        model.addAttribute("myRegistrations", myRegistrations);
        model.addAttribute("timetableCount", timetable.size());
        model.addAttribute("timetablePreview", timetable.stream().limit(5).toList());
        model.addAttribute("hallTickets", hallTickets);
        model.addAttribute("recentNotifications", notifications);
        return "student/dashboard";
    }

    @GetMapping("/profile")
    public String profile(Authentication authentication, Model model) {
        Student student = getCurrentStudent(authentication);
        ProfileUpdateDto profileDto = new ProfileUpdateDto();
        profileDto.setName(student.getName());
        profileDto.setEmail(student.getEmail());
        profileDto.setPhoneNumber(student.getPhoneNumber());
        profileDto.setDateOfBirth(student.getDateOfBirth());

        model.addAttribute("activePage", "profile");
        model.addAttribute("profileDto", profileDto);
        model.addAttribute("passwordDto", new PasswordChangeDto());
        return "student/profile";
    }

    @PostMapping("/profile/update")
    public String updateProfile(Authentication authentication,
                                @ModelAttribute ProfileUpdateDto profileDto,
                                RedirectAttributes redirectAttributes) {
        try {
            studentService.updateOwnProfile(authentication.getName(), profileDto);
            redirectAttributes.addFlashAttribute("successMessage", "Profile contact information updated successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/student/profile";
    }

    @PostMapping("/profile/change-password")
    public String changePassword(Authentication authentication,
                                 @ModelAttribute PasswordChangeDto passwordDto,
                                 RedirectAttributes redirectAttributes) {
        try {
            studentService.changeOwnPassword(authentication.getName(), passwordDto);
            redirectAttributes.addFlashAttribute("successMessage", "Password changed successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/student/profile";
    }

    @GetMapping("/exam-registration")
    public String examRegistrationPage(Authentication authentication, Model model) {
        Student student = getCurrentStudent(authentication);
        List<Examination> availableExams = examinationService.findPublishedForSemester(student.getSemester());
        List<Subject> eligibleSubjects = subjectService.findByDepartmentAndSemester(
                student.getDepartment().getId(), student.getSemester());
        List<ExamRegistration> myRegs = registrationService.findByStudent(student.getId());
        Set<Long> registeredExamIds = myRegs.stream()
                .map(r -> r.getExamination().getId())
                .collect(Collectors.toSet());

        model.addAttribute("activePage", "exam-registration");
        model.addAttribute("availableExams", availableExams);
        model.addAttribute("eligibleSubjects", eligibleSubjects);
        model.addAttribute("registeredExamIds", registeredExamIds);
        return "student/exam-registration";
    }

    @PostMapping("/exam-registration/submit")
    public String submitRegistration(Authentication authentication,
                                     @RequestParam Long examinationId,
                                     @RequestParam(value = "subjectIds", required = false) List<Long> subjectIds,
                                     RedirectAttributes redirectAttributes) {
        try {
            Student student = getCurrentStudent(authentication);
            registrationService.submitRegistration(student, examinationId, subjectIds);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Examination registration submitted successfully! Status: PENDING admin approval.");
            return "redirect:/student/registrations";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/student/exam-registration";
        }
    }

    @GetMapping("/registrations")
    public String myRegistrations(Authentication authentication, Model model) {
        Student student = getCurrentStudent(authentication);
        List<ExamRegistration> registrations = registrationService.findByStudent(student.getId());
        model.addAttribute("activePage", "registrations");
        model.addAttribute("registrations", registrations);
        model.addAttribute("regSubjectsMap", registrationService.mapSubjectsByRegistrationIds(registrations));
        return "student/registrations";
    }

    @GetMapping("/timetable")
    public String viewTimetable(Authentication authentication, Model model) {
        Student student = getCurrentStudent(authentication);
        List<ExamTimetable> entries = timetableService.findPublishedForStudent(
                student.getDepartment().getId(), student.getSemester());
        model.addAttribute("activePage", "timetable");
        model.addAttribute("entries", entries);
        return "student/timetable";
    }

    @GetMapping("/timetable/download")
    public ResponseEntity<byte[]> downloadTimetable(Authentication authentication) {
        Student student = getCurrentStudent(authentication);
        List<ExamTimetable> entries = timetableService.findPublishedForStudent(
                student.getDepartment().getId(), student.getSemester());
        byte[] pdfBytes = pdfService.generateTimetablePdf(student.getDepartment(), student.getSemester(), entries);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"Timetable_" + student.getDepartment().getCode() + "_Sem" + student.getSemester() + ".pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }

    @GetMapping("/hall-tickets")
    public String myHallTickets(Authentication authentication, Model model) {
        Student student = getCurrentStudent(authentication);
        List<HallTicket> hallTickets = hallTicketService.findPublishedForStudent(student.getId());
        List<ExamRegistration> registrations = registrationService.findByStudent(student.getId());
        model.addAttribute("activePage", "hall-tickets");
        model.addAttribute("hallTickets", hallTickets);
        model.addAttribute("registrations", registrations);
        return "student/hall-tickets";
    }

    @GetMapping("/hall-tickets/preview/{id}")
    public String previewHallTicket(@PathVariable Long id,
                                    Authentication authentication,
                                    Model model,
                                    RedirectAttributes redirectAttributes) {
        try {
            Student student = getCurrentStudent(authentication);
            HallTicket ticket = hallTicketService.findPublishedByIdForStudent(id, student.getId());
            List<HallTicketSubjectDto> subjects = hallTicketService.getSubjectScheduleForHallTicket(ticket);
            model.addAttribute("activePage", "hall-tickets");
            model.addAttribute("ticket", ticket);
            model.addAttribute("subjects", subjects);
            model.addAttribute("isAdminPreview", false);
            return "student/hall-ticket-preview";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/student/hall-tickets";
        }
    }

    @GetMapping("/hall-tickets/download/{id}")
    public ResponseEntity<byte[]> downloadHallTicket(@PathVariable Long id,
                                                     Authentication authentication) {
        Student student = getCurrentStudent(authentication);
        HallTicket ticket = hallTicketService.findPublishedByIdForStudent(id, student.getId());
        List<HallTicketSubjectDto> subjects = hallTicketService.getSubjectScheduleForHallTicket(ticket);
        byte[] pdfBytes = pdfService.generateHallTicketPdf(ticket, subjects);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"HallTicket_" + student.getRegisterNumber() + ".pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }

    @GetMapping("/notifications")
    public String notifications(Authentication authentication,
                                @RequestParam(required = false) Long openId,
                                Model model) {
        Student student = getCurrentStudent(authentication);
        if (openId != null) {
            try {
                StudentNotification opened = notificationService.openAndMarkRead(openId, student.getId());
                model.addAttribute("openedNotification", opened);
            } catch (Exception ignored) {}
        }
        List<StudentNotification> notifications = notificationService.findForStudent(student.getId());
        model.addAttribute("activePage", "notifications");
        model.addAttribute("notifications", notifications);
        model.addAttribute("unreadNotificationCount", notificationService.countUnreadForStudent(student.getId()));
        return "student/notifications";
    }

    @GetMapping("/notifications/{id}")
    public String openNotification(@PathVariable Long id,
                                   Authentication authentication,
                                   RedirectAttributes redirectAttributes) {
        try {
            Student student = getCurrentStudent(authentication);
            notificationService.openAndMarkRead(id, student.getId());
            return "redirect:/student/notifications?openId=" + id;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/student/notifications";
        }
    }

    @PostMapping("/notifications/mark-all-read")
    public String markAllRead(Authentication authentication, RedirectAttributes redirectAttributes) {
        Student student = getCurrentStudent(authentication);
        notificationService.markAllAsRead(student.getId());
        redirectAttributes.addFlashAttribute("successMessage", "All notifications marked as read.");
        return "redirect:/student/notifications";
    }
}
