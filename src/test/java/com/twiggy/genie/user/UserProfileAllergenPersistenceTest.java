package com.twiggy.genie.user;

import com.twiggy.genie.user.entity.AppUser;
import com.twiggy.genie.user.entity.UserProfile;
import com.twiggy.genie.user.repository.AppUserRepository;
import com.twiggy.genie.user.repository.UserProfileRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class UserProfileAllergenPersistenceTest {

    @Autowired
    private AppUserRepository appUserRepository;

    @Autowired
    private UserProfileRepository userProfileRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void createsReadsUpdatesRemovesAndDeduplicatesAllergens() {
        AppUser user = appUserRepository.saveAndFlush(new AppUser()
                .setEmail("allergen-test@example.com")
                .setPassword("password")
                .setFirstName("Allergen")
                .setLastName("Test"));

        UserProfile profile = new UserProfile()
                .setUser(user)
                .setAllergens(Set.of("dairy", "peanut"));
        profile = userProfileRepository.saveAndFlush(profile);

        entityManager.clear();
        profile = userProfileRepository.findById(profile.getId()).orElseThrow();
        assertEquals(Set.of("dairy", "peanut"), profile.getAllergens());

        profile.setAllergens(Set.of("gluten"));
        profile = userProfileRepository.saveAndFlush(profile);
        entityManager.clear();
        profile = userProfileRepository.findById(profile.getId()).orElseThrow();
        assertEquals(Set.of("gluten"), profile.getAllergens());

        profile.setAllergens(Set.of());
        profile = userProfileRepository.saveAndFlush(profile);
        entityManager.clear();
        profile = userProfileRepository.findById(profile.getId()).orElseThrow();
        assertTrue(profile.getAllergens().isEmpty());

        Set<String> duplicateInput = new HashSet<>();
        duplicateInput.add("dairy");
        duplicateInput.add("dairy");
        profile.setAllergens(duplicateInput);
        userProfileRepository.saveAndFlush(profile);
        assertEquals(Set.of("dairy"), profile.getAllergens());
    }

    @Test
    void databaseRejectsDuplicateProfileAllergenPairs() {
        AppUser user = appUserRepository.saveAndFlush(new AppUser()
                .setEmail("allergen-duplicate@example.com")
                .setPassword("password")
                .setFirstName("Allergen")
                .setLastName("Duplicate"));

        UserProfile profile = userProfileRepository.saveAndFlush(new UserProfile()
                .setUser(user)
                .setAllergens(Set.of("dairy")));

        assertThrows(PersistenceException.class, () ->
                entityManager.createNativeQuery(
                                "insert into user_profile_allergens (user_profile_id, allergen) values (?1, ?2)")
                        .setParameter(1, profile.getId())
                        .setParameter(2, "dairy")
                        .executeUpdate());
    }
}
