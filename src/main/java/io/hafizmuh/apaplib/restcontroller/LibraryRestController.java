package io.hafizmuh.apaplib.restcontroller;

import io.hafizmuh.apaplib.restdto.BaseResponseDTO;
import io.hafizmuh.apaplib.restdto.LibraryResponseDTO;
import io.hafizmuh.apaplib.service.BookService;
import io.hafizmuh.apaplib.service.RoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class LibraryRestController {
    @Autowired
    private BookService bookService;
    @Autowired
    private RoomService roomService;

    // #8 Year stat
    @GetMapping("/book/statistic")
    public BaseResponseDTO<?> bookYearStatistic() {
        return new BaseResponseDTO<>();
    }

    // #9 api category
    @GetMapping("/book/categorize")
    public BaseResponseDTO<?> bookCategorize() {
        return new BaseResponseDTO<>();
    }

    // #10 api library
    @GetMapping("/library/structure")
    public BaseResponseDTO<LibraryResponseDTO> getLibraryStructure() {
        return new BaseResponseDTO<>();
    }
}
