package com.twiggy.genie.dish.repository;

import com.twiggy.genie.dish.entity.Dish;
import com.twiggy.genie.dish.entity.DishType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface DishRepository extends JpaRepository<Dish, String> {

    @Query("SELECT d FROM Dish d WHERE d.restaurant.id = :restaurantId")
    List<Dish> findByRestaurantId(@Param("restaurantId") String restaurantId);

    @Query("SELECT d FROM Dish d WHERE d.vegType = :vegType")
    List<Dish> findByVegType(@Param("vegType") DishType vegType);

    @Query("SELECT d FROM Dish d WHERE d.spiceLevel = :spiceLevel")
    List<Dish> findBySpiceLevel(@Param("spiceLevel") int spiceLevel);

    @Query("SELECT d FROM Dish d WHERE d.name LIKE CONCAT('%', :name, '%')")
    List<Dish> findByNameContaining(@Param("name") String name);

    @Query("SELECT d FROM Dish d WHERE d.jainFriendly = true")
    List<Dish> findJainFriendlyDishes();
}