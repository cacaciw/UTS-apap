package io.tarissa.sidating_app_be.dto.user;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UpdateUserDto {

    @NotNull
    private UUID id;

    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name must be at most 100 characters")
    private String name;

    @NotBlank(message = "Nickname is required")
    @Size(max = 50, message = "Nickname must be at most 50 characters")
    private String nickname;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Past(message = "Birthdate must be in the past")
    private LocalDate birthdate;

    @Size(max = 200, message = "Hobbies must be at most 200 characters")
    private String hobbies;

    @Pattern(regexp = "(?i)MALE|FEMALE|$", message = "Gender must be MALE or FEMALE")
    private String gender;

    @Size(max = 100, message = "Location must be at most 100 characters")
    private String location;

    @Size(max = 300, message = "Bio must be at most 300 characters")
    private String bio;

    @NotBlank(message = "Email is required")
    @Email(message = "Email is invalid")
    private String email;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^[0-9+\\- ]{8,20}$", message = "Phone number is invalid")
    private String phoneNumber;

    @Size(max = 200, message = "Interests must be at most 200 characters")
    private String interests;

    @Builder.Default
    private boolean isActive = true;
}
