package com.twiggy.genie.dataset;

import com.fasterxml.jackson.annotation.JsonProperty;

public class RestaurantSeedDto {

    private String id;
    private String name;
    private String city;
    private String cuisine;
    private String description;
    private Double lat;
    private Double lng;
    private Double rating;

    @JsonProperty("open_hours")
    private String openHours;

    @JsonProperty("is_open")
    private Boolean isOpen;

    @JsonProperty("price_band")
    private Integer priceBand;

    // Getters and setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getCuisine() { return cuisine; }
    public void setCuisine(String cuisine) { this.cuisine = cuisine; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Double getLat() { return lat; }
    public void setLat(Double lat) { this.lat = lat; }

    public Double getLng() { return lng; }
    public void setLng(Double lng) { this.lng = lng; }

    public Double getRating() { return rating; }
    public void setRating(Double rating) { this.rating = rating; }

    public String getOpenHours() { return openHours; }
    public void setOpenHours(String openHours) { this.openHours = openHours; }

    public Boolean getIsOpen() { return isOpen; }
    public void setIsOpen(Boolean isOpen) { this.isOpen = isOpen; }

    public Integer getPriceBand() { return priceBand; }
    public void setPriceBand(Integer priceBand) { this.priceBand = priceBand; }
}