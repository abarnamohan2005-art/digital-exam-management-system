package com.college.exammanagement.repository;

import com.college.exammanagement.entity.StudentNotification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface StudentNotificationRepository extends JpaRepository<StudentNotification, Long> {

    @Query("SELECT sn FROM StudentNotification sn " +
           "JOIN FETCH sn.notification n " +
           "WHERE sn.student.id = :studentId AND n.published = true " +
           "ORDER BY sn.deliveredAt DESC")
    List<StudentNotification> findByStudentIdWithNotification(@Param("studentId") Long studentId);

    @Query("SELECT sn FROM StudentNotification sn " +
           "JOIN FETCH sn.notification n " +
           "WHERE sn.id = :id AND sn.student.id = :studentId")
    Optional<StudentNotification> findByIdAndStudentId(@Param("id") Long id, @Param("studentId") Long studentId);

    @Query("SELECT COUNT(sn) FROM StudentNotification sn " +
           "WHERE sn.student.id = :studentId AND sn.isRead = false AND sn.notification.published = true")
    long countUnreadByStudentId(@Param("studentId") Long studentId);

    boolean existsByNotificationIdAndStudentId(Long notificationId, Long studentId);
}
