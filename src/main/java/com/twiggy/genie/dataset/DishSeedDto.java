package com.twiggy.genie.dataset;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.util.Set;

public class DishSeedDto {

    private String id;

    @JsonProperty("restaurant_id")
    private String restaurantId;

    private String name;

    @JsonProperty("veg_type")
    private String vegType;

    @JsonProperty("jain_friendly")
    private Boolean jainFriendly;

    @JsonProperty("spice_level")
    private Integer spiceLevel;

    private Set<String> allergens;

    private BigDecimal price;

    @JsonProperty("prep_minutes")
    private Integer prepMinutes;

    private Double rating;

    // Getters and setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getRestaurantId() { return restaurantId; }
    public void setRestaurantId(String restaurantId) { this.restaurantId = restaurantId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getVegType() { return vegType; }
    public void setVegType(String vegType) { this.vegType = vegType; }

    public Boolean getJainFriendly() { return jainFriendly; }
    public void setJainFriendly(Boolean jainFriendly) { this.jainFriendly = jainFriendly; }

    public Integer getSpiceLevel() { return spiceLevel; }
    public void setSpiceLevel(Integer spiceLevel) { this.spiceLevel = spiceLevel; }

    public Set<String> getAllergens() { return allergens; }
    public void setAllergens(Set<String> allergens) { this.allergens = allergens; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public Integer getPrepMinutes() { return prepMinutes; }
    public void setPrepMinutes(Integer prepMinutes) { this.prepMinutes = prepMinutes; }

    public Double getRating() { return rating; }
    public void setRating(Double rating) { this.rating = rating; }
}