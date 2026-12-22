package com.twiggy.genie.dish.entity;

import com.twiggy.genie.restaurant.entity.Restaurant;
import jakarta.persistence.*;
import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.util.Set;

@Data
@Accessors(chain = true)
@Entity
@Table(name = "dishes")
public class Dish {

    @Id
    private String id;

    @ManyToOne
    @JoinColumn(name = "restaurant_id", nullable = false)
    private Restaurant restaurant;

    @Column(nullable = false)
    private String name;

    @Convert(converter = DishTypeConverter.class)
    @Column(name = "veg_type", nullable = false, columnDefinition = "varchar(10)")
    private DishType vegType;

    @Column(name = "jain_friendly", nullable = false)
    private boolean jainFriendly;

    @Column(name = "spice_level", nullable = false)
    private int spiceLevel;

    @Column(columnDefinition = "text")
    private Set<String> allergens;

    @Column(name = "price", precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "prep_minutes", nullable = false)
    private int prepMinutes;

    @Column(name = "rating")
    private Double rating;
}