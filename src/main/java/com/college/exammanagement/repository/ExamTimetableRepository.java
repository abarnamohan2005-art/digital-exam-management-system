package com.college.exammanagement.repository;

import com.college.exammanagement.entity.ExamTimetable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ExamTimetableRepository extends JpaRepository<ExamTimetable, Long> {

    @Query("SELECT t FROM ExamTimetable t JOIN FETCH t.department JOIN FETCH t.subject " +
           "WHERE (:deptId IS NULL OR t.department.id = :deptId) " +
           "AND (:semester IS NULL OR t.semester = :semester) " +
           "ORDER BY t.examDate ASC, t.startTime ASC")
    List<ExamTimetable> findByFilter(@Param("deptId") Long deptId, @Param("semester") Integer semester);

    @Query("SELECT t FROM ExamTimetable t JOIN FETCH t.department JOIN FETCH t.subject " +
           "WHERE t.department.id = :deptId AND t.semester = :semester AND t.published = true " +
           "ORDER BY t.examDate ASC, t.startTime ASC")
    List<ExamTimetable> findPublishedByDepartmentAndSemester(@Param("deptId") Long deptId, @Param("semester") Integer semester);

    @Query("SELECT t FROM ExamTimetable t JOIN FETCH t.department JOIN FETCH t.subject " +
           "WHERE t.department.id = :deptId AND t.semester = :semester " +
           "ORDER BY t.examDate ASC, t.startTime ASC")
    List<ExamTimetable> findByDepartmentIdAndSemester(@Param("deptId") Long deptId, @Param("semester") Integer semester);

    @Query("SELECT t FROM ExamTimetable t JOIN FETCH t.department JOIN FETCH t.subject WHERE t.id = :id")
    Optional<ExamTimetable> findByIdWithDetails(@Param("id") Long id);

    Optional<ExamTimetable> findFirstBySubjectIdAndPublishedTrue(Long subjectId);
}
