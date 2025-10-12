package io.hafizmuh.apaplib.dto.rack;

import io.hafizmuh.apaplib.dto.room.RoomResponseDto;
import lombok.*;

import java.io.Serializable;
import java.util.UUID;

/**
 * DTO for {@link io.hafizmuh.apaplib.model.Rack}
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RackResponseDto {
    UUID id;
    String code;
    String category;
    Integer capacity;
    Integer bookCount;
    RoomResponseDto room;
    
}