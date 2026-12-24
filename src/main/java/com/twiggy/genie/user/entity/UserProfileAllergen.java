package com.twiggy.genie.user.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@NoArgsConstructor
@Accessors(chain = true)
@Entity
@Table(
        name = "user_profile_allergens",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_user_profile_allergen",
                columnNames = {"user_profile_id", "allergen"}
        ),
        indexes = @Index(
                name = "idx_user_profile_allergen_profile",
                columnList = "user_profile_id"
        )
)
public class UserProfileAllergen {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_profile_id", nullable = false)
    private UserProfile userProfile;

    @Column(name = "allergen", nullable = false, length = 255)
    private String allergen;
}
