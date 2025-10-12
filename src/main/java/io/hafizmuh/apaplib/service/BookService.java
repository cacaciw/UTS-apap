package io.hafizmuh.apaplib.service;

import io.hafizmuh.apaplib.dto.book.BookResponseDto;
import io.hafizmuh.apaplib.dto.book.BookRequestDto;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface BookService {
    BookResponseDto createBook(BookRequestDto requestDto);
    List<BookResponseDto> getAllBooks();
    BookResponseDto getBookById(UUID id);
    BookResponseDto updateBook(BookRequestDto requestDto, UUID id);
    void deleteBook(UUID id);
    BookResponseDto moveBook(UUID bookId, UUID rackId);
    List<BookResponseDto> getBooksByRackId(UUID rackId);
    List<BookResponseDto> getBooksByRoomId(UUID roomId);
    List<BookResponseDto> searchBooksByKeyword(String keyword);
    HashMap<Integer, Integer> bookYearStatistic();
    Map<String, List<String>> getBookCategoryMap();
}
