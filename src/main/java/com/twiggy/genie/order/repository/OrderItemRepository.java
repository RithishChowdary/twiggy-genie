package com.twiggy.genie.order.repository;

import com.twiggy.genie.order.entity.FoodOrder;
import com.twiggy.genie.order.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    @Query("SELECT oi FROM OrderItem oi WHERE oi.foodOrder = :foodOrder")
    List<OrderItem> findByFoodOrder(@Param("foodOrder") FoodOrder foodOrder);

    @Query("SELECT oi FROM OrderItem oi WHERE oi.dish.id = :dishId")
    List<OrderItem> findByDishId(@Param("dishId") String dishId);

    @Query("SELECT oi FROM OrderItem oi WHERE oi.dish.name LIKE CONCAT('%', :name, '%')")
    List<OrderItem> findByDishNameContaining(@Param("name") String name);
}