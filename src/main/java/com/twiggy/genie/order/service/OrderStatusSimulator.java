package com.twiggy.genie.order.service;

import com.twiggy.genie.order.entity.FoodOrder;
import com.twiggy.genie.order.entity.OrderStatusHistory;
import com.twiggy.genie.order.repository.FoodOrderRepository;
import com.twiggy.genie.order.repository.OrderStatusHistoryRepository;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@ConditionalOnProperty(prefix = "order.simulator", name = "enabled", havingValue = "true", matchIfMissing = true)
public class OrderStatusSimulator {
    private static final Map<String, String> NEXT = Map.of(
            "PLACED", "ACCEPTED",
            "ACCEPTED", "PREPARING",
            "PREPARING", "OUT_FOR_DELIVERY",
            "OUT_FOR_DELIVERY", "DELIVERED");

    private final FoodOrderRepository orderRepository;
    private final OrderStatusHistoryRepository historyRepository;

    public OrderStatusSimulator(FoodOrderRepository orderRepository,
                                OrderStatusHistoryRepository historyRepository) {
        this.orderRepository = orderRepository;
        this.historyRepository = historyRepository;
    }

    @Scheduled(fixedDelayString = "${order.simulator.interval-ms:60000}")
    public void scheduledAdvance() {
        advanceAll();
    }

    @Transactional
    public void advanceAll() {
        for (String status : List.of("PLACED", "ACCEPTED", "PREPARING", "OUT_FOR_DELIVERY")) {
            for (FoodOrder order : orderRepository.findByStatus(status)) {
                advance(order);
            }
        }
    }

    @Transactional
    public void advance(FoodOrder order) {
        String next = NEXT.get(order.getStatus());
        if (next == null) return;
        order.setStatus(next);
        if ("DELIVERED".equals(next)) order.setCompletedAt(LocalDateTime.now());
        orderRepository.save(order);
        historyRepository.save(new OrderStatusHistory().setFoodOrder(order).setStatus(next)
                .setChangedAt(LocalDateTime.now()).setChangedBy("SIMULATOR"));
    }
}
