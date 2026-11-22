package com.project1.StudentManagement.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class CourseDTO {

    private Long id;

    @NotBlank(message = "Course name is required")
    @Size(max = 150, message = "Course name must be at most 150 characters")
    private String courseName;

    @NotBlank(message = "Course code is required")
    @Size(max = 50, message = "Course code must be at most 50 characters")
    private String courseCode;

    @Size(max = 100, message = "Duration must be at most 100 characters")
    private String duration;

    private boolean active = true;

    @NotNull(message = "Fee is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Fee cannot be negative")
    private BigDecimal fee;

    @Size(max = 1000, message = "Description must be at most 1000 characters")
    private String description;

    public CourseDTO() {
    }

    public CourseDTO(Long id, String courseName, String courseCode, String duration,
                     boolean active, BigDecimal fee, String description) {
        this.id = id;
        this.courseName = courseName;
        this.courseCode = courseCode;
        this.duration = duration;
        this.active = active;
        this.fee = fee;
        this.description = description;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public BigDecimal getFee() {
        return fee;
    }

    public void setFee(BigDecimal fee) {
        this.fee = fee;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}