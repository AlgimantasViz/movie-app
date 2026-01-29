package lt.techin.movie.dto;

import java.time.Instant;

public record CommentResponse(
        Long id,
        String authorName,
        String content,
        Instant createdAt
) {}
