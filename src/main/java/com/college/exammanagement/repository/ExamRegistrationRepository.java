package com.college.exammanagement.repository;

import com.college.exammanagement.entity.ExamRegistration;
import com.college.exammanagement.entity.RegistrationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ExamRegistrationRepository extends JpaRepository<ExamRegistration, Long> {

    boolean existsByStudentIdAndExaminationId(Long studentId, Long examinationId);

    long countByStatus(RegistrationStatus status);

    @Query("SELECT DISTINCT r FROM ExamRegistration r " +
           "JOIN FETCH r.student s " +
           "JOIN FETCH s.department " +
           "JOIN FETCH r.examination " +
           "LEFT JOIN FETCH r.hallTicket " +
           "ORDER BY r.registrationDate DESC")
    List<ExamRegistration> findAllWithDetails();

    @Query("SELECT DISTINCT r FROM ExamRegistration r " +
           "JOIN FETCH r.student s " +
           "JOIN FETCH s.department " +
           "JOIN FETCH r.examination " +
           "LEFT JOIN FETCH r.hallTicket " +
           "WHERE (:deptId IS NULL OR s.department.id = :deptId) " +
           "AND (:status IS NULL OR r.status = :status) " +
           "AND (:examId IS NULL OR r.examination.id = :examId) " +
           "AND (:keyword IS NULL OR :keyword = '' OR LOWER(s.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(s.registerNumber) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "ORDER BY r.registrationDate DESC")
    List<ExamRegistration> searchAndFilter(@Param("deptId") Long deptId,
                                           @Param("status") RegistrationStatus status,
                                           @Param("examId") Long examId,
                                           @Param("keyword") String keyword);

    @Query("SELECT DISTINCT r FROM ExamRegistration r " +
           "JOIN FETCH r.student s " +
           "JOIN FETCH s.department " +
           "JOIN FETCH r.examination " +
           "LEFT JOIN FETCH r.hallTicket " +
           "WHERE s.id = :studentId " +
           "ORDER BY r.registrationDate DESC")
    List<ExamRegistration> findByStudentIdWithDetails(@Param("studentId") Long studentId);

    @Query("SELECT r FROM ExamRegistration r " +
           "JOIN FETCH r.student s " +
           "JOIN FETCH s.department " +
           "JOIN FETCH r.examination " +
           "LEFT JOIN FETCH r.hallTicket " +
           "WHERE r.id = :id")
    Optional<ExamRegistration> findByIdWithDetails(@Param("id") Long id);

    @Query("SELECT DISTINCT r FROM ExamRegistration r " +
           "JOIN FETCH r.student s " +
           "JOIN FETCH s.department " +
           "JOIN FETCH r.examination " +
           "LEFT JOIN FETCH r.hallTicket " +
           "WHERE r.status = com.college.exammanagement.entity.RegistrationStatus.APPROVED")
    List<ExamRegistration> findAllApprovedWithDetails();
}
