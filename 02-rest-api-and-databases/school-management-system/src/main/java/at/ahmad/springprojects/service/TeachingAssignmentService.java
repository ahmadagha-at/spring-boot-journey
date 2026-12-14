package at.ahmad.springprojects.service;

import at.ahmad.springprojects.dto.*;
import at.ahmad.springprojects.exception.ClassRoomNotFoundException;
import at.ahmad.springprojects.exception.SubjectNotFoundException;
import at.ahmad.springprojects.exception.TeacherNotFoundException;
import at.ahmad.springprojects.model.ClassRoom;
import at.ahmad.springprojects.model.Subject;
import at.ahmad.springprojects.model.Teacher;
import at.ahmad.springprojects.model.TeachingAssignment;
import at.ahmad.springprojects.repository.ClassRoomRepository;
import at.ahmad.springprojects.repository.SubjectRepository;
import at.ahmad.springprojects.repository.TeacherRepository;
import at.ahmad.springprojects.repository.TeachingAssignmentRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TeachingAssignmentService {

    private final TeachingAssignmentRepository assignmentRepository;
    private final TeacherRepository teacherRepository;
    private final ClassRoomRepository classRoomRepository;
    private final SubjectRepository subjectRepository;

    public TeachingAssignmentService(TeachingAssignmentRepository assignmentRepository,
                                     TeacherRepository teacherRepository,
                                     ClassRoomRepository classRoomRepository,
                                     SubjectRepository subjectRepository) {
        this.assignmentRepository = assignmentRepository;
        this.teacherRepository = teacherRepository;
        this.classRoomRepository = classRoomRepository;
        this.subjectRepository = subjectRepository;
    }

    public TeachingAssignmentResponseDto create(CreateTeachingAssignmentDto dto) {
        Teacher teacher = teacherRepository.findById(dto.getTeacherId())
                .orElseThrow(() -> new TeacherNotFoundException(dto.getTeacherId()));

        ClassRoom classRoom = classRoomRepository.findById(dto.getClassRoomId())
                .orElseThrow(() -> new ClassRoomNotFoundException(dto.getClassRoomId()));

        Subject subject = subjectRepository.findById(dto.getSubjectId())
                .orElseThrow(() -> new SubjectNotFoundException(dto.getSubjectId()));

        TeachingAssignment assignment = new TeachingAssignment();
        assignment.setTeacher(teacher);
        assignment.setClassRoom(classRoom);
        assignment.setSubject(subject);

        TeachingAssignment saved = assignmentRepository.save(assignment);
        return toResponseDto(saved);
    }

    public List<TeachingAssignmentResponseDto> findAll() {
        return assignmentRepository.findAll().stream()
                .map(this::toResponseDto)
                .collect(Collectors.toList());
    }

    public List<TeachingAssignmentResponseDto> findByTeacherId(Long teacherId) {
        if (!teacherRepository.existsById(teacherId)) {
            throw new TeacherNotFoundException(teacherId);
        }
        return assignmentRepository.findByTeacherId(teacherId).stream()
                .map(this::toResponseDto)
                .collect(Collectors.toList());
    }

    public List<TeachingAssignmentResponseDto> findByClassRoomId(Long classRoomId) {
        if (!classRoomRepository.existsById(classRoomId)) {
            throw new ClassRoomNotFoundException(classRoomId);
        }
        return assignmentRepository.findByClassRoomId(classRoomId).stream()
                .map(this::toResponseDto)
                .collect(Collectors.toList());
    }

    private TeachingAssignmentResponseDto toResponseDto(TeachingAssignment assignment) {
        TeachingAssignmentResponseDto dto = new TeachingAssignmentResponseDto();
        dto.setId(assignment.getId());
        dto.setTeacherName(assignment.getTeacher().getFirstName() + " " + assignment.getTeacher().getLastName());
        dto.setClassRoomName(assignment.getClassRoom().getName());
        dto.setSubjectName(assignment.getSubject().getName());
        return dto;
    }
}
