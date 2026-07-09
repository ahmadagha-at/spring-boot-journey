package at.ahmad.springprojects.service;

import at.ahmad.springprojects.dto.*;
import at.ahmad.springprojects.exception.ClassRoomNotFoundException;
import at.ahmad.springprojects.model.ClassRoom;
import at.ahmad.springprojects.model.Student;
import at.ahmad.springprojects.model.TeachingAssignment;
import at.ahmad.springprojects.repository.ClassRoomRepository;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ClassRoomService {

    private final ClassRoomRepository classRoomRepository;

    public ClassRoomService(ClassRoomRepository classRoomRepository) {
        this.classRoomRepository = classRoomRepository;
    }

    public List<ClassRoomResponseDto> findAll() {
        return classRoomRepository.findAll().stream()
                .map(this::toResponseDto)
                .collect(Collectors.toList());
    }

    public ClassRoomResponseDto findById(Long id) {
        ClassRoom classRoom = classRoomRepository.findById(id)
                .orElseThrow(() -> new ClassRoomNotFoundException(id));
        return toResponseDto(classRoom);
    }

    public ClassRoomResponseDto create(CreateClassRoomDto dto) {
        if (classRoomRepository.existsByName(dto.getName())) {
            throw new IllegalStateException("ClassRoom with name '" + dto.getName() + "' already exists");
        }

        ClassRoom classRoom = new ClassRoom();
        classRoom.setName(dto.getName());

        ClassRoom saved = classRoomRepository.save(classRoom);
        return toResponseDto(saved);
    }

    public ClassRoomResponseDto update(Long id, UpdateClassRoomDto dto) {
        ClassRoom classRoom = classRoomRepository.findById(id)
                .orElseThrow(() -> new ClassRoomNotFoundException(id));

        if (!classRoom.getName().equals(dto.getName()) && classRoomRepository.existsByName(dto.getName())) {
            throw new IllegalStateException("ClassRoom with name '" + dto.getName() + "' already exists");
        }

        classRoom.setName(dto.getName());
        ClassRoom saved = classRoomRepository.save(classRoom);
        return toResponseDto(saved);
    }

    public void delete(Long id) {
        ClassRoom classRoom = classRoomRepository.findById(id)
                .orElseThrow(() -> new ClassRoomNotFoundException(id));

        // Prevent deletion if students are assigned
        if (classRoom.getStudents() != null && !classRoom.getStudents().isEmpty()) {
            throw new IllegalStateException(
                    "Cannot delete ClassRoom '" + classRoom.getName() + "' because it still has "
                            + classRoom.getStudents().size() + " students assigned. Remove the students first.");
        }

        // Prevent deletion if teaching assignments exist
        if (classRoom.getTeachingAssignments() != null && !classRoom.getTeachingAssignments().isEmpty()) {
            throw new IllegalStateException(
                    "Cannot delete ClassRoom '" + classRoom.getName() + "' because it still has "
                            + classRoom.getTeachingAssignments().size() + " teaching assignments. Remove them first.");
        }

        classRoomRepository.deleteById(id);
    }

    public List<StudentResponseDto> getStudentsByClassRoomId(Long id) {
        ClassRoom classRoom = classRoomRepository.findById(id)
                .orElseThrow(() -> new ClassRoomNotFoundException(id));

        List<Student> students = classRoom.getStudents();
        if (students == null) return Collections.emptyList();

        return students.stream().map(student -> {
            StudentResponseDto dto = new StudentResponseDto();
            dto.setId(student.getId());
            dto.setFirstName(student.getFirstName());
            dto.setLastName(student.getLastName());
            dto.setEmail(student.getEmail());
            dto.setBirthDate(student.getBirthDate());
            dto.setClassRoomName(classRoom.getName());
            return dto;
        }).collect(Collectors.toList());
    }

    public List<TeachingAssignmentResponseDto> getAssignmentsByClassRoomId(Long id) {
        ClassRoom classRoom = classRoomRepository.findById(id)
                .orElseThrow(() -> new ClassRoomNotFoundException(id));

        List<TeachingAssignment> assignments = classRoom.getTeachingAssignments();
        if (assignments == null) return Collections.emptyList();

        return assignments.stream().map(assignment -> {
            TeachingAssignmentResponseDto dto = new TeachingAssignmentResponseDto();
            dto.setId(assignment.getId());
            dto.setTeacherName(assignment.getTeacher().getFirstName() + " " + assignment.getTeacher().getLastName());
            dto.setClassRoomName(classRoom.getName());
            dto.setSubjectName(assignment.getSubject().getName());
            return dto;
        }).collect(Collectors.toList());
    }

    private ClassRoomResponseDto toResponseDto(ClassRoom classRoom) {
        ClassRoomResponseDto dto = new ClassRoomResponseDto();
        dto.setId(classRoom.getId());
        dto.setName(classRoom.getName());
        return dto;
    }
}
