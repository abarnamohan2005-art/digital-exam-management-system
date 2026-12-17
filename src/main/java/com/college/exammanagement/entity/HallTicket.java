package com.college.exammanagement.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "hall_tickets")
public class HallTicket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String hallTicketNumber;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exam_registration_id", nullable = false, unique = true)
    private ExamRegistration examRegistration;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "examination_id", nullable = false)
    private Examination examination;

    @Column(nullable = false, length = 200)
    private String examCentre = "Main Academic Block, Sri Vidya Engineering College";

    @Column(nullable = false)
    private boolean published = false;

    @Column(nullable = false)
    private LocalDateTime generatedAt = LocalDateTime.now();

    private LocalDateTime publishedAt;

    public HallTicket() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getHallTicketNumber() { return hallTicketNumber; }
    public void setHallTicketNumber(String hallTicketNumber) { this.hallTicketNumber = hallTicketNumber; }

    public ExamRegistration getExamRegistration() { return examRegistration; }
    public void setExamRegistration(ExamRegistration examRegistration) { this.examRegistration = examRegistration; }

    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }

    public Examination getExamination() { return examination; }
    public void setExamination(Examination examination) { this.examination = examination; }

    public String getExamCentre() { return examCentre; }
    public void setExamCentre(String examCentre) { this.examCentre = examCentre; }

    public boolean isPublished() { return published; }
    public void setPublished(boolean published) { this.published = published; }

    public LocalDateTime getGeneratedAt() { return generatedAt; }
    public void setGeneratedAt(LocalDateTime generatedAt) { this.generatedAt = generatedAt; }

    public LocalDateTime getPublishedAt() { return publishedAt; }
    public void setPublishedAt(LocalDateTime publishedAt) { this.publishedAt = publishedAt; }
}
