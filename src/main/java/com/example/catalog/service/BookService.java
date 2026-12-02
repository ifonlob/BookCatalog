package com.example.catalog.service;

import com.example.catalog.dto.BookRequestDTO;
import com.example.catalog.dto.BookResponseDTO;
import com.example.catalog.model.Book;
import com.example.catalog.repository.BookRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BookService {

    private final BookRepository books;

    public BookService(BookRepository books) {
        this.books = books;
    }

    public List<BookResponseDTO> list() {
        return books.findAll(Sort.by("id")).stream().map(this::toDto).toList();
    }

    public BookResponseDTO get(Long id) {
        return toDto(findBook(id));
    }

    public BookResponseDTO create(BookRequestDTO request) {
        validate(request);
        Book book = new Book(null, request.isbn(), request.title(),
                request.author(), request.year());
        return toDto(books.save(book));
    }

    @Transactional
    public BookResponseDTO update(Long id, BookRequestDTO request) {
        Book book = findBook(id);
        validate(request);

        book.setIsbn(request.isbn());
        book.setTitle(request.title());
        book.setAuthor(request.author());
        book.setYear(request.year());
        return toDto(book);
    }

    @Transactional
    public void delete(Long id) {
        books.delete(findBook(id));
    }

    private Book findBook(Long id) {
        return books.findById(id)
                .orElseThrow(() -> new BookNotFoundException("No existe el libro " + id));
    }

    private void validate(BookRequestDTO request) {
        if (isBlank(request.isbn()) || isBlank(request.title())
                || isBlank(request.author())) {
            throw new InvalidBookException(
                    "isbn, title y author son obligatorios");
        }

        if (request.year() < 0) {
            throw new InvalidBookException("year no puede ser negativo");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private BookResponseDTO toDto(Book book) {
        return new BookResponseDTO(book.getId(), book.getIsbn(), book.getTitle(),
                book.getAuthor(), book.getYear());
    }
}
