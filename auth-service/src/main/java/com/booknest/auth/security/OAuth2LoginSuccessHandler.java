package com.booknest.auth.security;

import com.booknest.auth.config.JwtUtil;
import com.booknest.auth.entity.User;
import com.booknest.auth.repository.UserRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Component
@RequiredArgsConstructor
public class OAuth2LoginSuccessHandler implements AuthenticationSuccessHandler {

    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;

    @Value("${app.frontend.url:http://localhost:3000}")
    private String frontendUrl;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        OAuth2User oauthUser = (OAuth2User) authentication.getPrincipal();

        String githubEmail = oauthUser.getAttribute("email");
        String githubName = oauthUser.getAttribute("name");
        String githubLogin = oauthUser.getAttribute("login");
        if (githubEmail == null || githubEmail.isBlank()) {
            if (githubLogin != null && !githubLogin.isBlank()) {
                githubEmail = githubLogin + "@users.noreply.github.com";
            } else {
                response.sendRedirect(frontendUrl + "/login?oauth=error");
                return;
            }
        }

        final String email = githubEmail;
        final String name = githubName;
        final String login = githubLogin;

        User user = userRepository.findByEmail(email).orElseGet(() -> {
            User created = new User();
            created.setEmail(email);
            created.setFullName(name != null && !name.isBlank()
                    ? name
                    : (login != null && !login.isBlank() ? login : email.split("@")[0]));
            created.setRole("CUSTOMER");
            created.setProvider("GITHUB");
            created.setActive(true);
            return userRepository.save(created);
        });

        if (!user.isActive()) {
            response.sendRedirect(frontendUrl + "/login?oauth=suspended");
            return;
        }

        if (!"GITHUB".equalsIgnoreCase(user.getProvider())) {
            user.setProvider("GITHUB");
            user = userRepository.save(user);
        }

        String token = jwtUtil.generateToken(user.getEmail(), user.getUserId(), user.getRole());
        String redirectUrl = frontendUrl + "/login?oauth=success"
                + "&token=" + URLEncoder.encode(token, StandardCharsets.UTF_8)
                + "&userId=" + user.getUserId()
                + "&fullName=" + URLEncoder.encode(user.getFullName(), StandardCharsets.UTF_8)
                + "&email=" + URLEncoder.encode(user.getEmail(), StandardCharsets.UTF_8)
                + "&role=" + URLEncoder.encode(user.getRole(), StandardCharsets.UTF_8);

        response.sendRedirect(redirectUrl);
    }
}