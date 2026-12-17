package com.college.exammanagement.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "notifications")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, length = 2000)
    private String message;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private NotificationCategory category = NotificationCategory.GENERAL;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TargetType targetType = TargetType.ALL_STUDENTS;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "target_department_id")
    private Department targetDepartment;

    private Integer targetSemester;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "target_student_id")
    private Student targetStudent;

    @Column(nullable = false)
    private boolean published = true;

    @OneToMany(mappedBy = "notification", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<StudentNotification> deliveries = new ArrayList<>();

    public Notification() {}

    public String getTargetAudienceDisplay() {
        return switch (targetType) {
            case ALL_STUDENTS -> "All Active Students";
            case DEPARTMENT -> targetDepartment != null ? "Dept: " + targetDepartment.getCode() + (targetSemester != null ? " (Sem " + targetSemester + ")" : "") : "Department";
            case SEMESTER -> "Semester " + (targetSemester != null ? targetSemester : "");
            case INDIVIDUAL_STUDENT -> targetStudent != null ? targetStudent.getRegisterNumber() + " - " + targetStudent.getName() : "Individual Student";
        };
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public NotificationCategory getCategory() { return category; }
    public void setCategory(NotificationCategory category) { this.category = category; }

    public TargetType getTargetType() { return targetType; }
    public void setTargetType(TargetType targetType) { this.targetType = targetType; }

    public Department getTargetDepartment() { return targetDepartment; }
    public void setTargetDepartment(Department targetDepartment) { this.targetDepartment = targetDepartment; }

    public Integer getTargetSemester() { return targetSemester; }
    public void setTargetSemester(Integer targetSemester) { this.targetSemester = targetSemester; }

    public Student getTargetStudent() { return targetStudent; }
    public void setTargetStudent(Student targetStudent) { this.targetStudent = targetStudent; }

    public boolean isPublished() { return published; }
    public void setPublished(boolean published) { this.published = published; }

    public List<StudentNotification> getDeliveries() { return deliveries; }
    public void setDeliveries(List<StudentNotification> deliveries) { this.deliveries = deliveries; }
}
