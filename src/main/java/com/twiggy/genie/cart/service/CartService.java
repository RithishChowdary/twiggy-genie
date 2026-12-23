package com.twiggy.genie.cart.service;

import com.twiggy.genie.cart.dto.CartDtos;
import com.twiggy.genie.cart.entity.Cart;
import com.twiggy.genie.cart.entity.CartItem;
import com.twiggy.genie.cart.repository.CartItemRepository;
import com.twiggy.genie.cart.repository.CartRepository;
import com.twiggy.genie.dish.entity.Dish;
import com.twiggy.genie.dish.repository.DishRepository;
import com.twiggy.genie.restaurant.entity.Restaurant;
import com.twiggy.genie.restaurant.service.DietaryCompatibilityService;
import com.twiggy.genie.user.entity.AppUser;
import com.twiggy.genie.user.entity.UserProfile;
import com.twiggy.genie.user.repository.AppUserRepository;
import com.twiggy.genie.user.repository.UserProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final DishRepository dishRepository;
    private final AppUserRepository appUserRepository;
    private final UserProfileRepository userProfileRepository;
    private final DietaryCompatibilityService dietaryCompatibilityService;

    public CartService(CartRepository cartRepository, CartItemRepository cartItemRepository,
                       DishRepository dishRepository, AppUserRepository appUserRepository,
                       UserProfileRepository userProfileRepository,
                       DietaryCompatibilityService dietaryCompatibilityService) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.dishRepository = dishRepository;
        this.appUserRepository = appUserRepository;
        this.userProfileRepository = userProfileRepository;
        this.dietaryCompatibilityService = dietaryCompatibilityService;
    }

    @Transactional
    public CartDtos.CartResponse getCart(String email) {
        Cart cart = loadCart(email);
        return toResponse(cart);
    }

    @Transactional
    public CartDtos.CartResponse addItem(String email, CartDtos.AddItemRequest request) {
        if (request == null || request.dishId() == null || request.dishId().isBlank()) {
            throw badRequest("dishId is required");
        }
        int quantity = requirePositiveQuantity(request.quantity());
        Cart cart = lockedCart(email);
        UserProfile profile = profile(email);
        Dish dish = dishRepository.findById(request.dishId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Dish not found"));
        validateDish(dish, profile);

        Restaurant restaurant = dish.getRestaurant();
        if (cart.getRestaurant() != null
                && !cart.getRestaurant().getId().equals(restaurant.getId())) {
            throw badRequest("Dishes from a different restaurant cannot share one cart");
        }

        CartItem existing = cartItemRepository.findByCartAndDishId(cart, dish.getId()).orElse(null);
        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + quantity);
        } else {
            if (dish.getPrice() == null) {
                throw badRequest("Dish price is unavailable");
            }
            CartItem item = new CartItem().setCart(cart).setDish(dish)
                    .setQuantity(quantity).setUnitPrice(dish.getPrice());
            cartItemRepository.save(item);
        }
        cart.setRestaurant(restaurant);
        bumpRevision(cart);
        return toResponse(cart);
    }

    @Transactional
    public CartDtos.CartResponse updateItem(String email, Long itemId, Integer quantity) {
        requirePositiveQuantity(quantity);
        Cart cart = lockedCart(email);
        CartItem item = ownedItem(cart, itemId);
        validateDish(item.getDish(), profile(email));
        item.setQuantity(quantity);
        bumpRevision(cart);
        return toResponse(cart);
    }

    @Transactional
    public CartDtos.CartResponse removeItem(String email, Long itemId) {
        Cart cart = lockedCart(email);
        CartItem item = ownedItem(cart, itemId);
        cartItemRepository.delete(item);
        cartItemRepository.flush();
        if (cartItemRepository.findAllByCart(cart).isEmpty()) {
            cart.setRestaurant(null);
        }
        bumpRevision(cart);
        return toResponse(cart);
    }

    @Transactional
    public CartDtos.CartResponse clearCart(String email) {
        Cart cart = lockedCart(email);
        cartItemRepository.deleteAll(cartItemRepository.findAllByCart(cart));
        cartItemRepository.flush();
        cart.setRestaurant(null);
        bumpRevision(cart);
        return toResponse(cart);
    }

    private Cart lockedCart(String email) {
        return cartRepository.findByUserEmailForUpdate(email).orElseGet(() -> createCart(email));
    }

    private Cart loadCart(String email) {
        return cartRepository.findActiveByUserEmail(email).orElseGet(() -> createCart(email));
    }

    private Cart createCart(String email) {
        AppUser user = appUserRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
        Cart existing = cartRepository.findByUserEmail(email).orElse(null);
        if (existing != null) {
            cartItemRepository.deleteAll(cartItemRepository.findAllByCart(existing));
            cartItemRepository.flush();
            existing.setStatus("ACTIVE");
            existing.setRestaurant(null);
            existing.setRevision(existing.getRevision() + 1);
            return cartRepository.save(existing);
        }
        Cart cart = new Cart().setId(UUID.randomUUID().toString()).setUser(user).setRevision(0).setStatus("ACTIVE");
        return cartRepository.save(cart);
    }

    private UserProfile profile(String email) {
        return userProfileRepository.findByUserEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User profile not found"));
    }

    private void validateDish(Dish dish, UserProfile profile) {
        if (!dish.getRestaurant().isOpen()) {
            throw badRequest("Restaurant is closed");
        }
        if (!dietaryCompatibilityService.isCompatible(dish, profile)) {
            throw badRequest("Dish is incompatible with the user's dietary restrictions");
        }
    }

    private CartItem ownedItem(Cart cart, Long itemId) {
        CartItem item = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cart item not found"));
        if (!item.getCart().getId().equals(cart.getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cart item not found");
        }
        return item;
    }

    private void bumpRevision(Cart cart) {
        cart.setRevision(cart.getRevision() + 1);
        cart.setUpdatedAt(LocalDateTime.now());
        cartRepository.save(cart);
    }

    private int requirePositiveQuantity(Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw badRequest("Quantity must be positive");
        }
        return quantity;
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    private CartDtos.CartResponse toResponse(Cart cart) {
        List<CartItem> items = cartItemRepository.findAllByCart(cart);
        List<CartDtos.Item> responseItems = items.stream()
                .map(item -> new CartDtos.Item(
                        item.getId(), item.getDish().getId(), item.getDish().getName(),
                        item.getQuantity(), item.getUnitPrice(),
                        item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()))))
                .toList();
        BigDecimal total = responseItems.stream()
                .map(CartDtos.Item::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        Restaurant restaurant = cart.getRestaurant();
        CartDtos.RestaurantSummary restaurantSummary = restaurant == null ? null
                : new CartDtos.RestaurantSummary(restaurant.getId(), restaurant.getName(),
                restaurant.getCity(), restaurant.getCuisine());
        int itemCount = items.stream().mapToInt(CartItem::getQuantity).sum();
        return new CartDtos.CartResponse(cart.getId(), restaurantSummary, responseItems,
                total, cart.getRevision(), itemCount);
    }
}
