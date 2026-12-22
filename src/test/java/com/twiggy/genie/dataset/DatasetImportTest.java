package com.twiggy.genie.dataset;

import com.twiggy.genie.cart.entity.Cart;
import com.twiggy.genie.cart.entity.CartItem;
import com.twiggy.genie.cart.repository.CartItemRepository;
import com.twiggy.genie.cart.repository.CartRepository;
import com.twiggy.genie.dish.entity.Dish;
import com.twiggy.genie.dish.entity.DishType;
import com.twiggy.genie.dish.repository.DishRepository;
import com.twiggy.genie.order.entity.FoodOrder;
import com.twiggy.genie.order.entity.OrderConfirmation;
import com.twiggy.genie.order.entity.OrderStatusHistory;
import com.twiggy.genie.order.repository.FoodOrderRepository;
import com.twiggy.genie.order.repository.OrderConfirmationRepository;
import com.twiggy.genie.order.repository.OrderItemRepository;
import com.twiggy.genie.order.repository.OrderStatusHistoryRepository;
import com.twiggy.genie.restaurant.entity.Restaurant;
import com.twiggy.genie.restaurant.repository.RestaurantRepository;
import com.twiggy.genie.user.entity.AppUser;
import com.twiggy.genie.user.entity.UserProfile;
import com.twiggy.genie.user.repository.AppUserRepository;
import com.twiggy.genie.user.repository.UserProfileRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestPropertySource(
        locations = "classpath:application.yaml"
)
class DatasetImportTest {

    @Autowired
    private DatasetImportService datasetImportService;

    @Autowired
    private AppUserRepository appUserRepository;

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private DishRepository dishRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private FoodOrderRepository foodOrderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private OrderConfirmationRepository orderConfirmationRepository;

    @Autowired
    private OrderStatusHistoryRepository orderStatusHistoryRepository;

    @Autowired
    private UserProfileRepository userProfileRepository;

    @BeforeEach
    void setUp() {
        // Clean up before each test
        orderStatusHistoryRepository.deleteAll();
        orderConfirmationRepository.deleteAll();
        orderItemRepository.deleteAll();
        foodOrderRepository.deleteAll();
        cartItemRepository.deleteAll();
        cartRepository.deleteAll();
        dishRepository.deleteAll();
        restaurantRepository.deleteAll();
        userProfileRepository.deleteAll();
        appUserRepository.deleteAll();
    }

    @Test
    void testRestaurantCount() {
        // Import datasets
        datasetImportService.importDatasets();

        long restaurantCount = restaurantRepository.count();
        assertEquals(120, restaurantCount,
                "Expected exactly 120 restaurants, found " + restaurantCount);
    }

    @Test
    void testDishCount() {
        datasetImportService.importDatasets();

        long dishCount = dishRepository.count();
        assertEquals(3000, dishCount,
                "Expected exactly 3000 dishes, found " + dishCount);
    }

    @Test
    void testNoOrphanDishes() {
        datasetImportService.importDatasets();

        // All dishes should have a valid restaurant reference
        List<Dish> dishes = dishRepository.findAll();
        for (Dish dish : dishes) {
            Restaurant restaurant = dish.getRestaurant();
            assertNotNull(restaurant, "Dish " + dish.getId() + " has no restaurant");
            assertNotNull(restaurant.getId(), "Dish " + dish.getId() + " restaurant ID is null");
        }
    }

    @Test
    void testNoDuplicateIds() {
        datasetImportService.importDatasets();

        // Check for duplicate IDs in restaurants
        long restaurantCount = restaurantRepository.count();
        long restaurantIdDistinct = restaurantRepository.findAll().stream()
                .map(Restaurant::getId)
                .distinct()
                .count();
        assertEquals(restaurantCount, restaurantIdDistinct,
                "Duplicate restaurant IDs found");

        // Check for duplicate IDs in dishes
        long dishCount = dishRepository.count();
        long dishIdDistinct = dishRepository.findAll().stream()
                .map(Dish::getId)
                .distinct()
                .count();
        assertEquals(dishCount, dishIdDistinct,
                "Duplicate dish IDs found");
    }

    @Test
    void testOriginalIdsPreserved() {
        datasetImportService.importDatasets();

        // Check that original IDs like R001, D0001 are preserved
        Restaurant r001 = restaurantRepository.findById("R001").orElse(null);
        assertNotNull(r001, "Restaurant R001 should exist");
        assertEquals("R001", r001.getId(), "Restaurant R001 ID should be preserved");

        Dish d0001 = dishRepository.findById("D0001").orElse(null);
        assertNotNull(d0001, "Dish D0001 should exist");
        assertEquals("D0001", d0001.getId(), "Dish D0001 ID should be preserved");
    }

    @Test
    void testUserFindByEmail() {
        // Create a user and profile
        AppUser user = new AppUser();
        user.setEmail("test@example.com");
        user.setPassword("password");
        user.setFirstName("Test");
        user.setLastName("User");
        appUserRepository.save(user);

        UserProfile profile = new UserProfile();
        profile.setUser(user);
        profile.setDisplayName("Test User");
        userProfileRepository.save(profile);

        // Find by email
        Optional<AppUser> foundUser = appUserRepository.findByEmail("test@example.com");
        assertTrue(foundUser.isPresent(), "User should be found by email");
        assertEquals("test@example.com", foundUser.get().getEmail());
    }

    @Test
    void testFindDishesByRestaurantId() {
        datasetImportService.importDatasets();

        // Find dishes for R001
        List<Dish> dishes = dishRepository.findByRestaurantId("R001");
        assertFalse(dishes.isEmpty(), "Should find dishes for R001");
        assertTrue(dishes.size() > 0, "Should have dishes for R001");
    }

    @Test
    void testFindActiveCarts() {
        // Create a user and cart
        AppUser user = new AppUser();
        user.setEmail("carttest@example.com");
        user.setPassword("password");
        user.setFirstName("Cart");
        user.setLastName("Test");
        appUserRepository.save(user);

        Cart cart = new Cart();
        cart.setId("cart-001");
        cart.setUser(user);
        cartRepository.save(cart);

        // Find carts by user
        Optional<Cart> foundCart = cartRepository.findByUser(user);
        assertTrue(foundCart.isPresent(), "Cart should be found by user");
        assertEquals("cart-001", foundCart.get().getId());
    }

    @Test
    void testFindOrdersByUser() {
        // Create a user
        AppUser user = new AppUser();
        user.setEmail("orderuser@example.com");
        user.setPassword("password");
        user.setFirstName("Order");
        user.setLastName("User");
        appUserRepository.save(user);

        // Create a food order
        FoodOrder foodOrder = new FoodOrder();
        foodOrder.setOrderId("order-001");
        foodOrder.setUser(user);
        foodOrder.setStatus("PENDING");
        foodOrderRepository.save(foodOrder);

        // Find orders by user
        Optional<FoodOrder> foundOrder = foodOrderRepository.findByUser(user);
        assertTrue(foundOrder.isPresent(), "Order should be found by user");
        assertEquals("order-001", foundOrder.get().getOrderId());
    }

    @Test
    void testFindConfirmationsByIdAndUser() {
        // Create a user
        AppUser user = new AppUser();
        user.setEmail("confirmationtest@example.com");
        user.setPassword("password");
        user.setFirstName("Confirmation");
        user.setLastName("Test");
        appUserRepository.save(user);

        // Create a food order and food order
        FoodOrder foodOrder = new FoodOrder();
        foodOrder.setOrderId("order-confirm-001");
        foodOrder.setUser(user);
        foodOrderRepository.save(foodOrder);

        OrderConfirmation confirmation = new OrderConfirmation();
        confirmation.setConfirmationCode("CONF-001");
        confirmation.setFoodOrder(foodOrder);
        confirmation.setStatus("PENDING");
        confirmation.setAmount(BigDecimal.valueOf(1000));
        confirmation.setConfirmationDate(java.time.LocalDateTime.now());
        orderConfirmationRepository.save(confirmation);

        // Find confirmation by food order ID
        Optional<OrderConfirmation> foundConfirmation = orderConfirmationRepository
                .findByFoodOrderId(foodOrder.getId());
        assertTrue(foundConfirmation.isPresent(), "Confirmation should be found by food order ID");

        // Find confirmation by user email
        Optional<OrderConfirmation> foundByUser = orderConfirmationRepository
                .findByUserEmail(user.getEmail());
        assertTrue(foundByUser.isPresent(), "Confirmation should be found by user email");
    }

    @Test
    void testIdempotentImport() {
        // First import
        datasetImportService.importDatasets();
        long firstRestaurantCount = restaurantRepository.count();
        long firstDishCount = dishRepository.count();

        // Second import (should be idempotent)
        datasetImportService.importDatasets();
        long secondRestaurantCount = restaurantRepository.count();
        long secondDishCount = dishRepository.count();

        // Counts should be the same (no duplicates)
        assertEquals(firstRestaurantCount, secondRestaurantCount,
                "Restaurant count should be same after repeated import");
        assertEquals(firstDishCount, secondDishCount,
                "Dish count should be same after repeated import");
    }
}