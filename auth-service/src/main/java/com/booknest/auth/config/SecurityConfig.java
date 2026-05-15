package com.booknest.auth.config;

import com.booknest.auth.security.OAuth2LoginSuccessHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final OAuth2LoginSuccessHandler oAuth2LoginSuccessHandler;

    // Injected via constructor to keep the bean explicit and testable without Spring context
    public SecurityConfig(OAuth2LoginSuccessHandler oAuth2LoginSuccessHandler) {
        this.oAuth2LoginSuccessHandler = oAuth2LoginSuccessHandler;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())   // Stateless JWT auth — no session cookies, so CSRF is not applicable
                .cors(cors -> cors.disable())   // ← CORS handled by Gateway ONLY
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll()) // Auth enforced at the Gateway layer; all requests are permitted here
                .oauth2Login(oauth -> oauth.successHandler(oAuth2LoginSuccessHandler)) // On successful OAuth2 login, delegate to custom handler to issue JWT
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)); // Session needed temporarily for OAuth2 authorization code flow
        return http.build();
    }

    /**
     * BCrypt with strength 12 — balances security and performance.
     * Strength 10 is the default; 12 adds ~4x more hashing rounds for better brute-force resistance.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }
}