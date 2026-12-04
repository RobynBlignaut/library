package nl.robynproject.library.dto;

public record MemberResponse(
        Long id,
        String firstName,
        String lastName,
        String email
) {
}
