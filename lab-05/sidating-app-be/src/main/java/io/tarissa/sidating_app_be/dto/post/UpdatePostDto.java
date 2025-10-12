package io.tarissa.sidating_app_be.dto.post;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdatePostDto {
    @NotNull(message = "Post ID is required")
    private UUID id;

    @NotNull(message = "User Profile ID is required")
    private UUID userProfileId;

    @NotBlank(message = "Image URL is required")
    @Size(max = 500, message = "Image URL must not exceed 500 characters")
    private String imageUrl;

    @Size(max = 1000, message = "Caption must not exceed 1000 characters")
    private String caption;

    private boolean isActive;
}