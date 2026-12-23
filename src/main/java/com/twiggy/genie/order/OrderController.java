package com.twiggy.genie.order;

import com.twiggy.genie.order.dto.OrderDtos;
import com.twiggy.genie.order.service.OrderService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/preview")
    public OrderDtos.Preview preview(@AuthenticationPrincipal Jwt jwt) {
        return orderService.preview(jwt.getSubject());
    }

    @PostMapping("/place")
    public OrderDtos.OrderResponse place(@AuthenticationPrincipal Jwt jwt,
                                         @RequestBody OrderDtos.PlaceRequest request) {
        return orderService.place(jwt.getSubject(), request);
    }

    @GetMapping
    public List<OrderDtos.OrderResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return orderService.list(jwt.getSubject());
    }

    @GetMapping("/{orderId}")
    public OrderDtos.OrderResponse get(@AuthenticationPrincipal Jwt jwt, @PathVariable String orderId) {
        return orderService.get(jwt.getSubject(), orderId);
    }

    @PostMapping("/{orderId}/cancel")
    public OrderDtos.OrderResponse cancel(@AuthenticationPrincipal Jwt jwt, @PathVariable String orderId) {
        return orderService.cancel(jwt.getSubject(), orderId);
    }
}
