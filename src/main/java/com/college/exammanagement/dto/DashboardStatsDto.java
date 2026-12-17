package com.college.exammanagement.dto;

public class DashboardStatsDto {
    private long totalStudents;
    private long totalDepartments;
    private long totalSubjects;
    private long totalExaminations;
    private long totalRegistrations;
    private long pendingRegistrations;
    private long approvedRegistrations;
    private long publishedHallTickets;

    public long getTotalStudents() { return totalStudents; }
    public void setTotalStudents(long totalStudents) { this.totalStudents = totalStudents; }

    public long getTotalDepartments() { return totalDepartments; }
    public void setTotalDepartments(long totalDepartments) { this.totalDepartments = totalDepartments; }

    public long getTotalSubjects() { return totalSubjects; }
    public void setTotalSubjects(long totalSubjects) { this.totalSubjects = totalSubjects; }

    public long getTotalExaminations() { return totalExaminations; }
    public void setTotalExaminations(long totalExaminations) { this.totalExaminations = totalExaminations; }

    public long getTotalRegistrations() { return totalRegistrations; }
    public void setTotalRegistrations(long totalRegistrations) { this.totalRegistrations = totalRegistrations; }

    public long getPendingRegistrations() { return pendingRegistrations; }
    public void setPendingRegistrations(long pendingRegistrations) { this.pendingRegistrations = pendingRegistrations; }

    public long getApprovedRegistrations() { return approvedRegistrations; }
    public void setApprovedRegistrations(long approvedRegistrations) { this.approvedRegistrations = approvedRegistrations; }

    public long getPublishedHallTickets() { return publishedHallTickets; }
    public void setPublishedHallTickets(long publishedHallTickets) { this.publishedHallTickets = publishedHallTickets; }
}
