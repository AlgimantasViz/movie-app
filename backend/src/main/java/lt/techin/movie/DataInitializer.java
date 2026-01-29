package lt.techin.movie;

import lombok.RequiredArgsConstructor;
import lt.techin.movie.entity.Category;
import lt.techin.movie.entity.Comment;
import lt.techin.movie.entity.Movie;
import lt.techin.movie.repo.CategoryRepository;
import lt.techin.movie.repo.CommentRepository;
import lt.techin.movie.repo.MovieRepository;
import lt.techin.movie.user.Role;
import lt.techin.movie.user.User;
import lt.techin.movie.user.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Component
@Profile("!test")
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final CategoryRepository categoryRepo;
    private final MovieRepository movieRepo;
    private final CommentRepository commentRepo;

    // 👇 PRIDĖTA
    private final UserRepository userRepo;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {

        // =========================
        // USERS (SECURITY)
        // =========================
        if (!userRepo.existsByEmailIgnoreCase("admin@local")) {
            User admin = new User();
            admin.setEmail("admin@local");
            admin.setPasswordHash(passwordEncoder.encode("admin123"));
            admin.setRole(Role.ADMIN);
            userRepo.save(admin);
        }

        if (!userRepo.existsByEmailIgnoreCase("user@local")) {
            User user = new User();
            user.setEmail("user@local");
            user.setPasswordHash(passwordEncoder.encode("user123"));
            user.setRole(Role.USER);
            userRepo.save(user);
        }

        // =========================
        // CATEGORIES
        // =========================
        Category action = categoryRepo.save(Category.builder().name("Action").build());
        Category drama = categoryRepo.save(Category.builder().name("Drama").build());
        Category scifi = categoryRepo.save(Category.builder().name("Sci-Fi").build());
        Category comedy = categoryRepo.save(Category.builder().name("Comedy").build());
        Category thriller = categoryRepo.save(Category.builder().name("Thriller").build());

        // =========================
        // MOVIES
        // =========================
        List<Movie> movies = List.of(
                movie(action, "Mad Max: Fury Road", "Post-apocalyptic chase and survival on the road.", "8.1"),
                movie(action, "John Wick", "A retired hitman returns for revenge and justice.", "7.5"),
                movie(action, "Die Hard", "An officer fights terrorists in a skyscraper.", "8.2"),
                movie(action, "The Dark Knight", "Batman faces chaos and the Joker.", "9.0"),
                movie(action, "Gladiator", "A general becomes a gladiator.", "8.5"),

                movie(drama, "The Shawshank Redemption", "Hope and friendship inside a prison.", "9.3"),
                movie(drama, "Forrest Gump", "A simple man’s extraordinary life.", "8.8"),
                movie(drama, "Fight Club", "An underground fight club.", "8.8"),
                movie(drama, "A Beautiful Mind", "A brilliant mathematician's struggle.", "8.2"),
                movie(drama, "The Pursuit of Happyness", "Never give up.", "8.0"),

                movie(scifi, "Interstellar", "A mission beyond Earth to save humanity.", "8.7"),
                movie(scifi, "Inception", "Dreams within dreams.", "8.8"),
                movie(scifi, "The Matrix", "Reality is a simulation.", "8.7"),
                movie(scifi, "Blade Runner 2049", "Future noir mystery.", "8.0"),
                movie(scifi, "Arrival", "Language and time.", "7.9"),

                movie(comedy, "The Hangover", "A wild bachelor party.", "7.7"),
                movie(comedy, "Superbad", "Teen chaos.", "7.6"),
                movie(comedy, "Groundhog Day", "Reliving the same day.", "8.1"),
                movie(comedy, "Home Alone", "Christmas defense.", "7.7"),
                movie(comedy, "The Mask", "Cartoon chaos.", "6.9"),

                movie(thriller, "Se7en", "Seven deadly sins.", "8.6"),
                movie(thriller, "Gone Girl", "Marriage mystery.", "8.1"),
                movie(thriller, "Shutter Island", "Asylum secrets.", "8.2"),
                movie(thriller, "Prisoners", "Desperate search.", "8.2"),
                movie(thriller, "The Silence of the Lambs", "Psychological thriller.", "8.6")
        );

        movieRepo.saveAll(movies);

        // =========================
        // COMMENTS
        // =========================
        Movie interstellar = movieRepo.findByTitleContainingIgnoreCase("Interstellar").stream().findFirst().orElse(null);
        Movie matrix = movieRepo.findByTitleContainingIgnoreCase("Matrix").stream().findFirst().orElse(null);

        if (interstellar != null) {
            commentRepo.save(comment(interstellar, "Algimantas", "Labai stiprus filmas."));
            commentRepo.save(comment(interstellar, "Guest", "Muzika ir emocija 🔥"));
        }
        if (matrix != null) {
            commentRepo.save(comment(matrix, "User", "Klasika."));
        }
    }

    private Movie movie(Category category, String title, String description, String rating) {
        return Movie.builder()
                .category(category)
                .title(title)
                .description(description)
                .imdbRating(new BigDecimal(rating))
                .build();
    }

    private Comment comment(Movie movie, String authorName, String content) {
        return Comment.builder()
                .movie(movie)
                .authorName(authorName)
                .content(content)
                .build();
    }
}
