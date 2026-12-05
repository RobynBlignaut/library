package nl.robynproject.library.controller;

import nl.robynproject.library.entity.*;
import nl.robynproject.library.exception.BusinessException;
import nl.robynproject.library.exception.GlobalExceptionHandler;
import nl.robynproject.library.exception.ResourceNotFoundException;
import nl.robynproject.library.service.LoanService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(LoanController.class)
@Import(GlobalExceptionHandler.class)
class LoanControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LoanService loanService;

    @Test
    void borrowBook_shouldReturnCreatedLoan() throws Exception {
        LocalDate loanDate = LocalDate.now();
        LocalDate dueDate = loanDate.plusDays(21);

        Member member = new Member(
                "John", "Doe", "john@example.com");

        Book book = new Book(
                "The Hobbit", "9780547928227");

        BookCopy bookCopy = new BookCopy(book);

        Loan loan = new Loan(
                member, bookCopy, loanDate, dueDate);

        when(loanService.borrowBook(1L, 2L))
                .thenReturn(loan);

        String request = """
                {
                    "memberId": 1,
                    "bookCopyId": 2
                }
                """;

        mockMvc.perform(post("/api/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.loanDate").value(loanDate.toString()))
                .andExpect(jsonPath("$.dueDate").value(dueDate.toString()))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void borrowBook_shouldReturnBadRequestWhenMemberIdIsMissing()
            throws Exception {

        String request = """
                {
                    "bookCopyId": 2
                }
                """;

        mockMvc.perform(post("/api/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verify(loanService, never()).borrowBook(any(), any());
    }

    @Test
    void borrowBook_shouldReturnConflictWhenCopyIsUnavailable()
            throws Exception {

        when(loanService.borrowBook(1L, 2L))
                .thenThrow(new BusinessException(
                        "Book copy is not available for borrowing"));

        String request = """
                {
                    "memberId": 1,
                    "bookCopyId": 2
                }
                """;

        mockMvc.perform(post("/api/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void borrowBook_shouldReturnNotFoundWhenMemberDoesNotExist()
            throws Exception {

        when(loanService.borrowBook(999L, 2L))
                .thenThrow(new ResourceNotFoundException(
                        "Member not found"));

        String request = """
                {
                    "memberId": 999,
                    "bookCopyId": 2
                }
                """;

        mockMvc.perform(post("/api/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void returnBook_shouldReturnUpdatedLoan() throws Exception {
        LocalDate loanDate = LocalDate.now().minusDays(7);
        LocalDate dueDate = LocalDate.now().plusDays(14);

        Member member = new Member(
                "John", "Doe", "john@example.com");

        Book book = new Book(
                "The Hobbit", "9780547928227");

        BookCopy bookCopy = new BookCopy(book);

        Loan loan = new Loan(
                member, bookCopy, loanDate, dueDate);

        loan.setReturnDate(LocalDate.now());
        loan.setStatus(LoanStatus.RETURNED);

        when(loanService.returnBook(1L))
                .thenReturn(loan);

        mockMvc.perform(put("/api/loans/1/return"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RETURNED"))
                .andExpect(jsonPath("$.returnDate")
                        .value(LocalDate.now().toString()));
    }

    @Test
    void returnBook_shouldReturnConflictWhenLoanIsAlreadyReturned()
            throws Exception {

        when(loanService.returnBook(1L))
                .thenThrow(new BusinessException(
                        "Loan is not active and cannot be returned"));

        mockMvc.perform(put("/api/loans/1/return"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void returnBook_shouldReturnNotFoundWhenLoanDoesNotExist()
            throws Exception {

        when(loanService.returnBook(999L))
                .thenThrow(new ResourceNotFoundException(
                        "Loan not found"));

        mockMvc.perform(put("/api/loans/999/return"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void getAllLoans_shouldReturnAllLoans() throws Exception {
        Member member = new Member(
                "John", "Doe", "john@example.com");

        Book book = new Book(
                "The Hobbit", "9780547928227");

        BookCopy bookCopy = new BookCopy(book);

        Loan loan = new Loan(
                member,
                bookCopy,
                LocalDate.now(),
                LocalDate.now().plusDays(21)
        );

        when(loanService.getAllLoans())
                .thenReturn(List.of(loan));

        mockMvc.perform(get("/api/loans"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("ACTIVE"))
                .andExpect(jsonPath("$[0].memberId").value(org.hamcrest.Matchers.nullValue()));
    }

    @Test
    void getLoansByMember_shouldReturnMemberLoans() throws Exception {
        Member member = new Member(
                "John", "Doe", "john@example.com");

        Book book = new Book(
                "The Hobbit", "9780547928227");

        BookCopy bookCopy = new BookCopy(book);

        Loan loan = new Loan(
                member,
                bookCopy,
                LocalDate.now(),
                LocalDate.now().plusDays(21)
        );

        when(loanService.getLoansByMember(1L))
                .thenReturn(List.of(loan));

        mockMvc.perform(get("/api/loans/member/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("ACTIVE"));
    }
}
