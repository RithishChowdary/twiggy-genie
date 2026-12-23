package com.twiggy.genie.restaurant.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

public record RestaurantMenuResponse(
        String id,
        String name,
        String city,
        String cuisine,
        Double rating,
        Integer priceBand,
        boolean open,
        boolean canAcceptOrders,
        String openHours,
        List<MenuDish> dishes) {

    public record MenuDish(
            String id,
            String name,
            String dishType,
            BigDecimal price,
            Double rating,
            Integer spiceLevel,
            Integer preparationMinutes,
            Set<String> allergens,
            boolean jainFriendly,
            boolean compatible) {}
}
