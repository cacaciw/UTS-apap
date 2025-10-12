package io.hafizmuh.apaplib.controller;

import io.hafizmuh.apaplib.dto.book.BookRequestDto;
import io.hafizmuh.apaplib.dto.book.BookResponseDto;
import io.hafizmuh.apaplib.dto.rack.RackResponseDto;
import io.hafizmuh.apaplib.model.Book;
import io.hafizmuh.apaplib.service.BookService;
import io.hafizmuh.apaplib.service.RackService;
import io.hafizmuh.apaplib.service.RoomService;
import jakarta.validation.Valid;

import org.hibernate.jdbc.Expectations;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/book")
public class BookController {

    @Autowired
    private BookService bookService;

    @Autowired
    private RackService rackService;

    @Autowired
    private RoomService roomService;

    @GetMapping
    public String viewAllBooks(Model model, @RequestParam( required =  false) UUID rackId) {

        model.addAttribute("books", bookService.getAllBooks());
        model.addAttribute("racks", rackService.getAllRacks()); 
            
        return "book/viewall";
    }

    @GetMapping("/search")
    public String viewByKeyword(@RequestParam("keyword") String keyword, Model model) {
        model.addAttribute("books", bookService.searchBooksByKeyword(keyword));
        model.addAttribute("keywoard", keyword);

        return "book/viewall";
    }

    @GetMapping("/{id}")
    public String viewBookDetail(@PathVariable UUID id, Model model) {
        model.addAttribute("book", bookService.getBookById(id));
        return "book/detail";
    }

    @GetMapping("/create")
    public String formCreateBook(Model model) {
        model.addAttribute("book", new BookRequestDto());
        model.addAttribute("racks", rackService.getAllRacks());
        model.addAttribute("isUpdate", false);
        return "book/form";
    }

    @PostMapping("/create")
    public String createBook(@Valid @ModelAttribute BookRequestDto requestDto, BindingResult result, RedirectAttributes redirectAttrs) {
        
        try{
            bookService.createBook(requestDto);
            redirectAttrs.addFlashAttribute("success", "Success");
    
        } catch (Exception e){
            redirectAttrs.addFlashAttribute("message", "Failed create new post");
            return "redirect:/book";
        }
        
        return "redirect:/book";
    }

    @GetMapping("/update/{id}")
    public String formUpdateBook(@PathVariable UUID id, Model model) {
        model.addAttribute("book", bookService.getBookById(id));
        model.addAttribute("racks", rackService.getAllRacks());
        model.addAttribute("isUpdate", true);
        return "book/form";
    }

    @PutMapping("/update/{id}")
    public String updateBook(@PathVariable UUID id, @Valid @ModelAttribute BookRequestDto requestDto, BindingResult result, RedirectAttributes redirectAttrs) {
        try {
            bookService.updateBook(requestDto, id);
            redirectAttrs.addFlashAttribute("success", "Success");
        }catch (Exception e){
            redirectAttrs.addFlashAttribute("message", "Failed create new post");
            return "redirect:/book";
        }

        return "redirect:/book";
    }

    @GetMapping("/delete/{id}")
    public String deleteBook(@PathVariable UUID id, RedirectAttributes redirectAttrs) {
        try {
            bookService.deleteBook(id);
            redirectAttrs.addFlashAttribute("success", "Success");
        }catch (Exception e){
            redirectAttrs.addFlashAttribute("message", "Failed create new post");
            return "redirect:/book";
        }

        return "redirect:/book";
    }
}
