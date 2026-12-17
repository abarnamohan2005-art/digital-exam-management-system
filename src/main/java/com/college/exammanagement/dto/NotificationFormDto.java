package com.college.exammanagement.dto;

import com.college.exammanagement.entity.NotificationCategory;
import com.college.exammanagement.entity.TargetType;

public class NotificationFormDto {
    private Long id;
    private String title;
    private String message;
    private NotificationCategory category = NotificationCategory.GENERAL;
    private TargetType targetType = TargetType.ALL_STUDENTS;
    private Long targetDepartmentId;
    private Integer targetSemester;
    private Long targetStudentId;
    private boolean published = true;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public NotificationCategory getCategory() { return category; }
    public void setCategory(NotificationCategory category) { this.category = category; }

    public TargetType getTargetType() { return targetType; }
    public void setTargetType(TargetType targetType) { this.targetType = targetType; }

    public Long getTargetDepartmentId() { return targetDepartmentId; }
    public void setTargetDepartmentId(Long targetDepartmentId) { this.targetDepartmentId = targetDepartmentId; }

    public Integer getTargetSemester() { return targetSemester; }
    public void setTargetSemester(Integer targetSemester) { this.targetSemester = targetSemester; }

    public Long getTargetStudentId() { return targetStudentId; }
    public void setTargetStudentId(Long targetStudentId) { this.targetStudentId = targetStudentId; }

    public boolean isPublished() { return published; }
    public void setPublished(boolean published) { this.published = published; }
}
