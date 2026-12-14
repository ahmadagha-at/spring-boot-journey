package at.ahmad.springprojects.controller;

import at.ahmad.springprojects.dto.*;
import at.ahmad.springprojects.service.TeachingAssignmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/teaching-assignments")
public class TeachingAssignmentController {

    private final TeachingAssignmentService assignmentService;

    public TeachingAssignmentController(TeachingAssignmentService assignmentService) {
        this.assignmentService = assignmentService;
    }

    @PostMapping
    public ResponseEntity<TeachingAssignmentResponseDto> createAssignment(
            @Valid @RequestBody CreateTeachingAssignmentDto dto) {
        TeachingAssignmentResponseDto created = assignmentService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<List<TeachingAssignmentResponseDto>> getAllAssignments() {
        return ResponseEntity.ok(assignmentService.findAll());
    }
}
