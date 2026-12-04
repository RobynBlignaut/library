package nl.robynproject.library.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record BookRequest(

        @NotBlank(message = "Title is required")
        String title,

        @Pattern(
                regexp = "^$|^[0-9]{13}$",
                message = "ISBN must contain exactly 13 digits"
        )
        String isbn
) {
}
