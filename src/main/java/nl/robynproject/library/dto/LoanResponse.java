package nl.robynproject.library.dto;

import nl.robynproject.library.entity.LoanStatus;

import java.time.LocalDate;

public record LoanResponse(
        Long id,
        Long memberId,
        Long bookCopyId,
        LocalDate loanDate,
        LocalDate dueDate,
        LocalDate returnDate,
        LoanStatus status
) {
}
