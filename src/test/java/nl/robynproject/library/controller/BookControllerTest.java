
package nl.robynproject.library.controller;

import nl.robynproject.library.dto.BookResponse;
import nl.robynproject.library.exception.GlobalExceptionHandler;
import nl.robynproject.library.exception.ResourceNotFoundException;
import nl.robynproject.library.service.BookService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookController.class)
@Import(GlobalExceptionHandler.class)
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BookService bookService;

    @Test
    void getAllBooks_shouldReturnBooks() throws Exception {
        BookResponse book = new BookResponse(
                1L,
                "The Hobbit",
                "9780547928227",
                List.of("J.R.R. Tolkien")
        );

        when(bookService.getAllBooks())
                .thenReturn(List.of(book));

        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("The Hobbit"))
                .andExpect(jsonPath("$[0].isbn").value("9780547928227"));

        verify(bookService).getAllBooks();
    }

    @Test
    void getBookById_shouldReturnBook() throws Exception {
        BookResponse book = new BookResponse(
                1L,
                "The Hobbit",
                "9780547928227",
                List.of("J.R.R. Tolkien")
        );

        when(bookService.getBookById(1L))
                .thenReturn(book);

        mockMvc.perform(get("/api/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("The Hobbit"));
    }

    @Test
    void getBookById_shouldReturnNotFoundWhenBookDoesNotExist()
            throws Exception {

        when(bookService.getBookById(999L))
                .thenThrow(new ResourceNotFoundException(
                        "Book not found with id: 999"));

        mockMvc.perform(get("/api/books/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message")
                        .value("Book not found with id: 999"));
    }

    @Test
    void createBook_shouldReturnCreatedBook() throws Exception {
        BookResponse response = new BookResponse(
                1L,
                "The Hobbit",
                "9780547928227",
                List.of()
        );

        when(bookService.createBook(any()))
                .thenReturn(response);

        String request = """
                {
                    "title": "The Hobbit",
                    "isbn": "9780547928227"
                }
                """;

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("The Hobbit"));
    }

    @Test
    void createBook_shouldReturnBadRequestWhenTitleIsBlank()
            throws Exception {

        String request = """
                {
                    "title": "",
                    "isbn": "9780547928227"
                }
                """;

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").exists());

        verify(bookService, never()).createBook(any());
    }

    @Test
    void updateBook_shouldReturnUpdatedBook() throws Exception {
        BookResponse response = new BookResponse(
                1L,
                "The Hobbit - Updated",
                "9780547928227",
                List.of()
        );

        when(bookService.updateBook(eq(1L), any()))
                .thenReturn(response);

        String request = """
                {
                    "title": "The Hobbit - Updated",
                    "isbn": "9780547928227"
                }
                """;

        mockMvc.perform(put("/api/books/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title")
                        .value("The Hobbit - Updated"));
    }

    @Test
    void deleteBook_shouldReturnNoContent() throws Exception {
        mockMvc.perform(delete("/api/books/1"))
                .andExpect(status().isNoContent());

        verify(bookService).deleteBook(1L);
    }
}
