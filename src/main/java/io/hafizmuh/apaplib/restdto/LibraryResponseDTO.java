package io.hafizmuh.apaplib.restdto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LibraryResponseDTO {
    private List<RoomDTO> rooms;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RoomDTO {
        private String name;
        private List<RackDTO> racks;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RackDTO {
        private String name;
        private List<BookDTO> books;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BookDTO {
        private String title;
    }
}
