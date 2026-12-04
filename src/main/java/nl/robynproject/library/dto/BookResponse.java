package nl.robynproject.library.dto;

import java.util.List;

public record BookResponse(
        Long id,
        String title,
        String isbn,
        List<String> authors
) {
}
