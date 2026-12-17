package com.college.exammanagement.service;

import com.college.exammanagement.dto.DashboardStatsDto;
import com.college.exammanagement.entity.*;
import com.college.exammanagement.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DashboardService {

    private final StudentRepository studentRepository;
    private final DepartmentRepository departmentRepository;
    private final SubjectRepository subjectRepository;
    private final ExaminationRepository examinationRepository;
    private final ExamRegistrationRepository registrationRepository;
    private final HallTicketRepository hallTicketRepository;
    private final NotificationRepository notificationRepository;

    public DashboardService(StudentRepository studentRepository,
                            DepartmentRepository departmentRepository,
                            SubjectRepository subjectRepository,
                            ExaminationRepository examinationRepository,
                            ExamRegistrationRepository registrationRepository,
                            HallTicketRepository hallTicketRepository,
                            NotificationRepository notificationRepository) {
        this.studentRepository = studentRepository;
        this.departmentRepository = departmentRepository;
        this.subjectRepository = subjectRepository;
        this.examinationRepository = examinationRepository;
        this.registrationRepository = registrationRepository;
        this.hallTicketRepository = hallTicketRepository;
        this.notificationRepository = notificationRepository;
    }

    @Transactional(readOnly = true)
    public DashboardStatsDto getAdminStats() {
        DashboardStatsDto dto = new DashboardStatsDto();
        dto.setTotalStudents(studentRepository.count());
        dto.setTotalDepartments(departmentRepository.count());
        dto.setTotalSubjects(subjectRepository.count());
        dto.setTotalExaminations(examinationRepository.count());
        dto.setTotalRegistrations(registrationRepository.count());
        dto.setPendingRegistrations(registrationRepository.countByStatus(RegistrationStatus.PENDING));
        dto.setApprovedRegistrations(registrationRepository.countByStatus(RegistrationStatus.APPROVED));
        dto.setPublishedHallTickets(hallTicketRepository.findAllWithDetails().stream().filter(HallTicket::isPublished).count());
        return dto;
    }

    @Transactional(readOnly = true)
    public List<ExamRegistration> getRecentRegistrations() {
        return registrationRepository.findAllWithDetails().stream().limit(6).toList();
    }

    @Transactional(readOnly = true)
    public List<Examination> getUpcomingExaminations() {
        return examinationRepository.findTop5ByPublishedTrueOrderByRegistrationEndDateAsc();
    }

    @Transactional(readOnly = true)
    public List<Notification> getRecentNotifications() {
        return notificationRepository.findTop5ByOrderByCreatedAtDesc();
    }
}
