package com.college.exammanagement.service;

import com.college.exammanagement.entity.*;
import com.college.exammanagement.repository.ExamRegistrationRepository;
import com.college.exammanagement.repository.ExaminationRepository;
import com.college.exammanagement.repository.RegistrationSubjectRepository;
import com.college.exammanagement.repository.SubjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class ExamRegistrationService {

    private final ExamRegistrationRepository registrationRepository;
    private final RegistrationSubjectRepository registrationSubjectRepository;
    private final ExaminationRepository examinationRepository;
    private final SubjectRepository subjectRepository;
    private final NotificationService notificationService;

    public ExamRegistrationService(ExamRegistrationRepository registrationRepository,
                                   RegistrationSubjectRepository registrationSubjectRepository,
                                   ExaminationRepository examinationRepository,
                                   SubjectRepository subjectRepository,
                                   NotificationService notificationService) {
        this.registrationRepository = registrationRepository;
        this.registrationSubjectRepository = registrationSubjectRepository;
        this.examinationRepository = examinationRepository;
        this.subjectRepository = subjectRepository;
        this.notificationService = notificationService;
    }

    @Transactional(readOnly = true)
    public List<ExamRegistration> findAllAdmin(Long deptId, RegistrationStatus status, Long examId, String keyword) {
        return registrationRepository.searchAndFilter(deptId, status, examId, keyword);
    }

    @Transactional(readOnly = true)
    public List<ExamRegistration> findByStudent(Long studentId) {
        return registrationRepository.findByStudentIdWithDetails(studentId);
    }

    @Transactional(readOnly = true)
    public ExamRegistration findById(Long id) {
        return registrationRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new IllegalArgumentException("Registration not found with ID: " + id));
    }

    @Transactional(readOnly = true)
    public Map<Long, List<RegistrationSubject>> mapSubjectsByRegistrationIds(List<ExamRegistration> registrations) {
        Map<Long, List<RegistrationSubject>> map = new HashMap<>();
        if (registrations == null || registrations.isEmpty()) {
            return map;
        }
        List<Long> ids = registrations.stream().map(ExamRegistration::getId).toList();
        List<RegistrationSubject> items = registrationSubjectRepository.findByExamRegistrationIdInWithSubject(ids);
        for (RegistrationSubject item : items) {
            map.computeIfAbsent(item.getExamRegistration().getId(), k -> new ArrayList<>()).add(item);
        }
        return map;
    }

    @Transactional(readOnly = true)
    public List<RegistrationSubject> findSubjectsForRegistration(Long regId) {
        return registrationSubjectRepository.findByExamRegistrationIdWithSubject(regId);
    }

    @Transactional
    public ExamRegistration submitRegistration(Student student, Long examinationId, List<Long> subjectIds) {
        if (examinationId == null) {
            throw new IllegalArgumentException("Please select an examination.");
        }
        if (subjectIds == null || subjectIds.isEmpty()) {
            throw new IllegalArgumentException("Please select at least one subject to register.");
        }

        Examination exam = examinationRepository.findById(examinationId)
                .orElseThrow(() -> new IllegalArgumentException("Examination not found."));

        if (!exam.isPublished()) {
            throw new IllegalStateException("This examination is not currently published for registration.");
        }
        if (!Objects.equals(exam.getSemester(), student.getSemester())) {
            throw new IllegalStateException("You can only register for examinations matching your current semester (Semester " + student.getSemester() + ").");
        }

        LocalDate today = LocalDate.now();
        if (today.isBefore(exam.getRegistrationStartDate())) {
            throw new IllegalStateException("Registration for this examination has not opened yet.");
        }
        if (today.isAfter(exam.getRegistrationEndDate())) {
            throw new IllegalStateException("Registration deadline has passed (" + exam.getRegistrationEndDate() + ").");
        }

        if (registrationRepository.existsByStudentIdAndExaminationId(student.getId(), exam.getId())) {
            throw new IllegalStateException("You have already registered for this examination.");
        }

        List<Subject> selectedSubjects = new ArrayList<>();
        Set<Long> uniqueIds = new LinkedHashSet<>(subjectIds);
        for (Long subId : uniqueIds) {
            Subject subject = subjectRepository.findByIdWithDepartment(subId);
            if (subject == null) {
                throw new IllegalArgumentException("Invalid subject selected.");
            }
            if (!Objects.equals(subject.getDepartment().getId(), student.getDepartment().getId()) ||
                !Objects.equals(subject.getSemester(), student.getSemester())) {
                throw new IllegalStateException("Subject " + subject.getSubjectCode() + " is outside your department or semester.");
            }
            selectedSubjects.add(subject);
        }

        ExamRegistration registration = new ExamRegistration();
        registration.setStudent(student);
        registration.setExamination(exam);
        registration.setRegistrationDate(LocalDateTime.now());
        registration.setStatus(RegistrationStatus.PENDING);
        registration.setTotalFee(exam.getExamFee());
        registration.setRemarks("Submitted by student for verification.");

        ExamRegistration saved = registrationRepository.save(registration);

        for (Subject subject : selectedSubjects) {
            registrationSubjectRepository.save(new RegistrationSubject(saved, subject));
        }

        return saved;
    }

    @Transactional
    public void approveRegistration(Long registrationId, String remarks) {
        ExamRegistration reg = findById(registrationId);
        reg.setStatus(RegistrationStatus.APPROVED);
        reg.setReviewedAt(LocalDateTime.now());
        reg.setRemarks(remarks != null && !remarks.trim().isEmpty() ? remarks.trim() : "Approved by Examination Cell");
        registrationRepository.save(reg);

        notificationService.sendSystemNotification(
                "Exam Registration Approved: " + reg.getExamination().getExamName(),
                "Your examination registration for " + reg.getExamination().getExamName()
                        + " has been approved. Your hall ticket will be available once published.",
                NotificationCategory.EXAM_REGISTRATION,
                TargetType.INDIVIDUAL_STUDENT,
                null,
                null,
                reg.getStudent()
        );
    }

    @Transactional
    public void rejectRegistration(Long registrationId, String remarks) {
        ExamRegistration reg = findById(registrationId);
        reg.setStatus(RegistrationStatus.REJECTED);
        reg.setReviewedAt(LocalDateTime.now());
        reg.setRemarks(remarks != null && !remarks.trim().isEmpty()
                ? remarks.trim()
                : "Rejected by Examination Cell. Please contact admin.");
        registrationRepository.save(reg);

        notificationService.sendSystemNotification(
                "Exam Registration Rejected: " + reg.getExamination().getExamName(),
                "Your examination registration for " + reg.getExamination().getExamName()
                        + " was rejected. Remarks: " + reg.getRemarks(),
                NotificationCategory.EXAM_REGISTRATION,
                TargetType.INDIVIDUAL_STUDENT,
                null,
                null,
                reg.getStudent()
        );
    }
}
