package com.twiggy.genie.cart;

import com.twiggy.genie.cart.dto.CartDtos;
import com.twiggy.genie.cart.service.CartService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public CartDtos.CartResponse getCart(@AuthenticationPrincipal Jwt jwt) {
        return cartService.getCart(jwt.getSubject());
    }

    @PostMapping("/items")
    public CartDtos.CartResponse addItem(@AuthenticationPrincipal Jwt jwt,
                                         @RequestBody CartDtos.AddItemRequest request) {
        return cartService.addItem(jwt.getSubject(), request);
    }

    @PatchMapping("/items/{itemId}")
    public CartDtos.CartResponse updateItem(@AuthenticationPrincipal Jwt jwt,
                                            @PathVariable Long itemId,
                                            @RequestBody CartDtos.QuantityRequest request) {
        return cartService.updateItem(jwt.getSubject(), itemId, request.quantity());
    }

    @DeleteMapping("/items/{itemId}")
    public CartDtos.CartResponse removeItem(@AuthenticationPrincipal Jwt jwt,
                                            @PathVariable Long itemId) {
        return cartService.removeItem(jwt.getSubject(), itemId);
    }

    @DeleteMapping
    public ResponseEntity<CartDtos.CartResponse> clearCart(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(cartService.clearCart(jwt.getSubject()));
    }
}
