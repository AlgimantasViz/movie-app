package lt.techin.movie.auth.dto;

public record AuthMeResponse(
        boolean authenticated,
        String email,
        String role
) {}
