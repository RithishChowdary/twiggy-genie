package com.twiggy.genie.user;

import com.twiggy.genie.user.entity.AppUser;
import com.twiggy.genie.user.entity.UserProfile;
import com.twiggy.genie.user.repository.AppUserRepository;
import com.twiggy.genie.user.repository.UserProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final AppUserRepository appUserRepository;
    private final UserProfileRepository userProfileRepository;

    public UserController(AppUserRepository appUserRepository, UserProfileRepository userProfileRepository) {
        this.appUserRepository = appUserRepository;
        this.userProfileRepository = userProfileRepository;
    }

    @GetMapping("/me")
    public Map<String, Object> me(@AuthenticationPrincipal Jwt jwt) {
        return profileForEmail(jwt.getSubject());
    }

    @GetMapping("/{id}")
    public Map<String, Object> byId(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        AppUser authenticated = appUserRepository.findByEmail(jwt.getSubject())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        if (!authenticated.getId().equals(id)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return profileForEmail(jwt.getSubject());
    }

    private Map<String, Object> profileForEmail(String email) {
        UserProfile profile = userProfileRepository.findByUserEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return Map.of(
                "id", profile.getUser().getId(),
                "email", profile.getUser().getEmail(),
                "city", profile.getCity() == null ? "" : profile.getCity(),
                "diet", profile.getDiet().name(),
                "allergens", profile.getAllergens(),
                "defaultBudget", profile.getDefaultBudget()
        );
    }
}
