package com.twiggy.genie.order.entity;

import com.twiggy.genie.user.entity.AppUser;
import java.time.LocalDateTime;
import jakarta.persistence.*;
import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Accessors(chain = true)
@Entity
@Table(name = "order_confirmations")
public class OrderConfirmation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "confirmation_code", unique = true, nullable = false, updatable = false)
    private String confirmationCode;

    @ManyToOne
    @JoinColumn(name = "food_order_id", unique = true, nullable = true)
    private FoodOrder foodOrder;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private AppUser user;

    @Column(name = "cart_id")
    private String cartId;

    @Column(name = "cart_revision", nullable = false)
    private long cartRevision;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    @Column(name = "consumed", nullable = false)
    private boolean consumed;

    @Column(name = "status", nullable = false)
    private String status;

    @Column(name = "confirmation_date", nullable = false)
    private java.time.LocalDateTime confirmationDate;

    @Column(name = "amount", precision = 10, scale = 2)
    private BigDecimal amount;
}