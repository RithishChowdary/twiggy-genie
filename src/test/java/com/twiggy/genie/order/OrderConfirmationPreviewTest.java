package com.twiggy.genie.order;

import com.twiggy.genie.order.entity.OrderConfirmation;
import com.twiggy.genie.order.repository.OrderConfirmationRepository;
import com.twiggy.genie.user.entity.AppUser;
import com.twiggy.genie.user.repository.AppUserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@ActiveProfiles("test")
class OrderConfirmationPreviewTest {

    @Autowired
    private AppUserRepository appUserRepository;

    @Autowired
    private OrderConfirmationRepository confirmationRepository;

    @Test
    void previewConfirmationCanBeSavedBeforeFoodOrderExists() {
        AppUser user = new AppUser();
        user.setEmail("preview-" + UUID.randomUUID() + "@example.com");
        user.setPassword("password");
        user.setFirstName("Preview");
        user.setLastName("User");
        appUserRepository.save(user);

        OrderConfirmation confirmation = new OrderConfirmation()
                .setConfirmationCode(UUID.randomUUID().toString())
                .setUser(user)
                .setCartId(UUID.randomUUID().toString())
                .setCartRevision(1)
                .setAmount(new BigDecimal("286.00"))
                .setExpiresAt(LocalDateTime.now().plusMinutes(5))
                .setConfirmationDate(LocalDateTime.now())
                .setStatus("PENDING")
                .setConsumed(false);

        OrderConfirmation saved = confirmationRepository.saveAndFlush(confirmation);

        assertNotNull(saved.getId());
        assertNull(saved.getFoodOrder());
    }
}
