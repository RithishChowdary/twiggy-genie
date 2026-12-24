package com.twiggy.genie.user.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Data
@Accessors(chain = true)
@Entity
@Table(name = "user_profiles")
public class UserProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", unique = true)
    private AppUser user;

    @Column(name = "display_name")
    private String displayName;

    @Column(name = "phone_number")
    private String phoneNumber;

    @Column(name = "address_line1")
    private String addressLine1;

    @Column(name = "address_line2")
    private String addressLine2;

    @Column(name = "city")
    private String city;

    @Column(name = "state")
    private String state;

    @Column(name = "postal_code")
    private String postalCode;

    @Column(name = "country")
    private String country;

    @Enumerated(EnumType.STRING)
    @Column(name = "diet", nullable = false)
    private DietPreference diet = DietPreference.VEG;

    @OneToMany(
            mappedBy = "userProfile",
            cascade = {CascadeType.PERSIST, CascadeType.MERGE, CascadeType.REMOVE},
            orphanRemoval = true,
            fetch = FetchType.EAGER
    )
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Set<UserProfileAllergen> allergenEntries = new HashSet<>();

    public Set<String> getAllergens() {
        if (allergenEntries == null) {
            return Set.of();
        }
        return allergenEntries.stream()
                .map(UserProfileAllergen::getAllergen)
                .collect(Collectors.toCollection(HashSet::new));
    }

    public UserProfile setAllergens(Set<String> allergens) {
        if (allergenEntries == null) {
            allergenEntries = new HashSet<>();
        }
        allergenEntries.clear();
        if (allergens != null) {
            for (String allergen : allergens) {
                if (allergen == null) {
                    continue;
                }
                String normalized = allergen.trim();
                if (normalized.isEmpty()) {
                    continue;
                }
                allergenEntries.add(new UserProfileAllergen()
                        .setUserProfile(this)
                        .setAllergen(normalized));
            }
        }
        return this;
    }

    @Column(name = "default_budget", nullable = false)
    private Integer defaultBudget = 1;

    @Column(name = "created_at", nullable = false, updatable = false)
    private java.time.LocalDateTime createdAt = java.time.LocalDateTime.now();

    @Column(name = "updated_at")
    private java.time.LocalDateTime updatedAt;
}
