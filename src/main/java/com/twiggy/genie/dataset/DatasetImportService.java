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
    private static final int DATABASE_BATCH_SIZE = 500;

    private final ObjectMapper jsonMapper;
    private final RestaurantRepository restaurantRepository;
    private final DishRepository dishRepository;

    @Transactional
    public void importDatasets() {
        log.info("========== DATASET IMPORT STARTED ==========");

        try {
            log.info("DATASET: Starting restaurant import");
            Map<String, Restaurant> restaurants = importRestaurants();

            log.info("DATASET: Restaurant import finished. Count: {}",
                    restaurants.size());

            long restaurantCount = restaurantRepository.count();
            log.info("DATASET: Restaurant database count: {}", restaurantCount);

            log.info("DATASET: Starting dish import");
            int missingReferences = importDishes(restaurants);

            log.info("DATASET: Dish import finished");

            long restaurantsPersisted = restaurantRepository.count();
            long dishesPersisted = dishRepository.count();

            log.info("DATASET: Final restaurant count: {}", restaurantsPersisted);
            log.info("DATASET: Final dish count: {}", dishesPersisted);

            if (restaurantsPersisted != TARGET_RESTAURANTS) {
                throw new IllegalStateException(
                        "Expected " + TARGET_RESTAURANTS
                                + " restaurants, but found " + restaurantsPersisted);
            }

            if (dishesPersisted != TARGET_DISHES) {
                throw new IllegalStateException(
                        "Expected " + TARGET_DISHES
                                + " dishes, but found " + dishesPersisted);
            }

            log.info("DATASET: Missing references: {}", missingReferences);
            log.info("========== DATASET IMPORT VALIDATED SUCCESSFULLY ==========");

        } catch (RuntimeException e) {
            log.error("========== DATASET IMPORT FAILED; TRANSACTION WILL ROLL BACK ==========", e);
            throw e;
        }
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
        List<String> restaurantIds = new ArrayList<>(seeds.size());
        for (RestaurantSeedDto seed : seeds) {
            String id = requireText(seed.getId(), "restaurant id");
            if (!restaurantIds.contains(id)) {
                restaurantIds.add(id);
            } else {
                throw new IllegalStateException("Duplicate restaurant id: " + id);
            }
        }
        Map<String, Restaurant> existingRestaurants = loadRestaurantsInBatches(restaurantIds);
        for (RestaurantSeedDto seed : seeds) {
            String id = requireText(seed.getId(), "restaurant id");
            Restaurant restaurant = existingRestaurants.getOrDefault(id, new Restaurant());
            restaurantsById.put(id, updateRestaurant(seed, restaurant, id));
        }
        restaurants.addAll(restaurantsById.values());
        saveInChunks("restaurants", restaurants, restaurantRepository::saveAllAndFlush);

        Map<String, Restaurant> persisted = loadRestaurantsInBatches(restaurantsById.keySet()).entrySet().stream()
                .collect(java.util.stream.Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue,
                        (left, right) -> left, LinkedHashMap::new));
        if (persisted.size() != TARGET_RESTAURANTS) {
            throw new IllegalStateException("Only " + persisted.size()
                    + " of " + TARGET_RESTAURANTS + " restaurants could be persisted");
        }
        return persisted;
    }

    private Map<String, Restaurant> loadRestaurantsInBatches(java.util.Collection<String> ids) {
        Map<String, Restaurant> existing = new LinkedHashMap<>();
        List<String> idList = new ArrayList<>(ids);
        for (int start = 0; start < idList.size(); start += DATABASE_BATCH_SIZE) {
            int end = Math.min(start + DATABASE_BATCH_SIZE, idList.size());
            for (Restaurant restaurant : restaurantRepository.findAllById(idList.subList(start, end))) {
                existing.put(restaurant.getId(), restaurant);
            }
        }
        return existing;
    }

    private Restaurant updateRestaurant(RestaurantSeedDto seed, Restaurant restaurant, String id) {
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
        Map<String, Dish> existingDishes = loadDishesInBatches(
                seeds.stream().map(DishSeedDto::getId).filter(java.util.Objects::nonNull).toList());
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

            Dish dish = existingDishes.getOrDefault(id, new Dish());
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

        saveInChunks("dishes", dishes, dishRepository::saveAllAndFlush);
        return missingReferences;
    }

    private Map<String, Dish> loadDishesInBatches(List<String> ids) {
        Map<String, Dish> existing = new LinkedHashMap<>();
        for (int start = 0; start < ids.size(); start += DATABASE_BATCH_SIZE) {
            int end = Math.min(start + DATABASE_BATCH_SIZE, ids.size());
            for (Dish dish : dishRepository.findAllById(ids.subList(start, end))) {
                existing.put(dish.getId(), dish);
            }
        }
        return existing;
    }

    private <T> void saveInChunks(String type, List<T> records,
                                  java.util.function.Function<List<T>, List<T>> saver) {
        for (int start = 0; start < records.size(); start += DATABASE_BATCH_SIZE) {
            int end = Math.min(start + DATABASE_BATCH_SIZE, records.size());
            int batchNumber = (start / DATABASE_BATCH_SIZE) + 1;
            log.info("Saving {} batch {} ({} records)", type, batchNumber, end - start);
            try {
                saver.apply(records.subList(start, end));
            } catch (Exception e) {
                log.error("Failed saving {} batch {} (records {}-{})", type, batchNumber, start + 1, end, e);
                throw e;
            }
        }
    }

    private static String requireText(String value, String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalStateException(field + " is missing");
        }
        return value;
    }
}
