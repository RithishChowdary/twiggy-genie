package com.twiggy.genie.cart.repository;

import com.twiggy.genie.cart.entity.Cart;
import com.twiggy.genie.cart.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    @Query("SELECT ci FROM CartItem ci WHERE ci.cart = :cart")
    Optional<CartItem> findByCart(@Param("cart") Cart cart);

    @Query("SELECT ci FROM CartItem ci WHERE ci.dish.id = :dishId")
    Optional<CartItem> findByDishId(@Param("dishId") String dishId);

    List<CartItem> findAllByCart(Cart cart);

    Optional<CartItem> findByCartAndDishId(Cart cart, String dishId);

    @Query("DELETE FROM CartItem ci WHERE ci.cart = :cart")
    int deleteByCart(@Param("cart") Cart cart);
}