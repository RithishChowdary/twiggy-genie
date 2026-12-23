package com.twiggy.genie.order.repository;

import com.twiggy.genie.order.entity.OrderConfirmation;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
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

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT oc FROM OrderConfirmation oc WHERE oc.confirmationCode = :code")
    Optional<OrderConfirmation> findByConfirmationCodeForUpdate(@Param("code") String code);
}