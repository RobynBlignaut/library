package nl.robynproject.library.service;

import nl.robynproject.library.entity.*;
import nl.robynproject.library.exception.BusinessException;
import nl.robynproject.library.exception.ResourceNotFoundException;
import nl.robynproject.library.repository.BookCopyRepository;
import nl.robynproject.library.repository.LoanRepository;
import nl.robynproject.library.repository.MemberRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LoanServiceTest {

    private LoanRepository loanRepository;
    private MemberRepository memberRepository;
    private BookCopyRepository bookCopyRepository;
    private LoanService loanService;

    private Member member;
    private BookCopy bookCopy;

    @BeforeEach
    void setUp() {
        loanRepository = mock(LoanRepository.class);
        memberRepository = mock(MemberRepository.class);
        bookCopyRepository = mock(BookCopyRepository.class);

        loanService = new LoanService(
                loanRepository,
                memberRepository,
                bookCopyRepository
        );

        member = new Member(
                "John", "Doe", "john@example.com");

        Book book = new Book(
                "The Hobbit", "9780547928227");

        bookCopy = new BookCopy(book);
    }

    @Test
    void borrowBook_shouldCreateLoanForAvailableCopy() {
        // Arrange
        when(memberRepository.findById(1L))
                .thenReturn(Optional.of(member));

        when(bookCopyRepository.findById(1L))
                .thenReturn(Optional.of(bookCopy));

        when(loanRepository.save(any(Loan.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Loan result = loanService.borrowBook(1L, 1L);

        // Assert
        assertNotNull(result);
        assertEquals(LoanStatus.ACTIVE, result.getStatus());
        assertEquals(CopyStatus.ON_LOAN, bookCopy.getStatus());

        assertEquals(LocalDate.now(), result.getLoanDate());
        assertEquals(LocalDate.now().plusDays(21), result.getDueDate());

        verify(bookCopyRepository).save(bookCopy);
        verify(loanRepository).save(any(Loan.class));
    }

    @Test
    void borrowBook_shouldThrowExceptionWhenCopyIsUnavailable() {
        // Arrange
        bookCopy.setStatus(CopyStatus.ON_LOAN);

        when(memberRepository.findById(1L))
                .thenReturn(Optional.of(member));

        when(bookCopyRepository.findById(1L))
                .thenReturn(Optional.of(bookCopy));

        // Act & Assert
        assertThrows(
                BusinessException.class,
                () -> loanService.borrowBook(1L, 1L)
        );

        verify(loanRepository, never()).save(any(Loan.class));
        verify(bookCopyRepository, never()).save(any(BookCopy.class));
    }

    @Test
    void borrowBook_shouldThrowExceptionWhenMemberDoesNotExist() {
        // Arrange
        when(memberRepository.findById(999L))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                ResourceNotFoundException.class,
                () -> loanService.borrowBook(999L, 1L)
        );

        verify(bookCopyRepository, never()).findById(anyLong());
    }

    @Test
    void borrowBook_shouldThrowExceptionWhenBookCopyDoesNotExist() {
        // Arrange
        when(memberRepository.findById(1L))
                .thenReturn(Optional.of(member));

        when(bookCopyRepository.findById(999L))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                ResourceNotFoundException.class,
                () -> loanService.borrowBook(1L, 999L)
        );

        verify(loanRepository, never()).save(any(Loan.class));
    }

    @Test
    void returnBook_shouldReturnLoanAndMakeCopyAvailable() {
        // Arrange
        Loan loan = new Loan(
                member,
                bookCopy,
                LocalDate.now().minusDays(7),
                LocalDate.now().plusDays(14)
        );

        when(loanRepository.findById(1L))
                .thenReturn(Optional.of(loan));

        when(loanRepository.save(any(Loan.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        bookCopy.setStatus(CopyStatus.ON_LOAN);

        // Act
        Loan result = loanService.returnBook(1L);

        // Assert
        assertEquals(LoanStatus.RETURNED, result.getStatus());
        assertEquals(LocalDate.now(), result.getReturnDate());
        assertEquals(CopyStatus.AVAILABLE, bookCopy.getStatus());

        verify(bookCopyRepository).save(bookCopy);
        verify(loanRepository).save(loan);
    }

    @Test
    void returnBook_shouldThrowExceptionWhenLoanIsAlreadyReturned() {
        // Arrange
        Loan loan = new Loan(
                member,
                bookCopy,
                LocalDate.now().minusDays(7),
                LocalDate.now().plusDays(14)
        );

        loan.setStatus(LoanStatus.RETURNED);

        when(loanRepository.findById(1L))
                .thenReturn(Optional.of(loan));

        // Act & Assert
        assertThrows(
                BusinessException.class,
                () -> loanService.returnBook(1L)
        );

        verify(bookCopyRepository, never()).save(any(BookCopy.class));
        verify(loanRepository, never()).save(any(Loan.class));
    }

    @Test
    void returnBook_shouldThrowExceptionWhenLoanDoesNotExist() {
        // Arrange
        when(loanRepository.findById(999L))
                .thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(
                ResourceNotFoundException.class,
                () -> loanService.returnBook(999L)
        );

        verify(loanRepository, never()).save(any(Loan.class));
    }

    @Test
    void getAllLoans_shouldReturnAllLoans() {
        // Arrange
        Loan loan = new Loan(
                member,
                bookCopy,
                LocalDate.now(),
                LocalDate.now().plusDays(21)
        );

        when(loanRepository.findAll())
                .thenReturn(List.of(loan));

        // Act
        List<Loan> result = loanService.getAllLoans();

        // Assert
        assertEquals(1, result.size());
        assertSame(loan, result.get(0));

        verify(loanRepository).findAll();
    }

    @Test
    void getLoansByMember_shouldReturnMemberLoans() {
        // Arrange
        Loan loan = new Loan(
                member,
                bookCopy,
                LocalDate.now(),
                LocalDate.now().plusDays(21)
        );

        when(loanRepository.findByMemberId(1L))
                .thenReturn(List.of(loan));

        // Act
        List<Loan> result = loanService.getLoansByMember(1L);

        // Assert
        assertEquals(1, result.size());
        assertSame(loan, result.get(0));

        verify(loanRepository).findByMemberId(1L);
    }
}
