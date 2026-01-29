package lt.techin.movie.dto;

import jakarta.validation.constraints.NotBlank;

public record CommentRequest(
        @NotBlank String authorName,
        @NotBlank String content
) {}
