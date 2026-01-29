package lt.techin.movie.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                // React + session cookie: egzaminui/dev paprasčiausia.
                .csrf(csrf -> csrf.disable())

                // H2 console frame
                .headers(h -> h.frameOptions(f -> f.disable()))

                // Jei FE/BE skirtingi origin'ai (5173 -> 8080), su cookies reikia CORS + credentials
                .cors(Customizer.withDefaults())

                // Session-based auth
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))

                .authorizeHttpRequests(auth -> auth
                        // Preflight (kad neatsitrenktum į CORS)
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // Public endpoints
                        .requestMatchers(
                                "/api/health",
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/h2-console/**"
                        ).permitAll()

                        // Public GET
                        .requestMatchers(HttpMethod.GET,
                                "/api/categories/**",
                                "/api/movies/**"
                        ).permitAll()

                        // Comments - guest gali GET ir POST
                        .requestMatchers(HttpMethod.GET, "/api/movies/*/comments").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/movies/*/comments").permitAll()

                        // Auth endpoints
                        .requestMatchers("/api/auth/**").permitAll()

                        // Admin CRUD
                        .requestMatchers(HttpMethod.POST, "/api/categories/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/categories/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/categories/**").hasRole("ADMIN")

                        .requestMatchers(HttpMethod.POST, "/api/movies/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/movies/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/movies/**").hasRole("ADMIN")

                        // visa kita - auth
                        .anyRequest().authenticated()
                )

                .httpBasic(b -> b.disable())
                .formLogin(f -> f.disable())

                // ✅ Naudojam Spring logout, bet su mūsų endpointu
                .logout(logout -> logout
                        .logoutUrl("/api/auth/logout")
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .deleteCookies("JSESSIONID")
                );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
