package at.ahmad.springprojects.controller;

import at.ahmad.springprojects.dto.*;
import at.ahmad.springprojects.service.ClassRoomService;
import at.ahmad.springprojects.service.TeachingAssignmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/classes")
public class ClassRoomController {

    private final ClassRoomService classRoomService;
    private final TeachingAssignmentService assignmentService;

    public ClassRoomController(ClassRoomService classRoomService, TeachingAssignmentService assignmentService) {
        this.classRoomService = classRoomService;
        this.assignmentService = assignmentService;
    }

    @GetMapping
    public ResponseEntity<List<ClassRoomResponseDto>> getAllClassRooms() {
        return ResponseEntity.ok(classRoomService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClassRoomResponseDto> getClassRoomById(@PathVariable Long id) {
        return ResponseEntity.ok(classRoomService.findById(id));
    }

    @PostMapping
    public ResponseEntity<ClassRoomResponseDto> createClassRoom(@Valid @RequestBody CreateClassRoomDto dto) {
        ClassRoomResponseDto created = classRoomService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClassRoomResponseDto> updateClassRoom(@PathVariable Long id,
                                                                @Valid @RequestBody UpdateClassRoomDto dto) {
        return ResponseEntity.ok(classRoomService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClassRoom(@PathVariable Long id) {
        classRoomService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/students")
    public ResponseEntity<List<StudentResponseDto>> getStudentsByClassRoom(@PathVariable Long id) {
        return ResponseEntity.ok(classRoomService.getStudentsByClassRoomId(id));
    }

    @GetMapping("/{id}/teachers")
    public ResponseEntity<List<TeachingAssignmentResponseDto>> getTeachersByClassRoom(@PathVariable Long id) {
        return ResponseEntity.ok(classRoomService.getAssignmentsByClassRoomId(id));
    }

    @GetMapping("/{id}/assignments")
    public ResponseEntity<List<TeachingAssignmentResponseDto>> getAssignmentsByClassRoom(@PathVariable Long id) {
        return ResponseEntity.ok(assignmentService.findByClassRoomId(id));
    }
}
