package com.college.exammanagement.repository;

import com.college.exammanagement.entity.HallTicket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface HallTicketRepository extends JpaRepository<HallTicket, Long> {

    @Query("SELECT h FROM HallTicket h " +
           "JOIN FETCH h.student s " +
           "JOIN FETCH s.department " +
           "JOIN FETCH h.examination " +
           "JOIN FETCH h.examRegistration " +
           "ORDER BY h.generatedAt DESC")
    List<HallTicket> findAllWithDetails();

    @Query("SELECT h FROM HallTicket h " +
           "JOIN FETCH h.student s " +
           "JOIN FETCH s.department " +
           "JOIN FETCH h.examination " +
           "JOIN FETCH h.examRegistration " +
           "WHERE h.id = :id")
    Optional<HallTicket> findByIdWithDetails(@Param("id") Long id);

    @Query("SELECT h FROM HallTicket h " +
           "JOIN FETCH h.student s " +
           "JOIN FETCH s.department " +
           "JOIN FETCH h.examination " +
           "JOIN FETCH h.examRegistration " +
           "WHERE s.id = :studentId AND h.published = true " +
           "ORDER BY h.generatedAt DESC")
    List<HallTicket> findPublishedByStudentId(@Param("studentId") Long studentId);

    Optional<HallTicket> findByExamRegistrationId(Long examRegistrationId);
    boolean existsByExamRegistrationId(Long examRegistrationId);
}
