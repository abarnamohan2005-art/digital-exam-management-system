package com.college.exammanagement.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "registration_subjects")
public class RegistrationSubject {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exam_registration_id", nullable = false)
    private ExamRegistration examRegistration;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;

    public RegistrationSubject() {}

    public RegistrationSubject(ExamRegistration examRegistration, Subject subject) {
        this.examRegistration = examRegistration;
        this.subject = subject;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public ExamRegistration getExamRegistration() { return examRegistration; }
    public void setExamRegistration(ExamRegistration examRegistration) { this.examRegistration = examRegistration; }

    public Subject getSubject() { return subject; }
    public void setSubject(Subject subject) { this.subject = subject; }
}
