package io.hafizmuh.apaplib.dto.rack;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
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
public class RackRequestDto {
    UUID id;
    @NotBlank
    String code;
    @NotBlank
    String category;
    @Min(1)
    Integer capacity;
    UUID roomId;
}