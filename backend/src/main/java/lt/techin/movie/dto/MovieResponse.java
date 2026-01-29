package lt.techin.movie.dto;

import java.math.BigDecimal;

public record MovieResponse(
        Long id,
        String title,
        String description,
        BigDecimal imdbRating,
        Long categoryId,
        String categoryName
) {}
