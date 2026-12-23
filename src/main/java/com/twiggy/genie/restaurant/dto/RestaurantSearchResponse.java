package com.twiggy.genie.restaurant.dto;

import java.math.BigDecimal;
import java.util.List;

public record RestaurantSearchResponse(
        String id,
        String name,
        String city,
        String cuisine,
        Double rating,
        Integer priceBand,
        boolean open,
        Integer estimatedDeliveryMinutes,
        List<DishSummary> matchingDishes) {

    public record DishSummary(String id, String name, String dishType, BigDecimal price,
                              Integer preparationMinutes) {}
}
