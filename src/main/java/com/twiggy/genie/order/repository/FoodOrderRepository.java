package com.twiggy.genie.order.repository;

import com.twiggy.genie.order.entity.FoodOrder;
import com.twiggy.genie.user.entity.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FoodOrderRepository extends JpaRepository<FoodOrder, Long> {

    @Query("SELECT fo FROM FoodOrder fo WHERE fo.user = :user")
    Optional<FoodOrder> findByUser(@Param("user") AppUser user);

    @Query("SELECT fo FROM FoodOrder fo WHERE fo.orderId = :orderId")
    Optional<FoodOrder> findByOrderId(@Param("orderId") String orderId);

    @Query("SELECT fo FROM FoodOrder fo WHERE fo.user.email = :email")
    Optional<FoodOrder> findByUserEmail(@Param("email") String email);

    @Query("SELECT fo FROM FoodOrder fo WHERE fo.status = :status")
    List<FoodOrder> findByStatus(@Param("status") String status);

    List<FoodOrder> findAllByUserEmailOrderByCreatedAtDesc(@Param("email") String email);
}