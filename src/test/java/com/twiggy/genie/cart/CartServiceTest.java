package com.twiggy.genie.cart;

import com.twiggy.genie.cart.dto.CartDtos;
import com.twiggy.genie.cart.entity.Cart;
import com.twiggy.genie.cart.entity.CartItem;
import com.twiggy.genie.cart.repository.CartItemRepository;
import com.twiggy.genie.cart.repository.CartRepository;
import com.twiggy.genie.cart.service.CartService;
import com.twiggy.genie.dish.entity.Dish;
import com.twiggy.genie.dish.entity.DishType;
import com.twiggy.genie.dish.repository.DishRepository;
import com.twiggy.genie.restaurant.entity.Restaurant;
import com.twiggy.genie.restaurant.service.DietaryCompatibilityService;
import com.twiggy.genie.user.entity.AppUser;
import com.twiggy.genie.user.entity.DietPreference;
import com.twiggy.genie.user.entity.UserProfile;
import com.twiggy.genie.user.repository.AppUserRepository;
import com.twiggy.genie.user.repository.UserProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CartServiceTest {
    private CartRepository carts;
    private CartItemRepository items;
    private DishRepository dishes;
    private AppUserRepository users;
    private UserProfileRepository profiles;
    private CartService service;
    private Cart cart;
    private UserProfile profile;
    private Restaurant restaurant;

    @BeforeEach
    void setUp() {
        carts = mock(CartRepository.class);
        items = mock(CartItemRepository.class);
        dishes = mock(DishRepository.class);
        users = mock(AppUserRepository.class);
        profiles = mock(UserProfileRepository.class);
        service = new CartService(carts, items, dishes, users, profiles, new DietaryCompatibilityService());
        profile = new UserProfile().setDiet(DietPreference.VEG).setAllergens(Set.of());
        profiles = mock(UserProfileRepository.class);
        when(profiles.findByUserEmail("user@example.com")).thenReturn(Optional.of(profile));
        service = new CartService(carts, items, dishes, users, profiles, new DietaryCompatibilityService());
        AppUser user = new AppUser().setEmail("user@example.com");
        cart = new Cart().setId("cart").setUser(user).setRevision(0);
        when(carts.findByUserEmail("user@example.com")).thenReturn(Optional.of(cart));
        when(carts.findActiveByUserEmail("user@example.com")).thenReturn(Optional.of(cart));
        when(carts.findByUserEmailForUpdate("user@example.com")).thenReturn(Optional.of(cart));
        when(carts.save(any(Cart.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(items.findAllByCart(cart)).thenReturn(new ArrayList<>());
    }

    @Test
    void authenticatedUserGetsEmptyCart() {
        CartDtos.CartResponse response = service.getCart("user@example.com");
        assertEquals("cart", response.cartId());
        assertEquals(0, response.itemCount());
    }

    @Test
    void addCompatibleDishAndIncrementQuantity() {
        Dish dish = dish("D1", DishType.VEG, "10.00", false);
        when(dishes.findById("D1")).thenReturn(Optional.of(dish));
        when(items.findByCartAndDishId(cart, "D1")).thenReturn(Optional.empty());
        service.addItem("user@example.com", new CartDtos.AddItemRequest("D1", 2));
        verify(items).save(any(CartItem.class));
        assertEquals(1, cart.getRevision());

        CartItem existing = new CartItem().setCart(cart).setDish(dish).setQuantity(2).setUnitPrice(dish.getPrice());
        when(items.findByCartAndDishId(cart, "D1")).thenReturn(Optional.of(existing));
        service.addItem("user@example.com", new CartDtos.AddItemRequest("D1", 1));
        assertEquals(3, existing.getQuantity());
        assertEquals(2, cart.getRevision());
    }

    @Test
    void updateRemoveAndClearIncrementRevision() {
        Dish dish = dish("D1", DishType.VEG, "10.00", false);
        CartItem item = new CartItem().setId(1L).setCart(cart).setDish(dish).setQuantity(1).setUnitPrice(dish.getPrice());
        when(items.findById(1L)).thenReturn(Optional.of(item));
        when(items.findAllByCart(cart)).thenReturn(new ArrayList<>(java.util.List.of(item)));
        service.updateItem("user@example.com", 1L, 3);
        assertEquals(3, item.getQuantity());
        service.removeItem("user@example.com", 1L);
        assertEquals(2, cart.getRevision());
        service.clearCart("user@example.com");
        assertEquals(3, cart.getRevision());
    }

    @Test
    void peanutAllergenRejected() {
        profile.setAllergens(Set.of("Peanut"));
        Dish dish = dish("D1", DishType.VEG, "10.00", false).setAllergens(Set.of("PEANUT"));
        when(dishes.findById("D1")).thenReturn(Optional.of(dish));
        assertThrows(ResponseStatusException.class,
                () -> service.addItem("user@example.com", new CartDtos.AddItemRequest("D1", 1)));
        assertEquals(0, cart.getRevision());
    }

    @Test
    void vegetarianProfileRejectsNonveg() {
        Dish dish = dish("D1", DishType.NON_VEG, "10.00", false);
        when(dishes.findById("D1")).thenReturn(Optional.of(dish));
        assertThrows(ResponseStatusException.class,
                () -> service.addItem("user@example.com", new CartDtos.AddItemRequest("D1", 1)));
    }

    @Test
    void closedRestaurantRejected() {
        Dish dish = dish("D1", DishType.VEG, "10.00", false);
        dish.getRestaurant().setOpen(false);
        when(dishes.findById("D1")).thenReturn(Optional.of(dish));
        assertThrows(ResponseStatusException.class,
                () -> service.addItem("user@example.com", new CartDtos.AddItemRequest("D1", 1)));
    }

    @Test
    void differentRestaurantRejected() {
        Dish first = dish("D1", DishType.VEG, "10.00", false);
        cart.setRestaurant(first.getRestaurant());
        Dish second = dish("D2", DishType.VEG, "10.00", true);
        when(dishes.findById("D2")).thenReturn(Optional.of(second));
        assertThrows(ResponseStatusException.class,
                () -> service.addItem("user@example.com", new CartDtos.AddItemRequest("D2", 1)));
    }

    @Test
    void otherUsersItemCannotBeModified() {
        Cart other = new Cart().setId("other");
        Dish dish = dish("D1", DishType.VEG, "10.00", false);
        CartItem item = new CartItem().setId(1L).setCart(other).setDish(dish).setQuantity(1).setUnitPrice(dish.getPrice());
        when(items.findById(1L)).thenReturn(Optional.of(item));
        assertThrows(ResponseStatusException.class,
                () -> service.updateItem("user@example.com", 1L, 2));
    }

    @Test
    void invalidQuantityAndFailureDoNotBumpRevision() {
        assertThrows(ResponseStatusException.class,
                () -> service.updateItem("user@example.com", 1L, 0));
        assertEquals(0, cart.getRevision());
    }

    private Dish dish(String id, DishType type, String price, boolean secondRestaurant) {
        restaurant = new Restaurant().setId(secondRestaurant ? "R2" : "R1").setName("Restaurant")
                .setCity("Bengaluru").setCuisine("Indian").setOpen(true).setOpenHours("10-22");
        return new Dish().setId(id).setRestaurant(restaurant).setName(id).setVegType(type)
                .setPrice(new BigDecimal(price)).setPrepMinutes(10).setAllergens(Set.of()).setSpiceLevel(1);
    }
}
