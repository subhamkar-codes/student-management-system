package com.project1.StudentManagement.service.impl;

import com.project1.StudentManagement.dto.CourseDTO;
import com.project1.StudentManagement.model.Courses;
import com.project1.StudentManagement.repository.CourseRepository;
import com.project1.StudentManagement.service.CourseService;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepository;
    private final ModelMapper modelMapper;

    public CourseServiceImpl(CourseRepository courseRepository, ModelMapper modelMapper) {
        this.courseRepository = courseRepository;
        this.modelMapper = modelMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseDTO> getAllCourses() {
        return courseRepository.findAll()
                .stream()
                .map(this::toDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CourseDTO getCourseById(Long id) {
        return toDTO(findCourseEntityById(id));
    }

    @Override
    public CourseDTO createCourse(CourseDTO courseDTO) {
        String normalizedCode = normalizeCourseCode(courseDTO.getCourseCode());
        if (courseRepository.existsByCourseCode(normalizedCode)) {
            throw new IllegalArgumentException("Course code already exists: " + normalizedCode);
        }

        Courses course = modelMapper.map(courseDTO, Courses.class);
        applyNormalizedFields(course, courseDTO, normalizedCode);

        Courses saved = courseRepository.save(course);
        return toDTO(saved);
    }

    @Override
    public CourseDTO updateCourse(Long id, CourseDTO courseDTO) {
        Courses existing = findCourseEntityById(id);
        Long managedId = existing.getId();
        String normalizedCode = normalizeCourseCode(courseDTO.getCourseCode());

        if (courseRepository.existsByCourseCodeAndIdNot(normalizedCode, id)) {
            throw new IllegalArgumentException("Course code already exists: " + normalizedCode);
        }

        modelMapper.map(courseDTO, existing);
        existing.setId(managedId);
        applyNormalizedFields(existing, courseDTO, normalizedCode);

        Courses updated = courseRepository.save(existing);
        return toDTO(updated);
    }

    @Override
    public void deleteCourseById(Long id) {
        Courses existing = findCourseEntityById(id);
        courseRepository.delete(existing);
    }

    private Courses findCourseEntityById(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Course not found with id: " + id));
    }

    private CourseDTO toDTO(Courses course) {
        return modelMapper.map(course, CourseDTO.class);
    }

    private String normalizeCourseCode(String courseCode) {
        if (courseCode == null || courseCode.isBlank()) {
            throw new IllegalArgumentException("Course code must not be blank");
        }
        return courseCode.trim().toUpperCase();
    }

    private void applyNormalizedFields(Courses target, CourseDTO source, String normalizedCode) {
        target.setCourseCode(normalizedCode);
        target.setCourseName(source.getCourseName() != null ? source.getCourseName().trim() : null);
        target.setDuration(source.getDuration() != null ? source.getDuration().trim() : null);
        target.setDescription(source.getDescription() != null ? source.getDescription().trim() : null);
        target.setActive(source.isActive());
    }
}