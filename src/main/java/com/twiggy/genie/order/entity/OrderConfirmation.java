package com.twiggy.genie.order.entity;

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
    @JoinColumn(name = "food_order_id", unique = true, nullable = false)
    private FoodOrder foodOrder;

    @Column(name = "status", nullable = false)
    private String status;

    @Column(name = "confirmation_date", nullable = false)
    private java.time.LocalDateTime confirmationDate;

    @Column(name = "amount", precision = 10, scale = 2)
    private BigDecimal amount;
}