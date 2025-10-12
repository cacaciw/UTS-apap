package io.tarissa.sidating_app_be.dto.post;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.*;
import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UpdatePostDto {
    
    @NotNull(message = "Post ID is required")
    private UUID id;

    @NotNull(message = "User Profile ID is required")
    private UUID userProfileId;

    @NotBlank(message = "Image URL is required")
    @Size(max = 300, message = "Image URL must be at most 300 characters")
    private String imageUrl;

    @Size(max = 500, message = "Caption must be at most 500 characters")
    private String caption;

    @NotNull(message = "Active flag is required")
    private boolean isActive;
}
