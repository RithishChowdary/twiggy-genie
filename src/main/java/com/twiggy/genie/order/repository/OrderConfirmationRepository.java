package com.twiggy.genie.order.repository;

import com.twiggy.genie.order.entity.OrderConfirmation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OrderConfirmationRepository extends JpaRepository<OrderConfirmation, Long> {

    @Query("SELECT oc FROM OrderConfirmation oc WHERE oc.confirmationCode = :code")
    Optional<OrderConfirmation> findByConfirmationCode(@Param("code") String code);

    @Query("SELECT oc FROM OrderConfirmation oc WHERE oc.foodOrder.id = :foodOrderId")
    Optional<OrderConfirmation> findByFoodOrderId(@Param("foodOrderId") Long foodOrderId);

    @Query("SELECT oc FROM OrderConfirmation oc WHERE oc.foodOrder.user.email = :email")
    Optional<OrderConfirmation> findByUserEmail(@Param("email") String email);
}