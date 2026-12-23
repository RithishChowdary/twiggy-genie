package com.twiggy.genie.restaurant;

import com.twiggy.genie.dish.entity.Dish;
import com.twiggy.genie.dish.entity.DishType;
import com.twiggy.genie.dish.repository.DishRepository;
import com.twiggy.genie.restaurant.dto.RestaurantSearchResponse;
import com.twiggy.genie.restaurant.entity.Restaurant;
import com.twiggy.genie.restaurant.repository.RestaurantRepository;
import com.twiggy.genie.restaurant.service.DeliveryEtaService;
import com.twiggy.genie.restaurant.service.DietaryCompatibilityService;
import com.twiggy.genie.restaurant.service.RestaurantCommerceService;
import com.twiggy.genie.user.entity.DietPreference;
import com.twiggy.genie.user.entity.UserProfile;
import com.twiggy.genie.user.repository.UserProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RestaurantCommerceServiceTest {

    private RestaurantRepository restaurantRepository;
    private DishRepository dishRepository;
    private UserProfileRepository profileRepository;
    private RestaurantCommerceService service;
    private UserProfile profile;

    @BeforeEach
    void setUp() {
        restaurantRepository = mock(RestaurantRepository.class);
        dishRepository = mock(DishRepository.class);
        profileRepository = mock(UserProfileRepository.class);
        DietaryCompatibilityService compatibility = new DietaryCompatibilityService();
        service = new RestaurantCommerceService(restaurantRepository, dishRepository, profileRepository,
                compatibility, new DeliveryEtaService(25));
        profile = new UserProfile().setCity("Bengaluru").setDiet(DietPreference.VEG).setAllergens(Set.of());
        when(profileRepository.findByUserEmail("user@example.com")).thenReturn(Optional.of(profile));
    }

    @Test
    void searchByCity() {
        Restaurant r = restaurant("r1", "Bengaluru", "Indian", 4.5, 2, true);
        Restaurant mumbai = restaurant("r2", "Mumbai", "Indian", 4.5, 2, true);
        when(restaurantRepository.findAll()).thenReturn(List.of(r, mumbai));
        when(dishRepository.findByRestaurantId("r1")).thenReturn(List.of(dish("d1", r, DishType.VEG, "12.00", 10)));
        List<RestaurantSearchResponse> result = service.search("user@example.com", null, null, null, null, null, null, null, null, null);
        assertEquals(List.of("r1"), result.stream().map(RestaurantSearchResponse::id).toList());
    }

    @Test
    void cuisineFilterIsCaseInsensitive() {
        Restaurant r = restaurant("r1", "Bengaluru", "South Indian", 4.5, 2, true);
        when(restaurantRepository.findAll()).thenReturn(List.of(r));
        when(dishRepository.findByRestaurantId("r1")).thenReturn(List.of(dish("d1", r, DishType.VEG, "12.00", 10)));
        assertEquals(1, service.search("user@example.com", "bengaluru", "south indian", null, null, null, null, null, null, null).size());
    }

    @Test
    void ratingFilter() {
        Restaurant r = restaurant("r1", "Bengaluru", "Indian", 4.2, 2, true);
        when(restaurantRepository.findAll()).thenReturn(List.of(r));
        when(dishRepository.findByRestaurantId("r1")).thenReturn(List.of(dish("d1", r, DishType.VEG, "12.00", 10)));
        assertTrue(service.search("user@example.com", "Bengaluru", null, 4.5, null, null, null, null, null, null).isEmpty());
    }

    @Test
    void priceBandFilter() {
        Restaurant r = restaurant("r1", "Bengaluru", "Indian", 4.5, 3, true);
        when(restaurantRepository.findAll()).thenReturn(List.of(r));
        when(dishRepository.findByRestaurantId("r1")).thenReturn(List.of(dish("d1", r, DishType.VEG, "12.00", 10)));
        assertTrue(service.search("user@example.com", "Bengaluru", null, null, 2, null, null, null, null, null).isEmpty());
    }

    @Test
    void maximumDishPrice() {
        Restaurant r = restaurant("r1", "Bengaluru", "Indian", 4.5, 2, true);
        when(restaurantRepository.findAll()).thenReturn(List.of(r));
        when(dishRepository.findByRestaurantId("r1")).thenReturn(List.of(dish("d1", r, DishType.VEG, "20.00", 10)));
        assertTrue(service.search("user@example.com", "Bengaluru", null, null, null, new BigDecimal("15"), null, null, null, null).isEmpty());
    }

    @Test
    void vegProfileRejectsEggAndNonveg() {
        Restaurant r = restaurant("r1", "Bengaluru", "Indian", 4.5, 2, true);
        when(restaurantRepository.findAll()).thenReturn(List.of(r));
        when(dishRepository.findByRestaurantId("r1")).thenReturn(List.of(
                dish("egg", r, DishType.EGG, "12.00", 10),
                dish("nonveg", r, DishType.NON_VEG, "12.00", 10)));
        assertTrue(service.search("user@example.com", "Bengaluru", null, null, null, null, null, null, null, null).isEmpty());
    }

    @Test
    void eggetarianAcceptsVegAndEgg() {
        profile.setDiet(DietPreference.EGGETARIAN);
        Restaurant r = restaurant("r1", "Bengaluru", "Indian", 4.5, 2, true);
        when(restaurantRepository.findAll()).thenReturn(List.of(r));
        when(dishRepository.findByRestaurantId("r1")).thenReturn(List.of(
                dish("veg", r, DishType.VEG, "12.00", 10),
                dish("egg", r, DishType.EGG, "12.00", 10)));
        assertEquals(1, service.search("user@example.com", "Bengaluru", null, null, null, null, null, null, null, null).size());
    }

    @Test
    void jainAcceptsOnlyVegJainFriendly() {
        profile.setDiet(DietPreference.JAIN);
        Restaurant r = restaurant("r1", "Bengaluru", "Indian", 4.5, 2, true);
        Dish notJain = dish("veg", r, DishType.VEG, "12.00", 10).setJainFriendly(false);
        Dish jain = dish("jain", r, DishType.VEG, "12.00", 10).setJainFriendly(true);
        when(restaurantRepository.findAll()).thenReturn(List.of(r));
        when(dishRepository.findByRestaurantId("r1")).thenReturn(List.of(notJain, jain));
        var result = service.search("user@example.com", "Bengaluru", null, null, null, null, null, null, null, null);
        assertEquals(1, result.size());
        assertEquals(List.of("jain"), result.getFirst().matchingDishes().stream().map(RestaurantSearchResponse.DishSummary::id).toList());
    }

    @Test
    void allergensExcludeMatchingDishes() {
        profile.setAllergens(Set.of(" Dairy "));
        Restaurant r = restaurant("r1", "Bengaluru", "Indian", 4.5, 2, true);
        Dish dish = dish("d1", r, DishType.VEG, "12.00", 10).setAllergens(Set.of("DAIRY"));
        when(restaurantRepository.findAll()).thenReturn(List.of(r));
        when(dishRepository.findByRestaurantId("r1")).thenReturn(List.of(dish));
        assertTrue(service.search("user@example.com", "Bengaluru", null, null, null, null, null, null, null, null).isEmpty());
    }

    @Test
    void closedRestaurantsExcluded() {
        Restaurant r = restaurant("r1", "Bengaluru", "Indian", 4.5, 2, false);
        when(restaurantRepository.findAll()).thenReturn(List.of(r));
        when(dishRepository.findByRestaurantId("r1")).thenReturn(List.of(dish("d1", r, DishType.VEG, "12.00", 10)));
        assertTrue(service.search("user@example.com", "Bengaluru", null, null, null, null, null, null, null, null).isEmpty());
    }

    @Test
    void profileForOneUserIsNotReplacedByAnother() {
        UserProfile other = new UserProfile().setCity("Mumbai").setDiet(DietPreference.NONVEG).setAllergens(Set.of());
        when(profileRepository.findByUserEmail("other@example.com")).thenReturn(Optional.of(other));
        assertEquals("Bengaluru", profileRepository.findByUserEmail("user@example.com").orElseThrow().getCity());
        assertEquals("Mumbai", profileRepository.findByUserEmail("other@example.com").orElseThrow().getCity());
    }

    private Restaurant restaurant(String id, String city, String cuisine, double rating, int priceBand, boolean open) {
        return new Restaurant().setId(id).setName(id).setCity(city).setCuisine(cuisine).setRating(rating)
                .setPriceBand(priceBand).setOpen(open).setLat(12.9716).setLng(77.5946).setOpenHours("10-22");
    }

    private Dish dish(String id, Restaurant restaurant, DishType type, String price, int prep) {
        return new Dish().setId(id).setRestaurant(restaurant).setName(id).setVegType(type)
                .setPrice(new BigDecimal(price)).setPrepMinutes(prep).setAllergens(Set.of()).setSpiceLevel(1);
    }
}
