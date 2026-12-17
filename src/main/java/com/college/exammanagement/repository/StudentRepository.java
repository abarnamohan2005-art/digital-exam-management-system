package com.college.exammanagement.repository;

import com.college.exammanagement.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {

    @Query("SELECT s FROM Student s JOIN FETCH s.department JOIN FETCH s.user WHERE s.registerNumber = :registerNumber")
    Optional<Student> findByRegisterNumberWithDetails(@Param("registerNumber") String registerNumber);

    Optional<Student> findByRegisterNumberIgnoreCase(String registerNumber);

    @Query("SELECT s FROM Student s JOIN FETCH s.department JOIN FETCH s.user WHERE UPPER(s.user.username) = UPPER(:username)")
    Optional<Student> findByUsernameWithDetails(@Param("username") String username);

    @Query("SELECT s FROM Student s JOIN FETCH s.department JOIN FETCH s.user WHERE s.id = :id")
    Optional<Student> findByIdWithDetails(@Param("id") Long id);

    @Query("SELECT s FROM Student s JOIN FETCH s.department LEFT JOIN FETCH s.user ORDER BY s.registerNumber ASC")
    List<Student> findAllWithDetails();

    @Query("SELECT s FROM Student s JOIN FETCH s.department LEFT JOIN FETCH s.user WHERE s.user IS NULL")
    List<Student> findUnlinkedStudents();

    @Query("SELECT s FROM Student s JOIN FETCH s.department LEFT JOIN FETCH s.user " +
           "WHERE (:keyword IS NULL OR :keyword = '' OR LOWER(s.name) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(s.registerNumber) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:deptId IS NULL OR s.department.id = :deptId) " +
           "AND (:semester IS NULL OR s.semester = :semester) " +
           "ORDER BY s.registerNumber ASC")
    List<Student> searchAndFilter(@Param("keyword") String keyword,
                                  @Param("deptId") Long deptId,
                                  @Param("semester") Integer semester);

    List<Student> findByActiveTrue();
    List<Student> findByDepartmentIdAndActiveTrue(Long departmentId);
    List<Student> findBySemesterAndActiveTrue(Integer semester);
    List<Student> findByDepartmentIdAndSemesterAndActiveTrue(Long departmentId, Integer semester);
    boolean existsByRegisterNumberIgnoreCase(String registerNumber);
    boolean existsByEmailIgnoreCase(String email);
    long countByDepartmentId(Long departmentId);
}
