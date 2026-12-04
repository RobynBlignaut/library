package nl.robynproject.library.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record LoanRequest(

        @NotNull(message = "Member ID is required")
        @Positive(message = "Member ID must be positive")
        Long memberId,

        @NotNull(message = "Book copy ID is required")
        @Positive(message = "Book copy ID must be positive")
        Long bookCopyId

) {
}
