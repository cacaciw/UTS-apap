package io.hafizmuh.apaplib.dto.room;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.io.Serializable;
import java.util.UUID;

/**
 * DTO for {@link io.hafizmuh.apaplib.model.Room}
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoomRequestDto {
    UUID id;
    @NotBlank
    String name;
    @Min(1)
    Integer floor;
    String description;
}