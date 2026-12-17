package com.college.exammanagement.service;

import com.college.exammanagement.dto.HallTicketSubjectDto;
import com.college.exammanagement.entity.*;
import com.college.exammanagement.repository.ExamRegistrationRepository;
import com.college.exammanagement.repository.ExamTimetableRepository;
import com.college.exammanagement.repository.HallTicketRepository;
import com.college.exammanagement.repository.RegistrationSubjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class HallTicketService {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd-MMM-yyyy");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("hh:mm a");

    private final HallTicketRepository hallTicketRepository;
    private final ExamRegistrationRepository registrationRepository;
    private final RegistrationSubjectRepository registrationSubjectRepository;
    private final ExamTimetableRepository timetableRepository;
    private final NotificationService notificationService;

    public HallTicketService(HallTicketRepository hallTicketRepository,
                             ExamRegistrationRepository registrationRepository,
                             RegistrationSubjectRepository registrationSubjectRepository,
                             ExamTimetableRepository timetableRepository,
                             NotificationService notificationService) {
        this.hallTicketRepository = hallTicketRepository;
        this.registrationRepository = registrationRepository;
        this.registrationSubjectRepository = registrationSubjectRepository;
        this.timetableRepository = timetableRepository;
        this.notificationService = notificationService;
    }

    @Transactional(readOnly = true)
    public List<HallTicket> findAllAdmin() {
        return hallTicketRepository.findAllWithDetails();
    }

    @Transactional(readOnly = true)
    public List<ExamRegistration> findApprovedWithoutHallTicket() {
        return registrationRepository.findAllApprovedWithDetails().stream()
                .filter(reg -> reg.getHallTicket() == null)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<HallTicket> findPublishedForStudent(Long studentId) {
        return hallTicketRepository.findPublishedByStudentId(studentId);
    }

    @Transactional(readOnly = true)
    public HallTicket findById(Long id) {
        return hallTicketRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new IllegalArgumentException("Hall ticket not found."));
    }

    @Transactional(readOnly = true)
    public HallTicket findPublishedByIdForStudent(Long hallTicketId, Long studentId) {
        HallTicket ticket = findById(hallTicketId);
        if (!ticket.getStudent().getId().equals(studentId)) {
            throw new SecurityException("You are not authorized to access this hall ticket.");
        }
        if (!ticket.isPublished() || ticket.getExamRegistration().getStatus() != RegistrationStatus.APPROVED) {
            throw new IllegalStateException("This hall ticket is not yet published.");
        }
        return ticket;
    }

    @Transactional
    public HallTicket generateForRegistration(Long registrationId, String examCentre) {
        ExamRegistration reg = registrationRepository.findByIdWithDetails(registrationId)
                .orElseThrow(() -> new IllegalArgumentException("Exam registration not found."));

        if (reg.getStatus() != RegistrationStatus.APPROVED) {
            throw new IllegalStateException("Only approved registrations qualify for hall ticket generation.");
        }

        Optional<HallTicket> existing = hallTicketRepository.findByExamRegistrationId(registrationId);
        if (existing.isPresent()) {
            return existing.get();
        }

        HallTicket ticket = new HallTicket();
        ticket.setExamRegistration(reg);
        ticket.setStudent(reg.getStudent());
        ticket.setExamination(reg.getExamination());
        ticket.setHallTicketNumber(buildHallTicketNumber(reg));
        ticket.setExamCentre(examCentre != null && !examCentre.isBlank()
                ? examCentre.trim()
                : "Main Academic Block, Sri Vidya Engineering College");
        ticket.setPublished(false);
        ticket.setGeneratedAt(LocalDateTime.now());
        return hallTicketRepository.save(ticket);
    }

    @Transactional
    public int generateAllApproved(String examCentre) {
        List<ExamRegistration> approved = registrationRepository.findAllApprovedWithDetails();
        int created = 0;
        for (ExamRegistration reg : approved) {
            if (!hallTicketRepository.existsByExamRegistrationId(reg.getId())) {
                generateForRegistration(reg.getId(), examCentre);
                created++;
            }
        }
        return created;
    }

    @Transactional
    public void publishHallTicket(Long id) {
        HallTicket ticket = findById(id);
        if (ticket.getExamRegistration().getStatus() != RegistrationStatus.APPROVED) {
            throw new IllegalStateException("Cannot publish hall ticket for unapproved registration.");
        }
        if (!ticket.isPublished()) {
            ticket.setPublished(true);
            ticket.setPublishedAt(LocalDateTime.now());
            hallTicketRepository.save(ticket);

            notificationService.sendSystemNotification(
                    "Hall Ticket Available: " + ticket.getExamination().getExamName(),
                    "Your hall ticket (" + ticket.getHallTicketNumber() + ") for "
                            + ticket.getExamination().getExamName()
                            + " is now published. You can preview and download it as PDF from My Hall Ticket.",
                    NotificationCategory.HALL_TICKET,
                    TargetType.INDIVIDUAL_STUDENT,
                    null,
                    null,
                    ticket.getStudent()
            );
        }
    }

    @Transactional
    public int publishAllGenerated() {
        List<HallTicket> all = hallTicketRepository.findAllWithDetails();
        int count = 0;
        for (HallTicket ticket : all) {
            if (!ticket.isPublished() && ticket.getExamRegistration().getStatus() == RegistrationStatus.APPROVED) {
                publishHallTicket(ticket.getId());
                count++;
            }
        }
        return count;
    }

    @Transactional(readOnly = true)
    public List<HallTicketSubjectDto> getSubjectScheduleForHallTicket(HallTicket ticket) {
        List<RegistrationSubject> regSubjects =
                registrationSubjectRepository.findByExamRegistrationIdWithSubject(ticket.getExamRegistration().getId());

        List<HallTicketSubjectDto> list = new ArrayList<>();
        for (RegistrationSubject rs : regSubjects) {
            Subject sub = rs.getSubject();
            Optional<ExamTimetable> ttOpt = timetableRepository.findFirstBySubjectIdAndPublishedTrue(sub.getId());
            if (ttOpt.isPresent()) {
                ExamTimetable tt = ttOpt.get();
                list.add(new HallTicketSubjectDto(
                        sub.getSubjectCode(),
                        sub.getSubjectName(),
                        sub.getSubjectType().name(),
                        tt.getExamDate().format(DATE_FMT) + " (" + tt.getDayOfWeek() + ")",
                        tt.getStartTime().format(TIME_FMT) + " - " + tt.getEndTime().format(TIME_FMT),
                        tt.getSessionName(),
                        tt.getVenue()
                ));
            } else {
                list.add(new HallTicketSubjectDto(
                        sub.getSubjectCode(),
                        sub.getSubjectName(),
                        sub.getSubjectType().name(),
                        "To Be Announced",
                        "10:00 AM - 01:00 PM",
                        "FN (Forenoon)",
                        ticket.getExamCentre()
                ));
            }
        }
        return list;
    }

    private String buildHallTicketNumber(ExamRegistration reg) {
        String deptCode = reg.getStudent().getDepartment().getCode();
        return String.format("HT-%s-S%d-%04d", deptCode, reg.getExamination().getSemester(), reg.getId());
    }
}
