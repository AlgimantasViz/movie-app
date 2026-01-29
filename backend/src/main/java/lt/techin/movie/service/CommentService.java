package lt.techin.movie.service;

import lombok.RequiredArgsConstructor;
import lt.techin.movie.entity.Comment;
import lt.techin.movie.entity.Movie;
import lt.techin.movie.dto.CommentRequest;
import lt.techin.movie.dto.CommentResponse;
import lt.techin.movie.repo.CommentRepository;
import lt.techin.movie.repo.MovieRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepo;
    private final MovieRepository movieRepo;

    @Transactional(readOnly = true)
    public List<CommentResponse> findByMovie(Long movieId) {
        return commentRepo.findByMovieIdOrderByCreatedAtDesc(movieId)
                .stream()
                .map(c -> new CommentResponse(c.getId(), c.getAuthorName(), c.getContent(), c.getCreatedAt()))
                .toList();
    }

    @Transactional
    public CommentResponse add(Long movieId, CommentRequest req) {
        Movie movie = movieRepo.findById(movieId)
                .orElseThrow(() -> new NotFoundException("Movie not found: " + movieId));

        Comment saved = commentRepo.save(Comment.builder()
                .movie(movie)
                .authorName(req.authorName().trim())
                .content(req.content().trim())
                .build());

        return new CommentResponse(saved.getId(), saved.getAuthorName(), saved.getContent(), saved.getCreatedAt());
    }
}
