package com.college.exammanagement.controller;

import com.college.exammanagement.dto.HallTicketSubjectDto;
import com.college.exammanagement.entity.HallTicket;
import com.college.exammanagement.service.HallTicketService;
import com.college.exammanagement.service.PdfService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/hall-tickets")
public class AdminHallTicketController {

    private final HallTicketService hallTicketService;
    private final PdfService pdfService;

    public AdminHallTicketController(HallTicketService hallTicketService, PdfService pdfService) {
        this.hallTicketService = hallTicketService;
        this.pdfService = pdfService;
    }

    @GetMapping
    public String listHallTickets(Model model) {
        model.addAttribute("activePage", "hall-tickets");
        model.addAttribute("hallTickets", hallTicketService.findAllAdmin());
        model.addAttribute("pendingApprovedRegistrations", hallTicketService.findApprovedWithoutHallTicket());
        return "admin/hall-tickets";
    }

    @PostMapping("/generate/{regId}")
    public String generateIndividual(@PathVariable Long regId,
                                     @RequestParam(required = false) String examCentre,
                                     RedirectAttributes redirectAttributes) {
        try {
            HallTicket ticket = hallTicketService.generateForRegistration(regId, examCentre);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Hall ticket " + ticket.getHallTicketNumber() + " generated successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/hall-tickets";
    }

    @PostMapping("/generate-all")
    public String generateAll(@RequestParam(required = false) String examCentre,
                              RedirectAttributes redirectAttributes) {
        try {
            int count = hallTicketService.generateAllApproved(examCentre);
            redirectAttributes.addFlashAttribute("successMessage",
                    count > 0 ? count + " hall ticket(s) generated for approved registrations."
                              : "All approved registrations already have generated hall tickets.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/hall-tickets";
    }

    @PostMapping("/publish/{id}")
    public String publishIndividual(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            hallTicketService.publishHallTicket(id);
            redirectAttributes.addFlashAttribute("successMessage", "Hall ticket published and student notified.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/hall-tickets";
    }

    @PostMapping("/publish-all")
    public String publishAll(RedirectAttributes redirectAttributes) {
        try {
            int count = hallTicketService.publishAllGenerated();
            redirectAttributes.addFlashAttribute("successMessage",
                    count > 0 ? count + " hall ticket(s) published and students notified."
                              : "All generated hall tickets are already published.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/hall-tickets";
    }

    @GetMapping("/preview/{id}")
    public String previewHallTicket(@PathVariable Long id, Model model) {
        HallTicket ticket = hallTicketService.findById(id);
        List<HallTicketSubjectDto> subjects = hallTicketService.getSubjectScheduleForHallTicket(ticket);
        model.addAttribute("activePage", "hall-tickets");
        model.addAttribute("ticket", ticket);
        model.addAttribute("subjects", subjects);
        model.addAttribute("isAdminPreview", true);
        return "student/hall-ticket-preview";
    }

    @GetMapping("/download/{id}")
    public ResponseEntity<byte[]> downloadHallTicket(@PathVariable Long id) {
        HallTicket ticket = hallTicketService.findById(id);
        List<HallTicketSubjectDto> subjects = hallTicketService.getSubjectScheduleForHallTicket(ticket);
        byte[] pdfBytes = pdfService.generateHallTicketPdf(ticket, subjects);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"HallTicket_" + ticket.getStudent().getRegisterNumber() + ".pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfBytes);
    }
}
