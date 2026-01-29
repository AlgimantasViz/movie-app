package lt.techin.movie.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lt.techin.movie.auth.dto.AuthMeResponse;
import lt.techin.movie.auth.dto.LoginRequest;
import lt.techin.movie.auth.dto.RegisterRequest;
import lt.techin.movie.user.Role;
import lt.techin.movie.user.User;
import lt.techin.movie.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest req) {
        String email = req.email().trim().toLowerCase();

        if (userRepository.existsByEmailIgnoreCase(email)) {
            return ResponseEntity.badRequest().body("Email already exists");
        }

        User u = new User();
        u.setEmail(email);
        u.setPasswordHash(passwordEncoder.encode(req.password()));

        // ✅ Rekomendacija egzaminui: registruotas = USER, o ADMIN seed’inam DataInitializer’yje
        u.setRole(Role.USER);

        userRepository.save(u);
        return ResponseEntity.ok("Registered");
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest req, HttpServletRequest request) {

        String email = req.email().trim().toLowerCase();

        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, req.password())
        );

        SecurityContextHolder.getContext().setAuthentication(auth);

        // ✅ sukuria JSESSIONID cookie
        request.getSession(true);

        return ResponseEntity.ok("OK");
    }

    @GetMapping("/me")
    public ResponseEntity<AuthMeResponse> me() {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();

        if (a == null || !a.isAuthenticated() || "anonymousUser".equals(a.getPrincipal())) {
            return ResponseEntity.ok(new AuthMeResponse(false, null, null));
        }

        String email = a.getName();
        String role = a.getAuthorities().stream().findFirst().map(Object::toString).orElse(null); // ROLE_ADMIN/ROLE_USER

        return ResponseEntity.ok(new AuthMeResponse(true, email, role));
    }

    // ✅ Nebereikia custom logout metodo jei SecurityConfig turi .logoutUrl("/api/auth/logout")
    // FE tiesiog daro POST /api/auth/logout su credentials: "include"
}
