package nl.robynproject.library.service;

import nl.robynproject.library.dto.BookRequest;
import nl.robynproject.library.dto.BookResponse;
import nl.robynproject.library.entity.Book;
import nl.robynproject.library.exception.ResourceNotFoundException;
import nl.robynproject.library.repository.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BookServiceTest {

    private BookRepository bookRepository;
    private BookService bookService;

    @BeforeEach
    void setUp() {
        bookRepository = mock(BookRepository.class);
        bookService = new BookService(bookRepository);
    }

    @Test
    void getAllBooks_shouldReturnAllBooks() {
        // Arrange
        Book book = new Book("The Hobbit", "9780547928227");

        when(bookRepository.findAll())
                .thenReturn(List.of(book));

        // Act
        List<BookResponse> result = bookService.getAllBooks();

        // Assert
        assertEquals(1, result.size());
        assertEquals("The Hobbit", result.get(0).title());

        verify(bookRepository).findAll();
    }

    @Test
    void getBookById_shouldReturnBook() {
        // Arrange
        Book book = new Book("The Hobbit", "9780547928227");

        when(bookRepository.findById(1L))
                .thenReturn(Optional.of(book));

        // Act
        BookResponse result = bookService.getBookById(1L);

        // Assert
        assertEquals("The Hobbit", result.title());
        assertEquals("9780547928227", result.isbn());

        verify(bookRepository).findById(1L);
    }

    @Test
    void createBook_shouldSaveAndReturnBook() {
        // Arrange
        BookRequest request = new BookRequest(
                "The Hobbit",
                "9780547928227"
        );

        when(bookRepository.save(any(Book.class)))
                .thenAnswer(invocation -> {
                    Book book = invocation.getArgument(0);
                    return book;
                });

        // Act
        BookResponse result = bookService.createBook(request);

        // Assert
        assertEquals("The Hobbit", result.title());
        assertEquals("9780547928227", result.isbn());

        verify(bookRepository).save(any(Book.class));
    }

    @Test
    void updateBook_shouldUpdateExistingBook() {
        // Arrange
        Book book = new Book("The Hobbit", "9780547928227");

        BookRequest request = new BookRequest(
                "The Hobbit - Updated Edition",
                "9780547928227"
        );

        when(bookRepository.findById(1L))
                .thenReturn(Optional.of(book));

        when(bookRepository.save(any(Book.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        BookResponse result = bookService.updateBook(1L, request);

        // Assert
        assertEquals("The Hobbit - Updated Edition", result.title());

        verify(bookRepository).findById(1L);
        verify(bookRepository).save(book);
    }

    @Test
    void getBookById_shouldThrowExceptionWhenBookDoesNotExist() {
        // Arrange
        when(bookRepository.findById(999L))
                .thenReturn(Optional.empty());

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> bookService.getBookById(999L)
        );

        assertEquals(
                "Book not found with id: 999",
                exception.getMessage()
        );

        verify(bookRepository).findById(999L);
    }
}
