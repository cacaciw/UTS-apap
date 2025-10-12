package io.tarissa.sidating_app_be.restdto.request.post;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdatePostRequestDTO {
    @NotNull(message = "Post ID is required")
    private UUID id;
    private UUID userProfileId; 
    private String imageUrl;
    private String caption;
}


