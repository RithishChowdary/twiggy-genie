package com.twiggy.genie.order;

import com.twiggy.genie.order.entity.FoodOrder;
import com.twiggy.genie.order.entity.OrderStatusHistory;
import com.twiggy.genie.order.repository.FoodOrderRepository;
import com.twiggy.genie.order.repository.OrderStatusHistoryRepository;
import com.twiggy.genie.order.service.OrderStatusSimulator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class OrderStatusSimulatorTest {
    @Test
    void followsLifecycleAndRecordsEachTransition() {
        FoodOrderRepository orders = mock(FoodOrderRepository.class);
        OrderStatusHistoryRepository history = mock(OrderStatusHistoryRepository.class);
        when(orders.save(any(FoodOrder.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(history.save(any(OrderStatusHistory.class))).thenAnswer(invocation -> invocation.getArgument(0));
        OrderStatusSimulator simulator = new OrderStatusSimulator(orders, history);
        FoodOrder order = new FoodOrder().setStatus("PLACED");

        simulator.advance(order);
        assertEquals("ACCEPTED", order.getStatus());
        simulator.advance(order);
        assertEquals("PREPARING", order.getStatus());
        simulator.advance(order);
        assertEquals("OUT_FOR_DELIVERY", order.getStatus());
        simulator.advance(order);
        assertEquals("DELIVERED", order.getStatus());
        verify(history, times(4)).save(any(OrderStatusHistory.class));
    }

    @Test
    void cancelledAndDeliveredOrdersDoNotAdvance() {
        FoodOrderRepository orders = mock(FoodOrderRepository.class);
        OrderStatusHistoryRepository history = mock(OrderStatusHistoryRepository.class);
        OrderStatusSimulator simulator = new OrderStatusSimulator(orders, history);

        FoodOrder cancelled = new FoodOrder().setStatus("CANCELLED");
        FoodOrder delivered = new FoodOrder().setStatus("DELIVERED");
        simulator.advance(cancelled);
        simulator.advance(delivered);

        assertEquals("CANCELLED", cancelled.getStatus());
        assertEquals("DELIVERED", delivered.getStatus());
        verifyNoInteractions(history);
    }
}
