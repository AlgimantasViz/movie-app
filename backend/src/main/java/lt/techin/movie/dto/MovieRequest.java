package lt.techin.movie.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record MovieRequest(
        @NotBlank String title,
        @NotBlank String description,

        @NotNull
        @DecimalMin(value = "0.0", inclusive = true)
        @DecimalMax(value = "10.0", inclusive = true)
        @Digits(integer = 2, fraction = 1)
        BigDecimal imdbRating,

        @NotNull Long categoryId
) {}
