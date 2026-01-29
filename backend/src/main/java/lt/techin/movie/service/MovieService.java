package lt.techin.movie.service;

import lombok.RequiredArgsConstructor;
import lt.techin.movie.entity.Category;
import lt.techin.movie.entity.Movie;
import lt.techin.movie.dto.MovieRequest;
import lt.techin.movie.dto.MovieResponse;
import lt.techin.movie.repo.CategoryRepository;
import lt.techin.movie.repo.MovieRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MovieService {

    private final MovieRepository movieRepo;
    private final CategoryRepository categoryRepo;

    @Transactional(readOnly = true)
    public List<MovieResponse> findAll() {
        return movieRepo.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public MovieResponse findById(Long id) {
        Movie m = movieRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Movie not found: " + id));
        return toResponse(m);
    }

    @Transactional(readOnly = true)
    public List<MovieResponse> searchByTitle(String query) {
        if (query == null || query.trim().isEmpty()) {
            return findAll();
        }
        return movieRepo.findByTitleContainingIgnoreCase(query.trim())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MovieResponse> findByCategory(Long categoryId) {
        return movieRepo.findByCategoryId(categoryId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public MovieResponse create(MovieRequest req) {
        Category category = categoryRepo.findById(req.categoryId())
                .orElseThrow(() -> new BadRequestException("Category not found: " + req.categoryId()));

        Movie saved = movieRepo.save(Movie.builder()
                .title(req.title().trim())
                .description(req.description().trim())
                .imdbRating(req.imdbRating())
                .category(category)
                .build());

        return toResponse(saved);
    }

    @Transactional
    public MovieResponse update(Long id, MovieRequest req) {
        Movie existing = movieRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Movie not found: " + id));

        Category category = categoryRepo.findById(req.categoryId())
                .orElseThrow(() -> new BadRequestException("Category not found: " + req.categoryId()));

        existing.setTitle(req.title().trim());
        existing.setDescription(req.description().trim());
        existing.setImdbRating(req.imdbRating());
        existing.setCategory(category);

        Movie saved = movieRepo.save(existing);
        return toResponse(saved);
    }

    @Transactional
    public void delete(Long id) {
        if (!movieRepo.existsById(id)) {
            throw new NotFoundException("Movie not found: " + id);
        }
        movieRepo.deleteById(id);
    }

    private MovieResponse toResponse(Movie m) {
        return new MovieResponse(
                m.getId(),
                m.getTitle(),
                m.getDescription(),
                m.getImdbRating(),
                m.getCategory().getId(),
                m.getCategory().getName()
        );
    }
}
