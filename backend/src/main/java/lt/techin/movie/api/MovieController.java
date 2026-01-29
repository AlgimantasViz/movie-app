package lt.techin.movie.api;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lt.techin.movie.dto.MovieRequest;
import lt.techin.movie.dto.MovieResponse;
import lt.techin.movie.service.MovieService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/movies")
@RequiredArgsConstructor
public class MovieController {

    private final MovieService movieService;

    // GET /api/movies
    // GET /api/movies?query=inter
    @GetMapping
    public List<MovieResponse> findAll(@RequestParam(required = false) String query) {
        if (query != null && !query.trim().isEmpty()) {
            return movieService.searchByTitle(query);
        }
        return movieService.findAll();
    }

    @GetMapping("/{id}")
    public MovieResponse findById(@PathVariable Long id) {
        return movieService.findById(id);
    }

    // optional: GET /api/movies/by-category/{categoryId}
    @GetMapping("/by-category/{categoryId}")
    public List<MovieResponse> findByCategory(@PathVariable Long categoryId) {
        return movieService.findByCategory(categoryId);
    }

    @PostMapping
    public ResponseEntity<MovieResponse> create(@Valid @RequestBody MovieRequest req) {
        MovieResponse created = movieService.create(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public MovieResponse update(@PathVariable Long id, @Valid @RequestBody MovieRequest req) {
        return movieService.update(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        movieService.delete(id);
    }
}
