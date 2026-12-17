package com.college.exammanagement.repository;

import com.college.exammanagement.entity.Subject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SubjectRepository extends JpaRepository<Subject, Long> {

    @Query("SELECT s FROM Subject s JOIN FETCH s.department ORDER BY s.department.code ASC, s.semester ASC, s.subjectCode ASC")
    List<Subject> findAllWithDepartment();

    @Query("SELECT s FROM Subject s JOIN FETCH s.department WHERE s.id = :id")
    Subject findByIdWithDepartment(@Param("id") Long id);

    @Query("SELECT s FROM Subject s JOIN FETCH s.department " +
           "WHERE (:deptId IS NULL OR s.department.id = :deptId) " +
           "AND (:semester IS NULL OR s.semester = :semester) " +
           "AND (:keyword IS NULL OR :keyword = '' OR LOWER(s.subjectCode) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(s.subjectName) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "ORDER BY s.department.code ASC, s.semester ASC, s.subjectCode ASC")
    List<Subject> searchAndFilter(@Param("deptId") Long deptId,
                                  @Param("semester") Integer semester,
                                  @Param("keyword") String keyword);

    @Query("SELECT s FROM Subject s JOIN FETCH s.department WHERE s.department.id = :deptId AND s.semester = :semester ORDER BY s.subjectCode ASC")
    List<Subject> findByDepartmentIdAndSemester(@Param("deptId") Long deptId, @Param("semester") Integer semester);

    boolean existsBySubjectCodeIgnoreCase(String subjectCode);
    long countByDepartmentId(Long departmentId);
}
