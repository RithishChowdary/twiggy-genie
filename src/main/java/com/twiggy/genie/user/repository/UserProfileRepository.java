package com.twiggy.genie.user.repository;

import com.twiggy.genie.user.entity.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {

    @Query("SELECT up FROM UserProfile up WHERE up.user.email = :email")
    Optional<UserProfile> findByUserEmail(@Param("email") String email);

    @Query("SELECT up FROM UserProfile up WHERE up.displayName = :displayName")
    Optional<UserProfile> findByDisplayName(@Param("displayName") String displayName);
}