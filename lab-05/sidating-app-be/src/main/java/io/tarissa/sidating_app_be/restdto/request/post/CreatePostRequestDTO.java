package io.tarissa.sidating_app_be.restdto.request.post;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreatePostRequestDTO {
    @NotNull(message = "User Profile ID is required")
    private UUID userProfileId;

    @NotBlank(message = "Image URL is required")
    private String imageUrl;

    @NotBlank(message = "Caption is required")
    private String caption;
}


