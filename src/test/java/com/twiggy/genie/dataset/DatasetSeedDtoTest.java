package com.twiggy.genie.dataset;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;

import java.io.InputStream;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class DatasetSeedDtoTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void mapsRestaurantDatasetFields() throws Exception {
        try (InputStream input = new ClassPathResource("data/restaurants.json").getInputStream()) {
            List<RestaurantSeedDto> restaurants =
                    objectMapper.readValue(input, new TypeReference<>() {});

            assertEquals(120, restaurants.size());
            RestaurantSeedDto restaurant = restaurants.stream()
                    .filter(item -> "R041".equals(item.getId()))
                    .findFirst()
                    .orElseThrow();
            assertEquals("10:00-23:00", restaurant.getOpenHours());
            assertEquals(Boolean.TRUE, restaurant.getIsOpen());
            assertNotNull(restaurant.getPriceBand());
        }
    }

    @Test
    void mapsDishDatasetFields() throws Exception {
        try (InputStream input = new ClassPathResource("data/dishes.json").getInputStream()) {
            List<DishSeedDto> dishes =
                    objectMapper.readValue(input, new TypeReference<>() {});

            assertEquals(3000, dishes.size());
            DishSeedDto dish = dishes.stream()
                    .filter(item -> "D1021".equals(item.getId()))
                    .findFirst()
                    .orElseThrow();
            assertEquals("R041", dish.getRestaurantId());
            assertEquals("egg", dishes.stream()
                    .filter(item -> "egg".equals(item.getVegType()))
                    .findFirst()
                    .orElseThrow()
                    .getVegType());
        }
    }
}
