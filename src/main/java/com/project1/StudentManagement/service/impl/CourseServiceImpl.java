package com.project1.StudentManagement.service.impl;

import com.project1.StudentManagement.dto.CourseDTO;
import com.project1.StudentManagement.model.Courses;
import com.project1.StudentManagement.repository.CourseRepository;
import com.project1.StudentManagement.service.CourseService;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CourseServiceImpl implements CourseService {

    private static final Logger log = LoggerFactory.getLogger(CourseServiceImpl.class);

    private final CourseRepository courseRepository;
    private final ModelMapper modelMapper;

    public CourseServiceImpl(CourseRepository courseRepository, ModelMapper modelMapper) {
        this.courseRepository = courseRepository;
        this.modelMapper = modelMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseDTO> getAllCourses() {
        log.debug("Retrieving all courses from database");
        List<CourseDTO> courses = courseRepository.findAll()
                .stream()
                .map(this::toDTO)
                .toList();
        log.debug("Retrieved {} courses", courses.size());
        return courses;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CourseDTO> searchCourses(String keyword, Boolean active, Pageable pageable) {
        String normalizedKeyword = (keyword == null || keyword.isBlank()) ? null : keyword.trim();
        log.debug("Searching courses with keyword: '{}', active: {}, page: {}, size: {}",
                normalizedKeyword, active, pageable.getPageNumber(), pageable.getPageSize());

        Page<CourseDTO> result = courseRepository.searchCourses(normalizedKeyword, active, pageable)
                .map(this::toDTO);

        log.debug("Found {} courses on page {} of {}",
                result.getNumberOfElements(), result.getNumber() + 1, Math.max(result.getTotalPages(), 1));
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public CourseDTO getCourseById(Long id) {
        log.debug("Fetching course by id: {}", id);
        return toDTO(findCourseEntityById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Long getCourseIdByCode(String courseCode) {
        String normalizedCode = normalizeCourseCode(courseCode);
        log.debug("Looking up course id by normalized code: {}", normalizedCode);
        return courseRepository.findByCourseCode(normalizedCode)
                .map(Courses::getId)
                .orElseThrow(() -> {
                    log.warn("Course not found with code: {}", normalizedCode);
                    return new IllegalArgumentException("Course not found with code: " + normalizedCode);
                });
    }

    @Override
    public CourseDTO createCourse(CourseDTO courseDTO) {
        String normalizedCode = normalizeCourseCode(courseDTO.getCourseCode());
        log.debug("Attempting to create course with normalized code: {}", normalizedCode);

        if (courseRepository.existsByCourseCode(normalizedCode)) {
            log.warn("Duplicate course code rejected on create: {}", normalizedCode);
            throw new IllegalArgumentException("Course code already exists: " + normalizedCode);
        }

        Courses course = modelMapper.map(courseDTO, Courses.class);
        applyNormalizedFields(course, courseDTO, normalizedCode);

        Courses saved = courseRepository.save(course);
        log.info("Saved new course with id: {} and code: {}", saved.getId(), saved.getCourseCode());
        return toDTO(saved);
    }

    @Override
    public CourseDTO updateCourse(Long id, CourseDTO courseDTO) {
        log.debug("Attempting to update course with id: {}", id);
        Courses existing = findCourseEntityById(id);
        Long managedId = existing.getId();
        String normalizedCode = normalizeCourseCode(courseDTO.getCourseCode());

        if (courseRepository.existsByCourseCodeAndIdNot(normalizedCode, id)) {
            log.warn("Duplicate course code rejected on update (id: {}, code: {})", id, normalizedCode);
            throw new IllegalArgumentException("Course code already exists: " + normalizedCode);
        }

        modelMapper.map(courseDTO, existing);
        existing.setId(managedId);
        applyNormalizedFields(existing, courseDTO, normalizedCode);

        Courses updated = courseRepository.save(existing);
        log.info("Updated course with id: {} and code: {}", updated.getId(), updated.getCourseCode());
        return toDTO(updated);
    }

    @Override
    public void deleteCourseById(Long id) {
        log.debug("Attempting to delete course with id: {}", id);
        Courses existing = findCourseEntityById(id);
        courseRepository.delete(existing);
        log.info("Deleted course with id: {} and code: {}", existing.getId(), existing.getCourseCode());
    }

    private Courses findCourseEntityById(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Course not found with id: {}", id);
                    return new IllegalArgumentException("Course not found with id: " + id);
                });
    }

    private CourseDTO toDTO(Courses course) {
        return modelMapper.map(course, CourseDTO.class);
    }

    private String normalizeCourseCode(String courseCode) {
        if (courseCode == null || courseCode.isBlank()) {
            log.warn("Blank or null course code provided");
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