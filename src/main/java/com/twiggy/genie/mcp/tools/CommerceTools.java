package com.twiggy.genie.mcp.tools;

import com.twiggy.genie.cart.dto.CartDtos;
import com.twiggy.genie.cart.service.CartService;
import com.twiggy.genie.dish.repository.DishRepository;
import com.twiggy.genie.mcp.CurrentUserProvider;
import com.twiggy.genie.order.dto.OrderDtos;
import com.twiggy.genie.order.service.OrderService;
import com.twiggy.genie.restaurant.dto.RestaurantMenuResponse;
import com.twiggy.genie.restaurant.dto.RestaurantSearchResponse;
import com.twiggy.genie.restaurant.service.RestaurantCommerceService;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class CommerceTools {
    private final RestaurantCommerceService restaurantService;
    private final CartService cartService;
    private final OrderService orderService;
    private final DishRepository dishRepository;
    private final CurrentUserProvider currentUser;

    public CommerceTools(RestaurantCommerceService restaurantService, CartService cartService,
                         OrderService orderService, DishRepository dishRepository,
                         CurrentUserProvider currentUser) {
        this.restaurantService = restaurantService;
        this.cartService = cartService;
        this.orderService = orderService;
        this.dishRepository = dishRepository;
        this.currentUser = currentUser;
    }

    @McpTool(name = "search_restaurants", description = "Search orderable restaurants and compatible dishes")
    public List<RestaurantSearchResponse> searchRestaurants(
            @McpToolParam(required = false, description = "City; defaults to the authenticated user's profile city") String city,
            @McpToolParam(required = false, description = "Cuisine, matched case-insensitively") String cuisine,
            @McpToolParam(required = false, description = "Maximum compatible dish price") BigDecimal maxDishPrice,
            @McpToolParam(required = false, description = "Minimum restaurant rating") Double minRating,
            @McpToolParam(required = false, description = "Maximum estimated delivery minutes") Integer maxDeliveryMinutes,
            @McpToolParam(required = false, description = "Minimum dish spice level") Integer minSpiceLevel,
            @McpToolParam(required = false, description = "Maximum dish spice level") Integer maxSpiceLevel,
            @McpToolParam(required = false, description = "Only return vegetarian dishes") Boolean vegOnly) {
        List<RestaurantSearchResponse> matches = restaurantService.search(currentUser.email(), city, cuisine,
                minRating, null, maxDishPrice, vegOnly, maxDeliveryMinutes, null, null);
        if (minSpiceLevel == null && maxSpiceLevel == null) {
            return matches;
        }
        return matches.stream().map(restaurant -> {
            List<RestaurantSearchResponse.DishSummary> dishes = restaurant.matchingDishes().stream()
                    .filter(dish -> {
                        var entity = dishRepository.findById(dish.id()).orElse(null);
                        return entity != null
                                && (minSpiceLevel == null || entity.getSpiceLevel() >= minSpiceLevel)
                                && (maxSpiceLevel == null || entity.getSpiceLevel() <= maxSpiceLevel);
                    }).toList();
            return dishes.isEmpty() ? null : new RestaurantSearchResponse(
                    restaurant.id(), restaurant.name(), restaurant.city(), restaurant.cuisine(),
                    restaurant.rating(), restaurant.priceBand(), restaurant.open(),
                    restaurant.estimatedDeliveryMinutes(), dishes);
        }).filter(java.util.Objects::nonNull).toList();
    }

    @McpTool(name = "get_menu", description = "Get a restaurant menu and authenticated dietary compatibility")
    public RestaurantMenuResponse getMenu(
            @McpToolParam(required = true, description = "Restaurant identifier") String restaurantId) {
        return restaurantService.menu(currentUser.email(), restaurantId);
    }

    @McpTool(name = "add_to_cart", description = "Add a compatible dish to the authenticated user's cart")
    public CartDtos.CartResponse addToCart(
            @McpToolParam(required = true, description = "Dish identifier") String dishId,
            @McpToolParam(required = true, description = "Positive quantity") Integer quantity) {
        return cartService.addItem(currentUser.email(), new CartDtos.AddItemRequest(dishId, quantity));
    }

    @McpTool(name = "view_cart", description = "View the authenticated user's active cart")
    public CartDtos.CartResponse viewCart() {
        return cartService.getCart(currentUser.email());
    }

    @McpTool(name = "preview_order", description = "Create an order confirmation preview without placing an order")
    public OrderDtos.Preview previewOrder() {
        return orderService.preview(currentUser.email());
    }

    @McpTool(name = "place_order", description = "Place an order using a valid owned confirmation")
    public OrderDtos.OrderResponse placeOrder(
            @McpToolParam(required = true, description = "Preview confirmation identifier") String confirmationId,
            @McpToolParam(required = false, description = "Explicit acknowledgement for orders above INR 2000") Boolean highValueAcknowledgement) {
        return orderService.place(currentUser.email(),
                new OrderDtos.PlaceRequest(confirmationId, Boolean.TRUE.equals(highValueAcknowledgement)));
    }

    @McpTool(name = "track_order", description = "Track an order owned by the authenticated user")
    public OrderDtos.OrderResponse trackOrder(
            @McpToolParam(required = true, description = "Order identifier") String orderId) {
        return orderService.get(currentUser.email(), orderId);
    }

    @McpTool(name = "cancel_order", description = "Cancel an owned order while it is in an allowed state")
    public OrderDtos.OrderResponse cancelOrder(
            @McpToolParam(required = true, description = "Order identifier") String orderId) {
        return orderService.cancel(currentUser.email(), orderId);
    }
}
