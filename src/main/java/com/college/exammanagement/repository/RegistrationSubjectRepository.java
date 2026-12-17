package com.college.exammanagement.repository;

import com.college.exammanagement.entity.RegistrationSubject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RegistrationSubjectRepository extends JpaRepository<RegistrationSubject, Long> {

    @Query("SELECT rs FROM RegistrationSubject rs JOIN FETCH rs.subject s JOIN FETCH s.department WHERE rs.examRegistration.id = :regId ORDER BY s.subjectCode ASC")
    List<RegistrationSubject> findByExamRegistrationIdWithSubject(@Param("regId") Long regId);

    @Query("SELECT rs FROM RegistrationSubject rs JOIN FETCH rs.subject s WHERE rs.examRegistration.id IN :regIds ORDER BY s.subjectCode ASC")
    List<RegistrationSubject> findByExamRegistrationIdInWithSubject(@Param("regIds") List<Long> regIds);
}
