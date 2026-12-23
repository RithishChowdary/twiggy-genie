package com.twiggy.genie.order.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class OrderDtos {
    public record PlaceRequest(String confirmationId, Boolean highValueAcknowledgement) {}

    public record PreviewItem(String dishId, String name, int quantity, BigDecimal unitPrice, BigDecimal subtotal) {}

    public record Preview(String confirmationId, String cartId, long cartRevision, String restaurantName,
                          List<PreviewItem> items, BigDecimal totalAmount, String currency,
                          LocalDateTime expiresAt, boolean requiresAdditionalConfirmation) {}

    public record OrderItemResponse(String dishId, String name, int quantity, BigDecimal unitPrice,
                                    BigDecimal subtotal) {}

    public record OrderResponse(String orderId, String restaurantName, List<OrderItemResponse> items,
                                BigDecimal totalAmount, String status, LocalDateTime createdAt,
                                LocalDateTime completedAt) {}
}
