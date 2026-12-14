package at.ahmad.springprojects.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateClassRoomDto {
    @NotBlank(message = "Class name is required")
    private String name;
}
