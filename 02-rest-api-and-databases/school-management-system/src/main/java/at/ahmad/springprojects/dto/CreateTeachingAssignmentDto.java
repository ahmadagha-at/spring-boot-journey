package at.ahmad.springprojects.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateTeachingAssignmentDto {
    @NotNull(message = "Teacher ID is required")
    private Long teacherId;

    @NotNull(message = "ClassRoom ID is required")
    private Long classRoomId;

    @NotNull(message = "Subject ID is required")
    private Long subjectId;
}
