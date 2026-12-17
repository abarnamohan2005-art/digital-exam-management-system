package com.college.exammanagement.service;

import com.college.exammanagement.dto.NotificationFormDto;
import com.college.exammanagement.entity.*;
import com.college.exammanagement.repository.DepartmentRepository;
import com.college.exammanagement.repository.NotificationRepository;
import com.college.exammanagement.repository.StudentNotificationRepository;
import com.college.exammanagement.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final StudentNotificationRepository studentNotificationRepository;
    private final StudentRepository studentRepository;
    private final DepartmentRepository departmentRepository;

    public NotificationService(NotificationRepository notificationRepository,
                               StudentNotificationRepository studentNotificationRepository,
                               StudentRepository studentRepository,
                               DepartmentRepository departmentRepository) {
        this.notificationRepository = notificationRepository;
        this.studentNotificationRepository = studentNotificationRepository;
        this.studentRepository = studentRepository;
        this.departmentRepository = departmentRepository;
    }

    @Transactional(readOnly = true)
    public List<Notification> findAllAdmin() {
        return notificationRepository.findAllWithTargets();
    }

    @Transactional(readOnly = true)
    public Notification findById(Long id) {
        return notificationRepository.findByIdWithTargets(id)
                .orElseThrow(() -> new IllegalArgumentException("Notification not found with ID: " + id));
    }

    @Transactional
    public Notification createAndDeliver(NotificationFormDto dto) {
        Notification notification = new Notification();
        applyFormToEntity(dto, notification);
        notification.setCreatedAt(LocalDateTime.now());
        Notification saved = notificationRepository.save(notification);
        if (saved.isPublished()) {
            deliverToTargets(saved);
        }
        return saved;
    }

    @Transactional
    public Notification updateNotification(Long id, NotificationFormDto dto) {
        Notification existing = findById(id);
        applyFormToEntity(dto, existing);
        Notification saved = notificationRepository.save(existing);
        if (saved.isPublished()) {
            deliverToTargets(saved);
        }
        return saved;
    }

    @Transactional
    public void togglePublish(Long id) {
        Notification n = findById(id);
        n.setPublished(!n.isPublished());
        Notification saved = notificationRepository.save(n);
        if (saved.isPublished()) {
            deliverToTargets(saved);
        }
    }

    @Transactional
    public void delete(Long id) {
        notificationRepository.deleteById(id);
    }

    @Transactional
    public void sendSystemNotification(String title, String message, NotificationCategory category,
                                       TargetType targetType, Department department, Integer semester, Student student) {
        Notification n = new Notification();
        n.setTitle(title);
        n.setMessage(message);
        n.setCategory(category);
        n.setTargetType(targetType);
        n.setTargetDepartment(department);
        n.setTargetSemester(semester);
        n.setTargetStudent(student);
        n.setPublished(true);
        n.setCreatedAt(LocalDateTime.now());
        Notification saved = notificationRepository.save(n);
        deliverToTargets(saved);
    }

    private void applyFormToEntity(NotificationFormDto dto, Notification n) {
        if (dto.getTitle() == null || dto.getTitle().trim().isEmpty() ||
            dto.getMessage() == null || dto.getMessage().trim().isEmpty()) {
            throw new IllegalArgumentException("Notification title and message are required.");
        }
        n.setTitle(dto.getTitle().trim());
        n.setMessage(dto.getMessage().trim());
        n.setCategory(dto.getCategory() != null ? dto.getCategory() : NotificationCategory.GENERAL);
        n.setTargetType(dto.getTargetType() != null ? dto.getTargetType() : TargetType.ALL_STUDENTS);
        n.setPublished(dto.isPublished());

        n.setTargetDepartment(null);
        n.setTargetSemester(null);
        n.setTargetStudent(null);

        switch (n.getTargetType()) {
            case DEPARTMENT -> {
                if (dto.getTargetDepartmentId() == null) {
                    throw new IllegalArgumentException("Please select a target department.");
                }
                Department dept = departmentRepository.findById(dto.getTargetDepartmentId())
                        .orElseThrow(() -> new IllegalArgumentException("Target department not found."));
                n.setTargetDepartment(dept);
                n.setTargetSemester(dto.getTargetSemester());
            }
            case SEMESTER -> {
                if (dto.getTargetSemester() == null) {
                    throw new IllegalArgumentException("Please select a target semester.");
                }
                n.setTargetSemester(dto.getTargetSemester());
            }
            case INDIVIDUAL_STUDENT -> {
                if (dto.getTargetStudentId() == null) {
                    throw new IllegalArgumentException("Please select a target student.");
                }
                Student student = studentRepository.findById(dto.getTargetStudentId())
                        .orElseThrow(() -> new IllegalArgumentException("Target student not found."));
                n.setTargetStudent(student);
            }
            case ALL_STUDENTS -> {}
        }
    }

    private void deliverToTargets(Notification notification) {
        List<Student> recipients = switch (notification.getTargetType()) {
            case ALL_STUDENTS -> studentRepository.findByActiveTrue();
            case DEPARTMENT -> {
                Long deptId = notification.getTargetDepartment().getId();
                if (notification.getTargetSemester() != null) {
                    yield studentRepository.findByDepartmentIdAndSemesterAndActiveTrue(deptId, notification.getTargetSemester());
                }
                yield studentRepository.findByDepartmentIdAndActiveTrue(deptId);
            }
            case SEMESTER -> studentRepository.findBySemesterAndActiveTrue(notification.getTargetSemester());
            case INDIVIDUAL_STUDENT -> notification.getTargetStudent() != null && notification.getTargetStudent().isActive()
                    ? List.of(notification.getTargetStudent())
                    : List.of();
        };

        for (Student student : recipients) {
            if (!studentNotificationRepository.existsByNotificationIdAndStudentId(notification.getId(), student.getId())) {
                studentNotificationRepository.save(new StudentNotification(notification, student));
            }
        }
    }

    @Transactional(readOnly = true)
    public List<StudentNotification> findForStudent(Long studentId) {
        return studentNotificationRepository.findByStudentIdWithNotification(studentId);
    }

    @Transactional(readOnly = true)
    public long countUnreadForStudent(Long studentId) {
        return studentNotificationRepository.countUnreadByStudentId(studentId);
    }

    @Transactional
    public StudentNotification openAndMarkRead(Long studentNotificationId, Long studentId) {
        StudentNotification sn = studentNotificationRepository.findByIdAndStudentId(studentNotificationId, studentId)
                .orElseThrow(() -> new IllegalArgumentException("Notification not found."));
        if (!sn.isRead()) {
            sn.setRead(true);
            sn.setReadAt(LocalDateTime.now());
            studentNotificationRepository.save(sn);
        }
        return sn;
    }

    @Transactional
    public void markAllAsRead(Long studentId) {
        List<StudentNotification> list = studentNotificationRepository.findByStudentIdWithNotification(studentId);
        LocalDateTime now = LocalDateTime.now();
        for (StudentNotification sn : list) {
            if (!sn.isRead()) {
                sn.setRead(true);
                sn.setReadAt(now);
            }
        }
        studentNotificationRepository.saveAll(list);
    }
}
