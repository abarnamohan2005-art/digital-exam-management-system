package com.college.exammanagement.repository;

import com.college.exammanagement.entity.Examination;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExaminationRepository extends JpaRepository<Examination, Long> {
    List<Examination> findAllByOrderByRegistrationStartDateDesc();
    List<Examination> findByPublishedTrueAndSemesterOrderByRegistrationStartDateDesc(Integer semester);
    List<Examination> findByPublishedTrueOrderByRegistrationStartDateAsc();
    List<Examination> findTop5ByPublishedTrueOrderByRegistrationEndDateAsc();
}
