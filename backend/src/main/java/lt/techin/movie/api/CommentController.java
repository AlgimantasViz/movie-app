package lt.techin.movie.api;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lt.techin.movie.dto.CommentRequest;
import lt.techin.movie.dto.CommentResponse;
import lt.techin.movie.service.CommentService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/movies/{movieId}/comments")
public class CommentController {

    private final CommentService service;

    @GetMapping
    public List<CommentResponse> list(@PathVariable Long movieId) {
        return service.findByMovie(movieId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CommentResponse add(@PathVariable Long movieId, @Valid @RequestBody CommentRequest req) {
        return service.add(movieId, req);
    }
}
