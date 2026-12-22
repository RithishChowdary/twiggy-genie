package com.twiggy.genie.restaurant.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
@Entity
@Table(name = "restaurants")
public class Restaurant {

    @Id
    private String id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String city;

    @Column(nullable = false)
    private String cuisine;

    @Column(columnDefinition = "text")
    private String description;

    @Column(name = "lat")
    private Double lat;

    @Column(name = "lng")
    private Double lng;

    @Column(name = "rating")
    private Double rating;

    @Column(nullable = false)
    private String openHours;

    @Column(name = "is_open", nullable = false)
    private boolean isOpen;

    @Column(name = "price_band")
    private Integer priceBand;
}