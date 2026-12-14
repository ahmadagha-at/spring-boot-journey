package at.ahmad.springprojects.service;

import at.ahmad.springprojects.dto.*;
import at.ahmad.springprojects.exception.SubjectNotFoundException;
import at.ahmad.springprojects.model.Subject;
import at.ahmad.springprojects.repository.SubjectRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class SubjectService {

    private final SubjectRepository subjectRepository;

    public SubjectService(SubjectRepository subjectRepository) {
        this.subjectRepository = subjectRepository;
    }

    public List<SubjectResponseDto> findAll() {
        return subjectRepository.findAll().stream()
                .map(this::toResponseDto)
                .collect(Collectors.toList());
    }

    public SubjectResponseDto findById(Long id) {
        Subject subject = subjectRepository.findById(id)
                .orElseThrow(() -> new SubjectNotFoundException(id));
        return toResponseDto(subject);
    }

    public SubjectResponseDto create(CreateSubjectDto dto) {
        if (subjectRepository.existsByName(dto.getName())) {
            throw new IllegalStateException("Subject with name '" + dto.getName() + "' already exists");
        }

        Subject subject = new Subject();
        subject.setName(dto.getName());

        Subject saved = subjectRepository.save(subject);
        return toResponseDto(saved);
    }

    public SubjectResponseDto update(Long id, UpdateSubjectDto dto) {
        Subject subject = subjectRepository.findById(id)
                .orElseThrow(() -> new SubjectNotFoundException(id));

        if (!subject.getName().equals(dto.getName()) && subjectRepository.existsByName(dto.getName())) {
            throw new IllegalStateException("Subject with name '" + dto.getName() + "' already exists");
        }

        subject.setName(dto.getName());
        Subject saved = subjectRepository.save(subject);
        return toResponseDto(saved);
    }

    public void delete(Long id) {
        Subject subject = subjectRepository.findById(id)
                .orElseThrow(() -> new SubjectNotFoundException(id));

        if (subject.getTeachingAssignments() != null && !subject.getTeachingAssignments().isEmpty()) {
            throw new IllegalStateException(
                    "Cannot delete Subject '" + subject.getName() + "' because it still has "
                            + subject.getTeachingAssignments().size() + " teaching assignments. Remove them first.");
        }

        subjectRepository.deleteById(id);
    }

    private SubjectResponseDto toResponseDto(Subject subject) {
        SubjectResponseDto dto = new SubjectResponseDto();
        dto.setId(subject.getId());
        dto.setName(subject.getName());
        return dto;
    }
}
