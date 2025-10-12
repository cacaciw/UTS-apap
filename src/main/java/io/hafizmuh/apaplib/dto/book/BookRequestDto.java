package io.hafizmuh.apaplib.dto.book;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import lombok.*;
import org.aspectj.lang.annotation.Before;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Date;
import java.util.UUID;

/**
 * DTO for {@link io.hafizmuh.apaplib.model.Book}
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookRequestDto {
    UUID id;
    @NotBlank
    String title;
    @NotBlank
    String author;
    @NotBlank
    String isbn;
    @NotBlank
    String category;
    @Min(1)
    Integer pageCount;
    @Past
    LocalDate publishedYear;
    UUID rackId;
}