package io.hafizmuh.apaplib.controller;

import io.hafizmuh.apaplib.dto.book.BookResponseDto;
import io.hafizmuh.apaplib.dto.rack.RackResponseDto;
import io.hafizmuh.apaplib.dto.room.RoomResponseDto;
import io.hafizmuh.apaplib.repository.RoomRepository;
import io.hafizmuh.apaplib.service.BookService;
import io.hafizmuh.apaplib.service.RackService;
import io.hafizmuh.apaplib.service.RoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.stream.Collectors;
import java.util.List;

@Controller
public class BaseController {

    private final RoomRepository roomRepository;

    @Autowired
    private RoomService roomService;

    @Autowired
    private RackService rackService;

    @Autowired
    private BookService bookService;

    BaseController(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    @GetMapping("/")
    public String welcome(Model model) {
        model.addAttribute("roomCount", roomService.getAllRooms().size());
        model.addAttribute("rackCount", rackService.getAllRacks().size());
        model.addAttribute("bookCount", bookService.getAllBooks().size());
        List<RoomResponseDto> roomTop5 = roomService.getAllRooms();
        int startIndex = Math.max(0, roomTop5.size() - 5); 
        List<RoomResponseDto> lastFiveObjects = roomTop5.subList(startIndex, roomTop5.size());

        List<RackResponseDto> rackTop5 = rackService.getAllRacks();
        int startRack = Math.max(0, rackTop5.size() - 5); 
        List<RackResponseDto> lastRack = rackTop5.subList(startRack, rackTop5.size());

        List<BookResponseDto> bookTop5 = bookService.getAllBooks();
        int startBook = Math.max(0, bookTop5.size() - 5); 
        List<BookResponseDto> lastBook= bookTop5.subList(startBook, bookTop5.size());


        model.addAttribute("recentRooms",lastFiveObjects );
        model.addAttribute("recentRacks", lastRack);
        model.addAttribute("recentBooks", lastBook);
        return "index";
    }

}
