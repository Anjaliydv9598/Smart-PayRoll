package com.school.management.student.dto;

import java.util.List;

public record StudentExaminationResponse(
        String academicSession,
        ResultSummary summary,
        List<UpcomingExamItem> upcomingExams,
        List<SubjectResultItem> subjectResults
) {
    public record ResultSummary(
            String examTerm,
            int totalSubjects,
            double totalMaxMarks,
            double totalMarksObtained,
            double overallPercentage,
            String overallGrade,
            String resultStatus
    ) {}

    public record UpcomingExamItem(
            Long id,
            String examTerm,
            String subjectName,
            String isoDate,
            String dayOfMonth,
            String monthShort,
            String timeSlot,
            String roomNumber,
            String status
    ) {}

    public record SubjectResultItem(
            Long id,
            String examTerm,
            String subjectName,
            double maxMarks,
            double marksObtained,
            double percentage,
            String grade,
            String remarks
    ) {}
}