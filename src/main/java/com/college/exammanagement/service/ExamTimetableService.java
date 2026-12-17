package com.college.exammanagement.service;

import com.college.exammanagement.dto.TimetableFormDto;
import com.college.exammanagement.entity.*;
import com.college.exammanagement.repository.DepartmentRepository;
import com.college.exammanagement.repository.ExamTimetableRepository;
import com.college.exammanagement.repository.SubjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

@Service
public class ExamTimetableService {

    private final ExamTimetableRepository timetableRepository;
    private final DepartmentRepository departmentRepository;
    private final SubjectRepository subjectRepository;
    private final NotificationService notificationService;

    public ExamTimetableService(ExamTimetableRepository timetableRepository,
                                DepartmentRepository departmentRepository,
                                SubjectRepository subjectRepository,
                                NotificationService notificationService) {
        this.timetableRepository = timetableRepository;
        this.departmentRepository = departmentRepository;
        this.subjectRepository = subjectRepository;
        this.notificationService = notificationService;
    }

    @Transactional(readOnly = true)
    public List<ExamTimetable> findByFilter(Long deptId, Integer semester) {
        return timetableRepository.findByFilter(deptId, semester);
    }

    @Transactional(readOnly = true)
    public List<ExamTimetable> findPublishedForStudent(Long deptId, Integer semester) {
        return timetableRepository.findPublishedByDepartmentAndSemester(deptId, semester);
    }

    @Transactional(readOnly = true)
    public ExamTimetable findById(Long id) {
        return timetableRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new IllegalArgumentException("Timetable entry not found."));
    }

    @Transactional
    public ExamTimetable save(TimetableFormDto dto) {
        if (dto.getDepartmentId() == null || dto.getSemester() == null || dto.getSubjectId() == null
                || dto.getExamDate() == null || dto.getStartTime() == null || dto.getEndTime() == null) {
            throw new IllegalArgumentException("All timetable fields are required.");
        }
        if (!dto.getEndTime().isAfter(dto.getStartTime())) {
            throw new IllegalArgumentException("End time must be after start time.");
        }

        Department dept = departmentRepository.findById(dto.getDepartmentId())
                .orElseThrow(() -> new IllegalArgumentException("Department not found."));
        Subject subject = subjectRepository.findByIdWithDepartment(dto.getSubjectId());
        if (subject == null) {
            throw new IllegalArgumentException("Subject not found.");
        }
        if (!subject.getDepartment().getId().equals(dept.getId()) || !subject.getSemester().equals(dto.getSemester())) {
            throw new IllegalArgumentException("Selected subject does not belong to the chosen department and semester.");
        }

        ExamTimetable entry = dto.getId() != null ? findById(dto.getId()) : new ExamTimetable();
        entry.setDepartment(dept);
        entry.setSemester(dto.getSemester());
        entry.setSubject(subject);
        entry.setExamDate(dto.getExamDate());
        entry.setDayOfWeek(dto.getExamDate().getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH));
        entry.setStartTime(dto.getStartTime());
        entry.setEndTime(dto.getEndTime());
        entry.setSessionName(dto.getSessionName() != null && !dto.getSessionName().isBlank()
                ? dto.getSessionName().trim()
                : (dto.getStartTime().getHour() < 12 ? "FN (Forenoon)" : "AN (Afternoon)"));
        entry.setVenue(dto.getVenue() != null && !dto.getVenue().isBlank() ? dto.getVenue().trim() : "Main Exam Hall");
        entry.setPublished(dto.isPublished());

        return timetableRepository.save(entry);
    }

    @Transactional
    public void delete(Long id) {
        timetableRepository.deleteById(id);
    }

    @Transactional
    public int publishDepartmentSemesterTimetable(Long deptId, Integer semester) {
        if (deptId == null || semester == null) {
            throw new IllegalArgumentException("Select both department and semester to publish timetable.");
        }
        List<ExamTimetable> entries = timetableRepository.findByDepartmentIdAndSemester(deptId, semester);
        if (entries.isEmpty()) {
            throw new IllegalStateException("No timetable entries exist for the selected department and semester.");
        }
        for (ExamTimetable entry : entries) {
            entry.setPublished(true);
        }
        timetableRepository.saveAll(entries);

        Department dept = departmentRepository.findById(deptId)
                .orElseThrow(() -> new IllegalArgumentException("Department not found."));

        notificationService.sendSystemNotification(
                "Examination Timetable Published - " + dept.getCode() + " (Semester " + semester + ")",
                "The examination timetable for " + dept.getName() + " - Semester " + semester
                        + " has been published. Please check your Examination Timetable page and download the PDF.",
                NotificationCategory.TIMETABLE,
                TargetType.DEPARTMENT,
                dept,
                semester,
                null
        );

        return entries.size();
    }
}
