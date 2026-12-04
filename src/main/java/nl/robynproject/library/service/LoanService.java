package nl.robynproject.library.service;

import nl.robynproject.library.entity.BookCopy;
import nl.robynproject.library.entity.CopyStatus;
import nl.robynproject.library.entity.Loan;
import nl.robynproject.library.entity.LoanStatus;
import nl.robynproject.library.entity.Member;
import nl.robynproject.library.exception.BusinessException;
import nl.robynproject.library.exception.ResourceNotFoundException;
import nl.robynproject.library.repository.BookCopyRepository;
import nl.robynproject.library.repository.LoanRepository;
import nl.robynproject.library.repository.MemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class LoanService {

    private static final int LOAN_PERIOD_DAYS = 21;

    private final LoanRepository loanRepository;
    private final MemberRepository memberRepository;
    private final BookCopyRepository bookCopyRepository;

    public LoanService(
            LoanRepository loanRepository,
            MemberRepository memberRepository,
            BookCopyRepository bookCopyRepository) {
        this.loanRepository = loanRepository;
        this.memberRepository = memberRepository;
        this.bookCopyRepository = bookCopyRepository;
    }

    @Transactional
    public Loan borrowBook(Long memberId, Long bookCopyId) {

        Member member = memberRepository.findById(memberId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Member not found"));

        BookCopy bookCopy = bookCopyRepository.findById(bookCopyId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Book copy not found"));

        if (bookCopy.getStatus() != CopyStatus.AVAILABLE) {
            throw new BusinessException("Book copy is not available for borrowing");
        }

        LocalDate loanDate = LocalDate.now();
        LocalDate dueDate = loanDate.plusDays(LOAN_PERIOD_DAYS);

        Loan loan = new Loan(member, bookCopy, loanDate, dueDate);

        bookCopy.setStatus(CopyStatus.ON_LOAN);
        bookCopyRepository.save(bookCopy);

        return loanRepository.save(loan);
    }

    @Transactional
    public Loan returnBook(Long loanId) {

        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Loan not found"));

        if (loan.getStatus() != LoanStatus.ACTIVE) {
            throw new BusinessException("Loan is not active and cannot be returned");
        }

        loan.setReturnDate(LocalDate.now());
        loan.setStatus(LoanStatus.RETURNED);

        BookCopy bookCopy = loan.getBookCopy();
        bookCopy.setStatus(CopyStatus.AVAILABLE);

        bookCopyRepository.save(bookCopy);

        return loanRepository.save(loan);
    }

    @Transactional(readOnly = true)
    public List<Loan> getLoansByMember(Long memberId) {
        return loanRepository.findByMemberId(memberId);
    }

    @Transactional(readOnly = true)
    public List<Loan> getAllLoans() {
        return loanRepository.findAll();
    }
}
