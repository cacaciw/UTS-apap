package io.hafizmuh.apaplib.service;

import io.hafizmuh.apaplib.dto.book.BookRequestDto;
import io.hafizmuh.apaplib.dto.book.BookResponseDto;
import io.hafizmuh.apaplib.dto.rack.RackResponseDto;
import io.hafizmuh.apaplib.model.Book;
import io.hafizmuh.apaplib.model.Rack;
import io.hafizmuh.apaplib.repository.BookRepository;
import io.hafizmuh.apaplib.repository.RackRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final RackRepository rackRepository;
    private final RackService rackService;

    public BookResponseDto bookToDto(Book book) {
        BookResponseDto dto = new BookResponseDto();
        dto.setId(book.getId());
        dto.setTitle(book.getTitle());
        dto.setAuthor(book.getAuthor());
        dto.setCategory(book.getCategory());
        dto.setPageCount(book.getPageCount());
        dto.setIsbn(book.getIsbn());
        dto.setPublishedYear(book.getPublishedYear());
        dto.setAvailable(book.getAvailable());
        dto.setRack(rackService.getRackById(book.getRack().getId()));
        return dto;
    }

    @Override
    public BookResponseDto createBook(BookRequestDto requestDto) {
          // 1️⃣ Find the rack (ini karena optional )
    Rack rack = rackRepository.findById(requestDto.getRackId())
        .orElseThrow(() -> new IllegalArgumentException("Rack not found"));

    // 2️⃣ Create a new Book entity karena harus di simpen di database kalo dto ga ke simpen
    Book book = new Book();
    book.setTitle(requestDto.getTitle());
    book.setAuthor(requestDto.getAuthor());
    book.setIsbn(requestDto.getIsbn());
    book.setCategory(requestDto.getCategory());
    book.setPageCount(requestDto.getPageCount());
    book.setPublishedYear(requestDto.getPublishedYear());
    book.setRack(rack); // ✅ associate with the found rack

    // 3️⃣ Save to database
    Book savedBook = bookRepository.save(book);

    // 4️⃣ Convert to response DTO (harus di set ke dto)
    return BookResponseDto.builder()
            .id(savedBook.getId())
            .title(savedBook.getTitle())
            .author(savedBook.getAuthor())
            .isbn(savedBook.getIsbn())
            .category(savedBook.getCategory())
            .pageCount(savedBook.getPageCount())
            .publishedYear(savedBook.getPublishedYear())
            .available(savedBook.getAvailable())
            .rack(
                RackResponseDto.builder()
                    .id(rack.getId())
                    .code(rack.getCode())
                    .category(rack.getCategory())
                    .capacity(rack.getCapacity())
                    .build()
            )
            .build();
}

    @Override
    public List<BookResponseDto> getAllBooks() {
        List<Book> books= bookRepository.findAll();
        return books.stream().map(this::bookToDto).collect(Collectors.toList());
    }

    @Override
    public BookResponseDto getBookById(UUID id) {
        Book book =bookRepository.findByIdAndDeletedAtIsNull(id).orElseThrow(() -> new  RuntimeException("Book not found"));
        return bookToDto(book);
    }

    @Override
    public BookResponseDto updateBook(BookRequestDto requestDto, UUID id) {
        Optional<Book> existBook = bookRepository.findById(requestDto.getId());
        Book bookEx = existBook.get();

        Optional<Rack> existRack = rackRepository.findByIdAndDeletedAtIsNull(requestDto.getRackId());
        bookEx.setTitle(requestDto.getTitle());
        bookEx.setAuthor(requestDto.getAuthor());
        bookEx.setCategory(requestDto.getCategory());
        bookEx.setIsbn(requestDto.getIsbn());
        bookEx.setPageCount(requestDto.getPageCount());
        bookEx.setPublishedYear(requestDto.getPublishedYear());
        bookEx.setRack(existRack.get());

        bookRepository.save(bookEx);

        RackResponseDto rack = rackService.getRackById(existRack.get().getId());

        return BookResponseDto.builder()
            .id(bookEx.getId())
            .title(bookEx.getTitle())
            .author(bookEx.getAuthor())
            .isbn(bookEx.getIsbn())
            .category(bookEx.getCategory())
            .pageCount(bookEx.getPageCount())
            .publishedYear(bookEx.getPublishedYear())
            .available(bookEx.getAvailable())
            .rack(
                RackResponseDto.builder()
                    .id(rack.getId())
                    .code(rack.getCode())
                    .category(rack.getCategory())
                    .capacity(rack.getCapacity())
                    .build()
            )
            .build();
    }

    @Override
    public void deleteBook(UUID id) {
        Optional<Book> existBook = bookRepository.findById(id);
        Book bookEx = existBook.get();
        bookEx.setDeletedAt(LocalDate.now());

    }

    @Override
    public BookResponseDto moveBook(UUID bookId, UUID rackId) {
        return null;
    }

    @Override
    public List<BookResponseDto> getBooksByRackId(UUID rackId) {
        List <Book> books = bookRepository.findByRack_Id(rackId);
        return books.stream().map(this::bookToDto).collect(Collectors.toList());
    }

    @Override
    public List<BookResponseDto> getBooksByRoomId(UUID roomId) {
        return List.of();
    }

    @Override
    public List<BookResponseDto> searchBooksByKeyword(String keyword) {
        return List.of();
    }

    @Override
    public HashMap<Integer, Integer> bookYearStatistic() {
        return null;
    }

    @Override
    public Map<String, List<String>> getBookCategoryMap() {
        return Map.of();
    }
}
