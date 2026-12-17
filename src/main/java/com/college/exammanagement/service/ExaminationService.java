package com.college.exammanagement.service;

import com.college.exammanagement.entity.Examination;
import com.college.exammanagement.repository.ExaminationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ExaminationService {

    private final ExaminationRepository examinationRepository;

    public ExaminationService(ExaminationRepository examinationRepository) {
        this.examinationRepository = examinationRepository;
    }

    @Transactional(readOnly = true)
    public List<Examination> findAll() {
        return examinationRepository.findAllByOrderByRegistrationStartDateDesc();
    }

    @Transactional(readOnly = true)
    public List<Examination> findPublishedForSemester(Integer semester) {
        return examinationRepository.findByPublishedTrueAndSemesterOrderByRegistrationStartDateDesc(semester);
    }

    @Transactional(readOnly = true)
    public Examination findById(Long id) {
        return examinationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Examination not found with ID: " + id));
    }

    @Transactional
    public Examination save(Examination examination) {
        if (examination.getRegistrationEndDate().isBefore(examination.getRegistrationStartDate())) {
            throw new IllegalArgumentException("Registration closing date cannot be before opening date.");
        }
        if (examination.getId() == null) {
            return examinationRepository.save(examination);
        } else {
            Examination existing = findById(examination.getId());
            existing.setExamName(examination.getExamName().trim());
            existing.setAcademicYear(examination.getAcademicYear().trim());
            existing.setSemester(examination.getSemester());
            existing.setRegistrationStartDate(examination.getRegistrationStartDate());
            existing.setRegistrationEndDate(examination.getRegistrationEndDate());
            existing.setExamFee(examination.getExamFee());
            existing.setPublished(examination.isPublished());
            existing.setDescription(examination.getDescription());
            return examinationRepository.save(existing);
        }
    }

    @Transactional
    public void togglePublish(Long id) {
        Examination exam = findById(id);
        exam.setPublished(!exam.isPublished());
        examinationRepository.save(exam);
    }

    @Transactional
    public void delete(Long id) {
        examinationRepository.deleteById(id);
    }
}
