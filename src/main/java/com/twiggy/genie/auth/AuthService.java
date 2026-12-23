package com.twiggy.genie.auth;

import com.twiggy.genie.user.entity.AppUser;
import com.twiggy.genie.user.entity.DietPreference;
import com.twiggy.genie.user.entity.UserProfile;
import com.twiggy.genie.user.repository.AppUserRepository;
import com.twiggy.genie.user.repository.UserProfileRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class AuthService {

    private final AppUserRepository appUserRepository;
    private final UserProfileRepository userProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(AppUserRepository appUserRepository, UserProfileRepository userProfileRepository,
                       PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.appUserRepository = appUserRepository;
        this.userProfileRepository = userProfileRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public String evaluationToken(AuthDtos.EvaluationTokenRequest request) {
        DietPreference diet = requireDiet(request.diet());
        requirePositiveBudget(request.budget(), "budget");
        requireText(request.city(), "city");

        AppUser user = new AppUser();
        user.setEmail("eval-" + UUID.randomUUID() + "@twiggy.local");
        user.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));
        user.setFirstName("Evaluation");
        user.setLastName("User");
        appUserRepository.save(user);

        UserProfile profile = new UserProfile();
        profile.setUser(user);
        profile.setCity(requireText(request.city(), "city"));
        profile.setDiet(diet);
        profile.setAllergens(normalizeAllergens(request.allergens()));
        profile.setDefaultBudget(request.budget());
        userProfileRepository.save(profile);

        return jwtService.generateToken(user.getEmail());
    }

    @Transactional
    public String register(AuthDtos.RegisterRequest request) {
        String email = requireText(request.email(), "email").toLowerCase(Locale.ROOT);
        if (appUserRepository.findByEmail(email).isPresent()) {
            throw new AuthException("Email already registered", 409);
        }
        String password = requireText(request.password(), "password");
        DietPreference diet = requireDiet(request.diet());
        requirePositiveBudget(request.defaultBudget(), "defaultBudget");

        AppUser user = new AppUser();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setFirstName(email.substring(0, email.indexOf('@')));
        user.setLastName("User");
        appUserRepository.save(user);

        UserProfile profile = new UserProfile();
        profile.setUser(user);
        profile.setDisplayName(user.getFirstName());
        profile.setAddressLine1(request.address());
        profile.setCity(request.city());
        profile.setDiet(diet);
        profile.setAllergens(normalizeAllergens(request.allergens()));
        profile.setDefaultBudget(request.defaultBudget());
        userProfileRepository.save(profile);

        return jwtService.generateToken(user.getEmail());
    }

    public String login(AuthDtos.LoginRequest request) {
        String email = requireText(request.email(), "email").toLowerCase(Locale.ROOT);
        String password = requireText(request.password(), "password");
        AppUser user = appUserRepository.findByEmail(email)
                .orElseThrow(() -> new AuthException("Invalid credentials", 401));
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new AuthException("Invalid credentials", 401);
        }
        return jwtService.generateToken(user.getEmail());
    }

    private static DietPreference requireDiet(String value) {
        DietPreference diet = DietPreference.fromRequest(value);
        if (diet == null) {
            throw new AuthException("Invalid diet", 400);
        }
        return diet;
    }

    private static void requirePositiveBudget(Integer budget, String field) {
        if (budget == null || budget <= 0) {
            throw new AuthException(field + " must be positive", 400);
        }
    }

    private static String requireText(String value, String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new AuthException(field + " is required", 400);
        }
        return value.trim();
    }

    private static HashSet<String> normalizeAllergens(List<String> allergens) {
        HashSet<String> normalized = new HashSet<>();
        if (allergens != null) {
            for (String allergen : allergens) {
                if (allergen != null && !allergen.trim().isEmpty()) {
                    normalized.add(allergen.trim().toLowerCase(Locale.ROOT));
                }
            }
        }
        return normalized;
    }
}
