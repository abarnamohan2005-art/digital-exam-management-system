package com.college.exammanagement.dto;

public class HallTicketSubjectDto {
    private String subjectCode;
    private String subjectName;
    private String subjectType;
    private String examDate;
    private String examTiming;
    private String sessionName;
    private String venue;

    public HallTicketSubjectDto(String subjectCode, String subjectName, String subjectType,
                                String examDate, String examTiming, String sessionName, String venue) {
        this.subjectCode = subjectCode;
        this.subjectName = subjectName;
        this.subjectType = subjectType;
        this.examDate = examDate;
        this.examTiming = examTiming;
        this.sessionName = sessionName;
        this.venue = venue;
    }

    public String getSubjectCode() { return subjectCode; }
    public String getSubjectName() { return subjectName; }
    public String getSubjectType() { return subjectType; }
    public String getExamDate() { return examDate; }
    public String getExamTiming() { return examTiming; }
    public String getSessionName() { return sessionName; }
    public String getVenue() { return venue; }
}
