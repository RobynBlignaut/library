package nl.robynproject.library.controller;

import jakarta.validation.Valid;
import nl.robynproject.library.dto.LoanRequest;
import nl.robynproject.library.dto.LoanResponse;
import nl.robynproject.library.entity.Loan;
import nl.robynproject.library.service.LoanService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/loans")
public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LoanResponse borrowBook(@Valid @RequestBody LoanRequest request) {

        Loan loan = loanService.borrowBook(
                request.memberId(),
                request.bookCopyId()
        );

        return toResponse(loan);
    }

    @PutMapping("/{loanId}/return")
    public LoanResponse returnBook(@PathVariable Long loanId) {

        Loan loan = loanService.returnBook(loanId);

        return toResponse(loan);
    }

    @GetMapping
    public List<LoanResponse> getAllLoans() {
        return loanService.getAllLoans()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/member/{memberId}")
    public List<LoanResponse> getLoansByMember(
            @PathVariable Long memberId) {

        return loanService.getLoansByMember(memberId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private LoanResponse toResponse(Loan loan) {
        return new LoanResponse(
                loan.getId(),
                loan.getMember().getId(),
                loan.getBookCopy().getId(),
                loan.getLoanDate(),
                loan.getDueDate(),
                loan.getReturnDate(),
                loan.getStatus()
        );
    }
}
