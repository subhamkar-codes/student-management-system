package com.project1.StudentManagement.service.impl;

import com.project1.StudentManagement.dto.StudentDTO;
import com.project1.StudentManagement.model.Students;
import com.project1.StudentManagement.repository.StudentRepository;
import com.project1.StudentManagement.service.StudentService;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@Transactional
public class StudentServiceImpl implements StudentService {

    private static final Logger log = LoggerFactory.getLogger(StudentServiceImpl.class);

    private final StudentRepository studentRepository;
    private final ModelMapper modelMapper;

    public StudentServiceImpl(StudentRepository studentRepository, ModelMapper modelMapper) {
        this.studentRepository = studentRepository;
        this.modelMapper = modelMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<StudentDTO> getStudents(String keyword, String status, Pageable pageable) {
        String normalizedKeyword = (keyword == null) ? "" : keyword.trim();
        Boolean activeFilter = parseStatus(status);

        Page<Students> page = studentRepository.searchAndFilter(normalizedKeyword, activeFilter, pageable);
        return page.map(this::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentDTO getStudentById(Long id) {
        Students student = findStudentEntityById(id);
        return toDto(student);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentDTO getStudentByRegistrationNumber(String registrationNumber) {
        String normalizedRegNo = normalizeRegNumber(registrationNumber);
        if (normalizedRegNo == null || normalizedRegNo.isEmpty()) {
            throw new IllegalArgumentException("Registration number is required");
        }

        Students student = studentRepository.findByRegistrationNumberIgnoreCase(normalizedRegNo)
                .orElseThrow(() -> new IllegalArgumentException("Student not found with registration number: " + normalizedRegNo));
        return toDto(student);
    }

    @Override
    public StudentDTO createStudent(StudentDTO studentDTO) {
        StudentDTO normalized = normalizeDto(studentDTO);

        if (studentRepository.existsByRegistrationNumberIgnoreCase(normalized.getRegistrationNumber())) {
            throw new IllegalArgumentException("A student with registration number '" + normalized.getRegistrationNumber() + "' already exists");
        }

        if (studentRepository.existsByEmailIgnoreCase(normalized.getEmail())) {
            throw new IllegalArgumentException("A student with email '" + normalized.getEmail() + "' already exists");
        }

        Students entity = new Students();
        applyNormalizedFields(entity, normalized);

        Students saved = studentRepository.save(entity);
        log.info("Created student id={} with registrationNumber={}", saved.getId(), saved.getRegistrationNumber());
        return toDto(saved);
    }

    @Override
    public StudentDTO updateStudent(Long id, StudentDTO studentDTO) {
        Students existing = findStudentEntityById(id);
        StudentDTO normalized = normalizeDto(studentDTO);

        if (studentRepository.existsByRegistrationNumberIgnoreCaseAndIdNot(normalized.getRegistrationNumber(), id)) {
            throw new IllegalArgumentException("Another student already uses registration number '" + normalized.getRegistrationNumber() + "'");
        }

        if (studentRepository.existsByEmailIgnoreCaseAndIdNot(normalized.getEmail(), id)) {
            throw new IllegalArgumentException("Another student already uses email '" + normalized.getEmail() + "'");
        }

        applyNormalizedFields(existing, normalized);

        Students updated = studentRepository.save(existing);
        log.info("Updated student id={} with registrationNumber={}", updated.getId(), updated.getRegistrationNumber());
        return toDto(updated);
    }

    @Override
    public void deleteStudent(Long id) {
        Students existing = findStudentEntityById(id);
        studentRepository.delete(existing);
        log.info("Deleted student id={} with registrationNumber={}", existing.getId(), existing.getRegistrationNumber());
    }

    private Students findStudentEntityById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Student not found with id: " + id));
    }

    private StudentDTO toDto(Students entity) {
        return modelMapper.map(entity, StudentDTO.class);
    }

    private void applyNormalizedFields(Students target, StudentDTO source) {
        target.setStudentName(source.getStudentName());
        target.setRegistrationNumber(source.getRegistrationNumber());
        target.setEmail(source.getEmail());
        target.setPhone(source.getPhone());
        target.setProgram(source.getProgram());
        target.setSemester(source.getSemester());
        target.setAddress(source.getAddress());
        target.setActive(source.isActive());
    }

    private StudentDTO normalizeDto(StudentDTO source) {
        if (source == null) {
            throw new IllegalArgumentException("Student details must not be null");
        }

        StudentDTO copy = new StudentDTO();
        copy.setId(source.getId());
        copy.setStudentName(trimToNull(source.getStudentName()));
        copy.setRegistrationNumber(normalizeRegNumber(source.getRegistrationNumber()));
        copy.setEmail(normalizeEmail(source.getEmail()));
        copy.setPhone(trimToNull(source.getPhone()));
        copy.setProgram(trimToNull(source.getProgram()));
        copy.setSemester(trimToNull(source.getSemester()));
        copy.setAddress(trimToNull(source.getAddress()));
        copy.setActive(source.isActive());
        return copy;
    }

    private String normalizeRegNumber(String regNo) {
        String trimmed = trimToNull(regNo);
        return (trimmed == null) ? null : trimmed.toUpperCase(Locale.ROOT);
    }

    private String normalizeEmail(String email) {
        String trimmed = trimToNull(email);
        return (trimmed == null) ? null : trimmed.toLowerCase(Locale.ROOT);
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private Boolean parseStatus(String status) {
        if (status == null || status.isBlank() || "ALL".equalsIgnoreCase(status.trim())) {
            return null;
        }
        if ("ACTIVE".equalsIgnoreCase(status.trim()) || "TRUE".equalsIgnoreCase(status.trim())) {
            return Boolean.TRUE;
        }
        if ("INACTIVE".equalsIgnoreCase(status.trim()) || "FALSE".equalsIgnoreCase(status.trim())) {
            return Boolean.FALSE;
        }
        return null;
    }
}