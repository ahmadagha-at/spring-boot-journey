package at.ahmad.springprojects.service;

import at.ahmad.springprojects.dto.*;
import at.ahmad.springprojects.exception.EmailAlreadyExistsException;
import at.ahmad.springprojects.exception.InvalidPersonIdException;
import at.ahmad.springprojects.exception.TeacherNotFoundException;
import at.ahmad.springprojects.model.Teacher;
import at.ahmad.springprojects.model.TeachingAssignment;
import at.ahmad.springprojects.repository.TeacherRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class TeacherService {

    private final TeacherRepository teacherRepository;

    public TeacherService(TeacherRepository teacherRepository) {
        this.teacherRepository = teacherRepository;
    }

    public List<TeacherResponseDto> findAll() {
        return teacherRepository.findAll().stream()
                .map(this::toResponseDto)
                .collect(Collectors.toList());
    }

    public TeacherResponseDto findById(Long id) {
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new TeacherNotFoundException(id));
        return toResponseDto(teacher);
    }

    public TeacherResponseDto create(CreateTeacherDto dto) {
        if (teacherRepository.existsByEmail(dto.getEmail())) {
            throw new EmailAlreadyExistsException(dto.getEmail());
        }

        Teacher teacher = new Teacher();
        teacher.setFirstName(dto.getFirstName());
        teacher.setLastName(dto.getLastName());
        teacher.setEmail(dto.getEmail());

        Teacher saved = teacherRepository.save(teacher);
        validateTeacherId(saved.getId());
        return toResponseDto(saved);
    }

    public TeacherResponseDto update(Long id, UpdateTeacherDto dto) {
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new TeacherNotFoundException(id));

        if (!teacher.getEmail().equals(dto.getEmail()) && teacherRepository.existsByEmail(dto.getEmail())) {
            throw new EmailAlreadyExistsException(dto.getEmail());
        }

        teacher.setFirstName(dto.getFirstName());
        teacher.setLastName(dto.getLastName());
        teacher.setEmail(dto.getEmail());

        Teacher saved = teacherRepository.save(teacher);
        return toResponseDto(saved);
    }

    public void delete(Long id) {
        if (!teacherRepository.existsById(id)) {
            throw new TeacherNotFoundException(id);
        }
        teacherRepository.deleteById(id);
    }

    private void validateTeacherId(Long id) {
        String idStr = String.valueOf(id);
        if (!idStr.startsWith("2")) {
            throw new InvalidPersonIdException("Teacher ID must start with 2. Got: " + id);
        }
    }

    private TeacherResponseDto toResponseDto(Teacher teacher) {
        TeacherResponseDto dto = new TeacherResponseDto();
        dto.setId(teacher.getId());
        dto.setFirstName(teacher.getFirstName());
        dto.setLastName(teacher.getLastName());
        dto.setEmail(teacher.getEmail());

        List<TeachingAssignment> assignments = teacher.getTeachingAssignments();
        if (assignments != null) {
            dto.setAssignments(assignments.stream()
                    .map(this::toAssignmentDto)
                    .collect(Collectors.toList()));
        } else {
            dto.setAssignments(Collections.emptyList());
        }

        return dto;
    }

    private TeachingAssignmentResponseDto toAssignmentDto(TeachingAssignment assignment) {
        TeachingAssignmentResponseDto dto = new TeachingAssignmentResponseDto();
        dto.setId(assignment.getId());
        dto.setTeacherName(assignment.getTeacher().getFirstName() + " " + assignment.getTeacher().getLastName());
        dto.setClassRoomName(assignment.getClassRoom().getName());
        dto.setSubjectName(assignment.getSubject().getName());
        return dto;
    }
}
