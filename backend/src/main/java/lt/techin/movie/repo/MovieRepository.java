package lt.techin.movie.repo;

import lt.techin.movie.entity.Movie;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MovieRepository extends JpaRepository<Movie, Long> {
    List<Movie> findByTitleContainingIgnoreCase(String query);
    List<Movie> findByCategoryId(Long categoryId);
}
