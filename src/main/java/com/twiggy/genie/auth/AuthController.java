package com.twiggy.genie.auth;

import com.twiggy.genie.user.entity.AppUser;
import com.twiggy.genie.user.entity.UserProfile;
import com.twiggy.genie.user.repository.AppUserRepository;
import com.twiggy.genie.user.repository.UserProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class AuthController {

    private final AuthService authService;
    private final AppUserRepository appUserRepository;
    private final UserProfileRepository userProfileRepository;

    public AuthController(AuthService authService, AppUserRepository appUserRepository,
                          UserProfileRepository userProfileRepository) {
        this.authService = authService;
        this.appUserRepository = appUserRepository;
        this.userProfileRepository = userProfileRepository;
    }

    @PostMapping("/eval/token")
    public AuthDtos.TokenResponse evaluationToken(@RequestBody AuthDtos.EvaluationTokenRequest request) {
        return new AuthDtos.TokenResponse(authService.evaluationToken(request));
    }

    @PostMapping("/auth/register")
    public AuthDtos.TokenResponse register(@RequestBody AuthDtos.RegisterRequest request) {
        return new AuthDtos.TokenResponse(authService.register(request));
    }

    @PostMapping("/auth/login")
    public AuthDtos.TokenResponse login(@RequestBody AuthDtos.LoginRequest request) {
        return new AuthDtos.TokenResponse(authService.login(request));
    }

    @GetMapping("/auth/me")
    public Map<String, Object> me(@AuthenticationPrincipal Jwt jwt) {
        AppUser user = appUserRepository.findByEmail(jwt.getSubject())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        UserProfile profile = userProfileRepository.findByUserEmail(jwt.getSubject())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return Map.of(
                "userId", user.getId(),
                "email", user.getEmail(),
                "city", profile.getCity() == null ? "" : profile.getCity(),
                "diet", profile.getDiet().name(),
                "defaultBudget", profile.getDefaultBudget(),
                "allergens", profile.getAllergens()
        );
    }
}
