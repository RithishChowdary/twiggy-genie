package com.twiggy.genie.restaurant.service;

import com.twiggy.genie.dish.entity.Dish;
import com.twiggy.genie.dish.entity.DishType;
import com.twiggy.genie.dish.repository.DishRepository;
import com.twiggy.genie.restaurant.dto.RestaurantMenuResponse;
import com.twiggy.genie.restaurant.dto.RestaurantSearchResponse;
import com.twiggy.genie.restaurant.entity.Restaurant;
import com.twiggy.genie.restaurant.repository.RestaurantRepository;
import com.twiggy.genie.user.entity.UserProfile;
import com.twiggy.genie.user.repository.UserProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class RestaurantCommerceService {

    private final RestaurantRepository restaurantRepository;
    private final DishRepository dishRepository;
    private final UserProfileRepository userProfileRepository;
    private final DietaryCompatibilityService dietaryCompatibilityService;
    private final DeliveryEtaService deliveryEtaService;

    public RestaurantCommerceService(RestaurantRepository restaurantRepository,
                                     DishRepository dishRepository,
                                     UserProfileRepository userProfileRepository,
                                     DietaryCompatibilityService dietaryCompatibilityService,
                                     DeliveryEtaService deliveryEtaService) {
        this.restaurantRepository = restaurantRepository;
        this.dishRepository = dishRepository;
        this.userProfileRepository = userProfileRepository;
        this.dietaryCompatibilityService = dietaryCompatibilityService;
        this.deliveryEtaService = deliveryEtaService;
    }

    public java.util.List<RestaurantSearchResponse> search(String email, String city, String cuisine,
                                                            Double minRating, Integer maxPriceBand,
                                                            BigDecimal maxDishPrice, Boolean vegOnly,
                                                            Integer maxDeliveryMinutes,
                                                            Double deliveryLatitude, Double deliveryLongitude) {
        UserProfile profile = profile(email);
        String effectiveCity = city != null && !city.isBlank() ? city : profile.getCity();
        if (effectiveCity == null || effectiveCity.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "City is required");
        }

        boolean hasCoordinates = deliveryLatitude != null || deliveryLongitude != null;
        if (hasCoordinates && (deliveryLatitude == null || deliveryLongitude == null)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Both deliveryLatitude and deliveryLongitude are required");
        }
        DeliveryEtaService.Coordinates origin;
        if (hasCoordinates) {
            origin = new DeliveryEtaService.Coordinates(deliveryLatitude, deliveryLongitude);
        } else {
            origin = deliveryEtaService.cityCentre(effectiveCity);
        }

        java.util.List<RestaurantSearchResponse> results = new java.util.ArrayList<>();
        for (Restaurant restaurant : restaurantRepository.findAll()) {
            if (!restaurant.isOpen()) {
                continue;
            }
            if (!equalsIgnoreCase(restaurant.getCity(), effectiveCity)) {
                continue;
            }
            if (cuisine != null && !cuisine.isBlank()
                    && !equalsIgnoreCase(restaurant.getCuisine(), cuisine)) {
                continue;
            }
            if (minRating != null
                    && (restaurant.getRating() == null || restaurant.getRating() < minRating)) {
                continue;
            }
            if (maxPriceBand != null
                    && (restaurant.getPriceBand() == null || restaurant.getPriceBand() > maxPriceBand)) {
                continue;
            }

            java.util.List<Dish> compatible = dishRepository.findByRestaurantId(restaurant.getId()).stream()
                    .filter(dish -> dietaryCompatibilityService.isCompatible(dish, profile))
                    .filter(dish -> Boolean.TRUE.equals(vegOnly) ? dish.getVegType() == DishType.VEG : true)
                    .filter(dish -> maxDishPrice == null
                            || (dish.getPrice() != null && dish.getPrice().compareTo(maxDishPrice) <= 0))
                    .toList();
            if (compatible.isEmpty()) {
                continue;
            }

            DeliveryEtaService.Coordinates destination;
            if (restaurant.getLat() != null && restaurant.getLng() != null) {
                destination = new DeliveryEtaService.Coordinates(restaurant.getLat(), restaurant.getLng());
            } else {
                destination = deliveryEtaService.cityCentre(restaurant.getCity());
            }
            Dish fastest = compatible.stream()
                    .min(Comparator.comparingInt(Dish::getPrepMinutes))
                    .orElseThrow();
            int eta = deliveryEtaService.estimatedMinutes(origin, destination, fastest.getPrepMinutes());
            if (maxDeliveryMinutes != null && eta > maxDeliveryMinutes) {
                continue;
            }

            java.util.List<RestaurantSearchResponse.DishSummary> dishes = compatible.stream()
                    .map(dish -> new RestaurantSearchResponse.DishSummary(
                            dish.getId(), dish.getName(), dish.getVegType().name(), dish.getPrice(),
                            dish.getPrepMinutes()))
                    .toList();
            results.add(new RestaurantSearchResponse(
                    restaurant.getId(), restaurant.getName(), restaurant.getCity(), restaurant.getCuisine(),
                    restaurant.getRating(), restaurant.getPriceBand(), restaurant.isOpen(), eta, dishes));
        }
        return results;
    }

    public RestaurantMenuResponse menu(String email, String restaurantId) {
        UserProfile profile = profile(email);
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Restaurant not found"));
        java.util.List<RestaurantMenuResponse.MenuDish> dishes = dishRepository.findByRestaurantId(restaurantId).stream()
                .map(dish -> new RestaurantMenuResponse.MenuDish(
                        dish.getId(),
                        dish.getName(),
                        dish.getVegType().name(),
                        dish.getPrice(),
                        dish.getRating(),
                        dish.getSpiceLevel(),
                        dish.getPrepMinutes(),
                        normalize(dish.getAllergens()),
                        dish.isJainFriendly(),
                        dietaryCompatibilityService.isCompatible(dish, profile)))
                .toList();
        return new RestaurantMenuResponse(
                restaurant.getId(), restaurant.getName(), restaurant.getCity(), restaurant.getCuisine(),
                restaurant.getRating(), restaurant.getPriceBand(), restaurant.isOpen(),
                restaurant.isOpen(), restaurant.getOpenHours(), dishes);
    }

    private UserProfile profile(String email) {
        return userProfileRepository.findByUserEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "User profile not found"));
    }

    private boolean equalsIgnoreCase(String left, String right) {
        return left != null && right != null
                && left.trim().equalsIgnoreCase(right.trim());
    }

    private Set<String> normalize(Set<String> allergens) {
        if (allergens == null) {
            return Set.of();
        }
        return allergens.stream()
                .filter(value -> value != null && !value.isBlank())
                .map(value -> value.trim().toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());
    }
}
