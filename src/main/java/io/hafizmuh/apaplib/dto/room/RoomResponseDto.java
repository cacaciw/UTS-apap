package io.hafizmuh.apaplib.dto.room;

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
public class RoomResponseDto {
    UUID id;
    String name;
    Integer floor;
    String description;
    Integer rackCount;
    Integer bookCount;
}