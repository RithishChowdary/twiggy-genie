package com.twiggy.genie.restaurant.repository;

import com.twiggy.genie.restaurant.entity.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, String> {

    @Query("SELECT r FROM Restaurant r WHERE r.city = :city")
    List<Restaurant> findByCity(@Param("city") String city);

    @Query("SELECT r FROM Restaurant r WHERE r.cuisine = :cuisine")
    List<Restaurant> findByCuisine(@Param("cuisine") String cuisine);

    @Query("SELECT r FROM Restaurant r WHERE r.id = :id")
    Optional<Restaurant> findById(@Param("id") String id);

    @Query("SELECT r FROM Restaurant r WHERE r.isOpen = true")
    List<Restaurant> findOpenRestaurants();
}