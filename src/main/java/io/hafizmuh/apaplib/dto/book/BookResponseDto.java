package io.hafizmuh.apaplib.dto.book;

import io.hafizmuh.apaplib.dto.rack.RackResponseDto;
import lombok.*;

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
public class BookResponseDto {
    UUID id;
    String title;
    String author;
    String isbn;
    String category;
    Integer pageCount;
    LocalDate publishedYear;
    Boolean available;
    RackResponseDto rack;
}