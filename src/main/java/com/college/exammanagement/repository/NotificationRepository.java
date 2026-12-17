package com.college.exammanagement.repository;

import com.college.exammanagement.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    @Query("SELECT n FROM Notification n " +
           "LEFT JOIN FETCH n.targetDepartment " +
           "LEFT JOIN FETCH n.targetStudent " +
           "ORDER BY n.createdAt DESC")
    List<Notification> findAllWithTargets();

    @Query("SELECT n FROM Notification n " +
           "LEFT JOIN FETCH n.targetDepartment " +
           "LEFT JOIN FETCH n.targetStudent " +
           "WHERE n.id = :id")
    Optional<Notification> findByIdWithTargets(@Param("id") Long id);

    List<Notification> findTop5ByOrderByCreatedAtDesc();
}
