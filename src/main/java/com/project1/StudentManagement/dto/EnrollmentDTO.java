package com.project1.StudentManagement.dto;

import java.time.LocalDateTime;

public class EnrollmentDTO {

    private Long id;
    private Long studentId;
    private String studentName;
    private String program;
    private Long courseId;
    private String courseCode;
    private String courseName;
    private String term;
    private String status;
    private String grade;
    private LocalDateTime enrolledAt;

    public EnrollmentDTO() {
    }

    public EnrollmentDTO(Long id,
                         Long studentId,
                         String studentName,
                         String program,
                         Long courseId,
                         String courseCode,
                         String courseName,
                         String term,
                         String status,
                         String grade,
                         LocalDateTime enrolledAt) {
        this.id = id;
        this.studentId = studentId;
        this.studentName = studentName;
        this.program = program;
        this.courseId = courseId;
        this.courseCode = courseCode;
        this.courseName = courseName;
        this.term = term;
        this.status = status;
        this.grade = grade;
        this.enrolledAt = enrolledAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getProgram() {
        return program;
    }

    public void setProgram(String program) {
        this.program = program;
    }

    public Long getCourseId() {
        return courseId;
    }

    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public String getTerm() {
        return term;
    }

    public void setTerm(String term) {
        this.term = term;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public LocalDateTime getEnrolledAt() {
        return enrolledAt;
    }

    public void setEnrolledAt(LocalDateTime enrolledAt) {
        this.enrolledAt = enrolledAt;
    }
}