package at.ahmad.springprojects.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateSubjectDto {
    @NotBlank(message = "Subject name is required")
    private String name;
}
