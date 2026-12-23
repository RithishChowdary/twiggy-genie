package com.twiggy.genie.restaurant;

import com.twiggy.genie.restaurant.dto.RestaurantMenuResponse;
import com.twiggy.genie.restaurant.dto.RestaurantSearchResponse;
import com.twiggy.genie.restaurant.service.RestaurantCommerceService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    private final RestaurantCommerceService restaurantCommerceService;

    public RestaurantController(RestaurantCommerceService restaurantCommerceService) {
        this.restaurantCommerceService = restaurantCommerceService;
    }

    @GetMapping
    public List<RestaurantSearchResponse> search(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String cuisine,
            @RequestParam(required = false) Double minRating,
            @RequestParam(required = false) Integer maxPriceBand,
            @RequestParam(required = false) BigDecimal maxDishPrice,
            @RequestParam(required = false) Boolean vegOnly,
            @RequestParam(required = false) Integer maxDeliveryMinutes,
            @RequestParam(required = false) Double deliveryLatitude,
            @RequestParam(required = false) Double deliveryLongitude) {
        return restaurantCommerceService.search(jwt.getSubject(), city, cuisine, minRating, maxPriceBand,
                maxDishPrice, vegOnly, maxDeliveryMinutes, deliveryLatitude, deliveryLongitude);
    }

    @GetMapping("/{restaurantId}/menu")
    public RestaurantMenuResponse menu(@AuthenticationPrincipal Jwt jwt,
                                       @PathVariable String restaurantId) {
        return restaurantCommerceService.menu(jwt.getSubject(), restaurantId);
    }
}
