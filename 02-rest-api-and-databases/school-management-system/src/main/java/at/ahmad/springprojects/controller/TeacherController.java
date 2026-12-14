package at.ahmad.springprojects.controller;

import at.ahmad.springprojects.dto.*;
import at.ahmad.springprojects.service.TeacherService;
import at.ahmad.springprojects.service.TeachingAssignmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/teachers")
public class TeacherController {

    private final TeacherService teacherService;
    private final TeachingAssignmentService assignmentService;

    public TeacherController(TeacherService teacherService, TeachingAssignmentService assignmentService) {
        this.teacherService = teacherService;
        this.assignmentService = assignmentService;
    }

    @GetMapping
    public ResponseEntity<List<TeacherResponseDto>> getAllTeachers() {
        return ResponseEntity.ok(teacherService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TeacherResponseDto> getTeacherById(@PathVariable Long id) {
        return ResponseEntity.ok(teacherService.findById(id));
    }

    @PostMapping
    public ResponseEntity<TeacherResponseDto> createTeacher(@Valid @RequestBody CreateTeacherDto dto) {
        TeacherResponseDto created = teacherService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TeacherResponseDto> updateTeacher(@PathVariable Long id,
                                                            @Valid @RequestBody UpdateTeacherDto dto) {
        return ResponseEntity.ok(teacherService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTeacher(@PathVariable Long id) {
        teacherService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/assignments")
    public ResponseEntity<List<TeachingAssignmentResponseDto>> getTeacherAssignments(@PathVariable Long id) {
        return ResponseEntity.ok(assignmentService.findByTeacherId(id));
    }
}
