package com.twiggy.genie.cart.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;
import java.util.List;

public class CartDtos {
    @JsonIgnoreProperties(ignoreUnknown = false)
    public record AddItemRequest(String dishId, Integer quantity) {}

    @JsonIgnoreProperties(ignoreUnknown = false)
    public record QuantityRequest(Integer quantity) {}

    public record RestaurantSummary(String id, String name, String city, String cuisine) {}

    public record Item(Long id, String dishId, String name, Integer quantity,
                       BigDecimal unitPrice, BigDecimal subtotal) {}

    public record CartResponse(String cartId, RestaurantSummary restaurant, List<Item> items,
                               BigDecimal totalAmount, long revision, int itemCount) {}
}
