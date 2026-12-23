package com.twiggy.genie.user.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.experimental.Accessors;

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

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_profile_allergens", joinColumns = @JoinColumn(name = "user_profile_id"))
    @Column(name = "allergen")
    private java.util.Set<String> allergens = new java.util.HashSet<>();

    @Column(name = "default_budget", nullable = false)
    private Integer defaultBudget = 1;

    @Column(name = "created_at", nullable = false, updatable = false)
    private java.time.LocalDateTime createdAt = java.time.LocalDateTime.now();

    @Column(name = "updated_at")
    private java.time.LocalDateTime updatedAt;
}
