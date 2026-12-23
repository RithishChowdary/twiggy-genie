package com.twiggy.genie.order.service;

import com.twiggy.genie.cart.entity.Cart;
import com.twiggy.genie.cart.entity.CartItem;
import com.twiggy.genie.cart.repository.CartItemRepository;
import com.twiggy.genie.cart.repository.CartRepository;
import com.twiggy.genie.order.dto.OrderDtos;
import com.twiggy.genie.order.entity.*;
import com.twiggy.genie.order.repository.*;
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
import java.util.*;

@Service
public class OrderService {
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final OrderConfirmationRepository confirmationRepository;
    private final FoodOrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final OrderStatusHistoryRepository historyRepository;
    private final AppUserRepository appUserRepository;
    private final UserProfileRepository profileRepository;
    private final DietaryCompatibilityService compatibilityService;

    public OrderService(CartRepository cartRepository, CartItemRepository cartItemRepository,
                        OrderConfirmationRepository confirmationRepository, FoodOrderRepository orderRepository,
                        OrderItemRepository orderItemRepository, OrderStatusHistoryRepository historyRepository,
                        AppUserRepository appUserRepository, UserProfileRepository profileRepository,
                        DietaryCompatibilityService compatibilityService) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.confirmationRepository = confirmationRepository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.historyRepository = historyRepository;
        this.appUserRepository = appUserRepository;
        this.profileRepository = profileRepository;
        this.compatibilityService = compatibilityService;
    }

    @Transactional
    public OrderDtos.Preview preview(String email) {
        Cart cart = cartRepository.findActiveByUserEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Active cart not found"));
        List<CartItem> items = cartItemRepository.findAllByCart(cart);
        if (items.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cart is empty");
        validateCart(email, cart, items);
        BigDecimal total = total(items);
        String code = UUID.randomUUID().toString();
        LocalDateTime expires = LocalDateTime.now().plusMinutes(5);
        AppUser user = appUserRepository.findByEmail(email).orElseThrow();
        OrderConfirmation confirmation = new OrderConfirmation()
                .setConfirmationCode(code).setUser(user).setCartId(cart.getId())
                .setCartRevision(cart.getRevision()).setAmount(total).setExpiresAt(expires)
                .setConfirmationDate(LocalDateTime.now()).setStatus("PENDING").setConsumed(false);
        confirmationRepository.save(confirmation);

        List<OrderDtos.PreviewItem> previewItems = items.stream().map(this::previewItem).toList();
        return new OrderDtos.Preview(code, cart.getId(), cart.getRevision(),
                cart.getRestaurant().getName(), previewItems, total, "INR", expires, total.compareTo(new BigDecimal("2000")) > 0);
    }

    @Transactional
    public OrderDtos.OrderResponse place(String email, OrderDtos.PlaceRequest request) {
        if (request == null || request.confirmationId() == null || request.confirmationId().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "confirmationId is required");
        }
        OrderConfirmation confirmation = confirmationRepository.findByConfirmationCodeForUpdate(request.confirmationId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Confirmation not found"));
        if (!confirmation.getUser().getEmail().equals(email)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Confirmation not found");
        }
        if (confirmation.isConsumed()) throw conflict("Confirmation already consumed");
        if (confirmation.getExpiresAt().isBefore(LocalDateTime.now())) throw conflict("Confirmation expired");
        Cart cart = cartRepository.findByIdForUpdate(confirmation.getCartId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cart not found"));
        if (cart.getRevision() != confirmation.getCartRevision()) throw conflict("Cart has changed");
        if (!"ACTIVE".equals(cart.getStatus())) throw conflict("Cart is no longer active");
        if (confirmation.getAmount().compareTo(new BigDecimal("2000")) > 0
                && !Boolean.TRUE.equals(request.highValueAcknowledgement())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "High-value acknowledgement required");
        }
        List<CartItem> items = cartItemRepository.findAllByCart(cart);
        if (items.isEmpty()) throw conflict("Cart is empty");
        validateCart(email, cart, items);
        if (total(items).compareTo(confirmation.getAmount()) != 0) throw conflict("Cart total changed");

        FoodOrder order = new FoodOrder().setOrderId(UUID.randomUUID().toString())
                .setUser(confirmation.getUser()).setRestaurant(cart.getRestaurant())
                .setStatus("PLACED").setTotalAmount(confirmation.getAmount());
        orderRepository.save(order);
        for (CartItem cartItem : items) {
            BigDecimal subtotal = cartItem.getUnitPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity()));
            OrderItem orderItem = new OrderItem().setFoodOrder(order).setDish(cartItem.getDish())
                    .setDishSnapshotId(cartItem.getDish().getId()).setDishName(cartItem.getDish().getName())
                    .setQuantity(cartItem.getQuantity()).setUnitPrice(cartItem.getUnitPrice()).setSubtotal(subtotal);
            orderItemRepository.save(orderItem);
        }
        historyRepository.save(new OrderStatusHistory().setFoodOrder(order).setStatus("PLACED")
                .setChangedAt(LocalDateTime.now()).setChangedBy("SYSTEM"));
        confirmation.setConsumed(true).setStatus("CONSUMED").setFoodOrder(order);
        confirmationRepository.save(confirmation);
        cartItemRepository.deleteAll(items);
        cartItemRepository.flush();
        cart.setStatus("CHECKED_OUT");
        cartRepository.save(cart);
        return toResponse(order);
    }

    @Transactional(readOnly = true)
    public List<OrderDtos.OrderResponse> list(String email) {
        return orderRepository.findAllByUserEmailOrderByCreatedAtDesc(email).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public OrderDtos.OrderResponse get(String email, String orderId) {
        FoodOrder order = orderRepository.findByOrderId(orderId)
                .filter(found -> found.getUser().getEmail().equals(email))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
        return toResponse(order);
    }

    @Transactional
    public OrderDtos.OrderResponse cancel(String email, String orderId) {
        FoodOrder order = orderRepository.findByOrderId(orderId)
                .filter(found -> found.getUser().getEmail().equals(email))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
        if (!Set.of("PLACED", "ACCEPTED", "PREPARING").contains(order.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Order cannot be cancelled in status " + order.getStatus());
        }
        order.setStatus("CANCELLED");
        orderRepository.save(order);
        historyRepository.save(new OrderStatusHistory().setFoodOrder(order).setStatus("CANCELLED")
                .setChangedAt(LocalDateTime.now()).setChangedBy(email));
        return toResponse(order);
    }

    private void validateCart(String email, Cart cart, List<CartItem> items) {
        if (cart.getRestaurant() == null || !cart.getRestaurant().isOpen()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Restaurant is closed");
        }
        UserProfile profile = profileRepository.findByUserEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User profile not found"));
        for (CartItem item : items) {
            if (!compatibilityService.isCompatible(item.getDish(), profile)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cart contains incompatible dish");
            }
        }
    }

    private BigDecimal total(List<CartItem> items) {
        return items.stream().map(item -> item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private OrderDtos.PreviewItem previewItem(CartItem item) {
        BigDecimal subtotal = item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
        return new OrderDtos.PreviewItem(item.getDish().getId(), item.getDish().getName(),
                item.getQuantity(), item.getUnitPrice(), subtotal);
    }

    private OrderDtos.OrderResponse toResponse(FoodOrder order) {
        List<OrderDtos.OrderItemResponse> items = orderItemRepository.findByFoodOrder(order).stream()
                .map(item -> new OrderDtos.OrderItemResponse(
                        item.getDishSnapshotId() == null ? item.getDish().getId() : item.getDishSnapshotId(),
                        item.getDishName() == null ? item.getDish().getName() : item.getDishName(),
                        item.getQuantity(), item.getUnitPrice(), item.getSubtotal()))
                .toList();
        return new OrderDtos.OrderResponse(order.getOrderId(),
                order.getRestaurant() == null ? null : order.getRestaurant().getName(),
                items, order.getTotalAmount(), order.getStatus(), order.getCreatedAt(), order.getCompletedAt());
    }

    private ResponseStatusException conflict(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }
}
