package nl.robynproject.library.service;

import nl.robynproject.library.dto.BookRequest;
import nl.robynproject.library.dto.BookResponse;
import nl.robynproject.library.entity.Book;
import nl.robynproject.library.exception.ResourceNotFoundException;
import nl.robynproject.library.repository.BookRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public List<BookResponse> getAllBooks() {
        return bookRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public BookResponse getBookById(Long id) {
        Book book = findBookById(id);
        return mapToResponse(book);
    }

    public BookResponse createBook(BookRequest request) {
        Book book = new Book(
                request.title(),
                request.isbn()
        );

        Book savedBook = bookRepository.save(book);

        return mapToResponse(savedBook);
    }

    public BookResponse updateBook(Long id, BookRequest request) {
        Book book = findBookById(id);

        book.updateDetails(
                request.title(),
                request.isbn()
        );

        Book updatedBook = bookRepository.save(book);

        return mapToResponse(updatedBook);
    }

    public void deleteBook(Long id) {
        Book book = findBookById(id);
        bookRepository.delete(book);
    }

    private Book findBookById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Book not found with id: " + id));
    }

    private BookResponse mapToResponse(Book book) {
        List<String> authors = book.getAuthors()
                .stream()
                .map(author ->
                        author.getFirstName() + " " + author.getLastName()
                )
                .toList();

        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getIsbn(),
                authors
        );
    }
}
