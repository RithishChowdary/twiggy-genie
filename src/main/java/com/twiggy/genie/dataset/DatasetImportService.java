package com.twiggy.genie.dataset;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.twiggy.genie.dish.entity.Dish;
import com.twiggy.genie.dish.entity.DishType;
import com.twiggy.genie.dish.repository.DishRepository;
import com.twiggy.genie.restaurant.entity.Restaurant;
import com.twiggy.genie.restaurant.repository.RestaurantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class DatasetImportService {

    private static final int TARGET_RESTAURANTS = 120;
    private static final int TARGET_DISHES = 3000;

    private final ObjectMapper jsonMapper;
    private final RestaurantRepository restaurantRepository;
    private final DishRepository dishRepository;

    @Transactional
    public void importDatasets() {
        log.info("Starting dataset import...");

        Map<String, Restaurant> restaurants = importRestaurants();
        int missingReferences = importDishes(restaurants);

        long restaurantsPersisted = restaurantRepository.count();
        long dishesPersisted = dishRepository.count();
        if (restaurantsPersisted != TARGET_RESTAURANTS) {
            throw new IllegalStateException("Expected " + TARGET_RESTAURANTS
                    + " restaurants, but found " + restaurantsPersisted);
        }
        if (dishesPersisted != TARGET_DISHES) {
            throw new IllegalStateException("Expected " + TARGET_DISHES
                    + " dishes, but found " + dishesPersisted);
        }

        log.info("Restaurants expected: {}", TARGET_RESTAURANTS);
        log.info("Restaurants persisted: {}", restaurantsPersisted);
        log.info("Dishes expected: {}", TARGET_DISHES);
        log.info("Dishes persisted: {}", dishesPersisted);
        log.info("Missing references: {}", missingReferences);
    }

    private Map<String, Restaurant> importRestaurants() {
        List<RestaurantSeedDto> seeds;
        try (InputStream input = new ClassPathResource("data/restaurants.json").getInputStream()) {
            seeds = jsonMapper.readValue(input, new TypeReference<>() {});
        } catch (Exception e) {
            throw new IllegalStateException("Unable to read classpath data/restaurants.json", e);
        }

        if (seeds.size() != TARGET_RESTAURANTS) {
            throw new IllegalStateException("Expected " + TARGET_RESTAURANTS
                    + " restaurant records, but found " + seeds.size());
        }

        List<Restaurant> restaurants = new ArrayList<>(seeds.size());
        Map<String, Restaurant> restaurantsById = new LinkedHashMap<>();
        for (RestaurantSeedDto seed : seeds) {
            String id = requireText(seed.getId(), "restaurant id");
            if (restaurantsById.put(id, toEntity(seed, id)) != null) {
                throw new IllegalStateException("Duplicate restaurant id: " + id);
            }
        }
        restaurants.addAll(restaurantsById.values());
        restaurantRepository.saveAllAndFlush(restaurants);

        Map<String, Restaurant> persisted = new LinkedHashMap<>();
        for (Restaurant restaurant : restaurantRepository.findAllById(restaurantsById.keySet())) {
            persisted.put(restaurant.getId(), restaurant);
        }
        if (persisted.size() != TARGET_RESTAURANTS) {
            throw new IllegalStateException("Only " + persisted.size()
                    + " of " + TARGET_RESTAURANTS + " restaurants could be persisted");
        }
        return persisted;
    }

    private Restaurant toEntity(RestaurantSeedDto seed, String id) {
        Restaurant restaurant = restaurantRepository.findById(id).orElseGet(Restaurant::new);
        restaurant.setId(id);
        restaurant.setName(requireText(seed.getName(), "restaurant name for " + id));
        restaurant.setCity(requireText(seed.getCity(), "restaurant city for " + id));
        restaurant.setCuisine(requireText(seed.getCuisine(), "restaurant cuisine for " + id));
        restaurant.setDescription(seed.getDescription());
        restaurant.setLat(seed.getLat());
        restaurant.setLng(seed.getLng());
        restaurant.setRating(seed.getRating());
        restaurant.setOpenHours(requireText(seed.getOpenHours(), "open_hours for " + id));
        restaurant.setOpen(Boolean.TRUE.equals(seed.getIsOpen()));
        restaurant.setPriceBand(seed.getPriceBand());
        return restaurant;
    }

    private int importDishes(Map<String, Restaurant> restaurants) {
        List<DishSeedDto> seeds;
        try (InputStream input = new ClassPathResource("data/dishes.json").getInputStream()) {
            seeds = jsonMapper.readValue(input, new TypeReference<>() {});
        } catch (Exception e) {
            throw new IllegalStateException("Unable to read classpath data/dishes.json", e);
        }

        if (seeds.size() != TARGET_DISHES) {
            throw new IllegalStateException("Expected " + TARGET_DISHES
                    + " dish records, but found " + seeds.size());
        }

        List<Dish> dishes = new ArrayList<>(seeds.size());
        Set<String> dishIds = new HashSet<>();
        int missingReferences = 0;
        for (DishSeedDto seed : seeds) {
            String id = requireText(seed.getId(), "dish id");
            if (!dishIds.add(id)) {
                throw new IllegalStateException("Duplicate dish id: " + id);
            }

            String restaurantId = requireText(seed.getRestaurantId(), "restaurant_id for dish " + id);
            Restaurant restaurant = restaurants.get(restaurantId);
            if (restaurant == null) {
                missingReferences++;
                throw new IllegalStateException("Dish " + id
                        + " references missing restaurant " + restaurantId);
            }

            Dish dish = dishRepository.findById(id).orElseGet(Dish::new);
            dish.setId(id);
            dish.setRestaurant(restaurant);
            dish.setName(requireText(seed.getName(), "dish name for " + id));

            DishType vegType = DishType.fromValue(seed.getVegType());
            if (vegType == null) {
                throw new IllegalStateException("Dish " + id
                        + " has unknown veg_type: " + seed.getVegType());
            }
            dish.setVegType(vegType);
            dish.setJainFriendly(Boolean.TRUE.equals(seed.getJainFriendly()));
            dish.setSpiceLevel(seed.getSpiceLevel() == null ? 0 : seed.getSpiceLevel());
            dish.setAllergens(seed.getAllergens() == null ? new HashSet<>() : new HashSet<>(seed.getAllergens()));
            dish.setPrice(seed.getPrice() == null ? BigDecimal.ZERO : seed.getPrice());
            dish.setPrepMinutes(seed.getPrepMinutes() == null ? 0 : seed.getPrepMinutes());
            dish.setRating(seed.getRating());
            dishes.add(dish);
        }

        dishRepository.saveAllAndFlush(dishes);
        return missingReferences;
    }

    private static String requireText(String value, String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalStateException(field + " is missing");
        }
        return value;
    }
}
