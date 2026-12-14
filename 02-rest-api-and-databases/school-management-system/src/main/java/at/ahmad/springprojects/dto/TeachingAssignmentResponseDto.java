package at.ahmad.springprojects.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TeachingAssignmentResponseDto {
    private Long id;
    private String teacherName;
    private String classRoomName;
    private String subjectName;
}
