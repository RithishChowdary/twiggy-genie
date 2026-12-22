package com.twiggy.genie.order.repository;

import com.twiggy.genie.order.entity.FoodOrder;
import com.twiggy.genie.order.entity.OrderStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderStatusHistoryRepository extends JpaRepository<OrderStatusHistory, Long> {

    @Query("SELECT osh FROM OrderStatusHistory osh WHERE osh.foodOrder = :foodOrder")
    List<OrderStatusHistory> findByFoodOrder(@Param("foodOrder") FoodOrder foodOrder);

    @Query("SELECT osh FROM OrderStatusHistory osh WHERE osh.changedAt >= :startDate AND osh.changedAt <= :endDate")
    List<OrderStatusHistory> findByDateRange(@Param("startDate") java.time.LocalDateTime startDate, @Param("endDate") java.time.LocalDateTime endDate);
}