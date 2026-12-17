package com.college.exammanagement.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "exam_registrations", uniqueConstraints = {
        @UniqueConstraint(name = "uk_student_exam", columnNames = {"student_id", "examination_id"})
})
public class ExamRegistration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "examination_id", nullable = false)
    private Examination examination;

    @Column(nullable = false)
    private LocalDateTime registrationDate = LocalDateTime.now();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RegistrationStatus status = RegistrationStatus.PENDING;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalFee;

    @Column(length = 500)
    private String remarks;

    private LocalDateTime reviewedAt;

    @OneToMany(mappedBy = "examRegistration", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<RegistrationSubject> registrationSubjects = new ArrayList<>();

    @OneToOne(mappedBy = "examRegistration", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private HallTicket hallTicket;

    public ExamRegistration() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }

    public Examination getExamination() { return examination; }
    public void setExamination(Examination examination) { this.examination = examination; }

    public LocalDateTime getRegistrationDate() { return registrationDate; }
    public void setRegistrationDate(LocalDateTime registrationDate) { this.registrationDate = registrationDate; }

    public RegistrationStatus getStatus() { return status; }
    public void setStatus(RegistrationStatus status) { this.status = status; }

    public BigDecimal getTotalFee() { return totalFee; }
    public void setTotalFee(BigDecimal totalFee) { this.totalFee = totalFee; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public LocalDateTime getReviewedAt() { return reviewedAt; }
    public void setReviewedAt(LocalDateTime reviewedAt) { this.reviewedAt = reviewedAt; }

    public List<RegistrationSubject> getRegistrationSubjects() { return registrationSubjects; }
    public void setRegistrationSubjects(List<RegistrationSubject> registrationSubjects) { this.registrationSubjects = registrationSubjects; }

    public HallTicket getHallTicket() { return hallTicket; }
    public void setHallTicket(HallTicket hallTicket) { this.hallTicket = hallTicket; }
}
