package at.ahmad.springprojects.service;

import at.ahmad.springprojects.dto.*;
import at.ahmad.springprojects.exception.ClassRoomNotFoundException;
import at.ahmad.springprojects.exception.EmailAlreadyExistsException;
import at.ahmad.springprojects.exception.InvalidPersonIdException;
import at.ahmad.springprojects.exception.StudentNotFoundException;
import at.ahmad.springprojects.model.ClassRoom;
import at.ahmad.springprojects.model.Student;
import at.ahmad.springprojects.repository.ClassRoomRepository;
import at.ahmad.springprojects.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class StudentService {

    private final StudentRepository studentRepository;
    private final ClassRoomRepository classRoomRepository;

    public StudentService(StudentRepository studentRepository, ClassRoomRepository classRoomRepository) {
        this.studentRepository = studentRepository;
        this.classRoomRepository = classRoomRepository;
    }

    public List<StudentResponseDto> findAll() {
        return studentRepository.findAll().stream()
                .map(this::toResponseDto)
                .collect(Collectors.toList());
    }

    public StudentResponseDto findById(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException(id));
        return toResponseDto(student);
    }

    public StudentResponseDto create(CreateStudentDto dto) {
        if (studentRepository.existsByEmail(dto.getEmail())) {
            throw new EmailAlreadyExistsException(dto.getEmail());
        }

        ClassRoom classRoom = classRoomRepository.findById(dto.getClassRoomId())
                .orElseThrow(() -> new ClassRoomNotFoundException(dto.getClassRoomId()));

        Student student = new Student();
        student.setFirstName(dto.getFirstName());
        student.setLastName(dto.getLastName());
        student.setEmail(dto.getEmail());
        student.setBirthDate(dto.getBirthDate());
        student.setClassRoom(classRoom);

        Student saved = studentRepository.save(student);
        validateStudentId(saved.getId());
        return toResponseDto(saved);
    }

    public StudentResponseDto update(Long id, UpdateStudentDto dto) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException(id));

        // Check email uniqueness if changed
        if (!student.getEmail().equals(dto.getEmail()) && studentRepository.existsByEmail(dto.getEmail())) {
            throw new EmailAlreadyExistsException(dto.getEmail());
        }

        ClassRoom classRoom = classRoomRepository.findById(dto.getClassRoomId())
                .orElseThrow(() -> new ClassRoomNotFoundException(dto.getClassRoomId()));

        student.setFirstName(dto.getFirstName());
        student.setLastName(dto.getLastName());
        student.setEmail(dto.getEmail());
        student.setBirthDate(dto.getBirthDate());
        student.setClassRoom(classRoom);

        Student saved = studentRepository.save(student);
        return toResponseDto(saved);
    }

    public void delete(Long id) {
        if (!studentRepository.existsById(id)) {
            throw new StudentNotFoundException(id);
        }
        studentRepository.deleteById(id);
    }

    private void validateStudentId(Long id) {
        String idStr = String.valueOf(id);
        if (!idStr.startsWith("1")) {
            throw new InvalidPersonIdException("Student ID must start with 1. Got: " + id);
        }
    }

    private StudentResponseDto toResponseDto(Student student) {
        StudentResponseDto dto = new StudentResponseDto();
        dto.setId(student.getId());
        dto.setFirstName(student.getFirstName());
        dto.setLastName(student.getLastName());
        dto.setEmail(student.getEmail());
        dto.setBirthDate(student.getBirthDate());
        dto.setClassRoomName(student.getClassRoom() != null ? student.getClassRoom().getName() : null);
        return dto;
    }
}
