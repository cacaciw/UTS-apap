package io.hafizmuh.apaplib.controller;

import io.hafizmuh.apaplib.dto.rack.RackRequestDto;
import io.hafizmuh.apaplib.service.BookService;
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
@RequestMapping("/rack")
public class RackController {

    @Autowired
    private BookService bookService;

    @Autowired
    private RackService rackService;

    @Autowired
    private RoomService roomService;

    @GetMapping("")
    public String viewAllRacks(Model model) {
        model.addAttribute("racks", rackService.getAllRacks());
        return "rack/viewall";
    }

    @GetMapping("/{id}")
    public String viewRackDetail(@PathVariable UUID id, Model model) {
        model.addAttribute("rack", rackService.getRackById(id));

        // #4 Detail

        return "rack/detail";
    }

    @GetMapping("/create")
    public String formCreateRack(Model model) {
        model.addAttribute("rack", new RackRequestDto());
        model.addAttribute("rooms", roomService.getAllRooms());
        model.addAttribute("isUpdate", false);
        return "rack/form";
    }

    @PostMapping("/create")
    public String createRack(@Valid @ModelAttribute RackRequestDto requestDto, BindingResult result, RedirectAttributes redirectAttrs) {
        //#2 Create

        return "redirect:/rack";
    }

    @GetMapping("/update/{id}")
    public String formUpdateRack(@PathVariable UUID id, Model model) {
        model.addAttribute("rack", rackService.getRackById(id));
        model.addAttribute("rooms", roomService.getAllRooms());
        model.addAttribute("isUpdate", true);
        return "rack/form";
    }

    @PutMapping("/update")
    public String updateRack(@Valid @ModelAttribute RackRequestDto requestDto, BindingResult result, RedirectAttributes redirectAttrs) {
        // #3 Update Delete

        return "redirect:/rack";
    }

    @GetMapping("/delete/{id}")
    public String deleteRack(@PathVariable UUID id, RedirectAttributes redirectAttrs) {
        // #3 Update Delete

        return "redirect:/rack";
    }
}
