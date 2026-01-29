package lt.techin.movie.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "movies")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Movie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String title;

    @NotBlank
    @Column(nullable = false, length = 2000)
    private String description;

    @NotNull
    @DecimalMin("0.0")
    @DecimalMax("10.0")
    @Digits(integer = 2, fraction = 1)
    private BigDecimal imdbRating;

    @ManyToOne(optional = false)
    @JoinColumn(name = "category_id")
    private Category category;
}
