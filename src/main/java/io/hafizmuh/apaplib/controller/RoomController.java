package io.hafizmuh.apaplib.controller;

import io.hafizmuh.apaplib.dto.room.RoomRequestDto;
import io.hafizmuh.apaplib.service.RackService;
import io.hafizmuh.apaplib.service.RoomService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.UUID;

@Controller
@RequestMapping("/room")
public class RoomController {

    @Autowired
    private RackService rackService;

    @Autowired
    private RoomService roomService;

    @GetMapping("")
    public String viewAllRooms(Model model) {
        model.addAttribute("rooms", roomService.getAllRooms());


        return "room/viewall";
    }

    @GetMapping("/{id}")
    public String viewRoomDetail(@PathVariable UUID id, Model model) {
        model.addAttribute("room", roomService.getRoomById(id));

        // #4 Detail

        return "room/detail";
    }

    @GetMapping("/create")
    public String formCreateRoom(Model model) {
        model.addAttribute("room", new RoomRequestDto());
        model.addAttribute("isUpdate", false);
        return "room/form";
    }

    @PostMapping("/create")
    public String createRoom(@Valid @ModelAttribute RoomRequestDto requestDto, BindingResult result, RedirectAttributes redirectAttrs) {
        //#2 Create

        return "redirect:/room";
    }

    @GetMapping("/update/{id}")
    public String formUpdateRoom(@PathVariable UUID id, Model model) {
        model.addAttribute("room", roomService.getRoomById(id));
        model.addAttribute("isUpdate", true);
        return "room/form";
    }

    @PutMapping("/update")
    public String updateRoom(@Valid @ModelAttribute RoomRequestDto requestDto, BindingResult result, RedirectAttributes redirectAttrs) {
        // #3 Update Delete

        return "redirect:/room";
    }

    @GetMapping("/delete/{id}")
    public String deleteRoom(@PathVariable UUID id, RedirectAttributes redirectAttrs) {
        // #3 Update Delete

        return "redirect:/room";
    }
}
