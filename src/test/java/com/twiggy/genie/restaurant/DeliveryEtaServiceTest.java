package com.twiggy.genie.restaurant;

import com.twiggy.genie.restaurant.service.DeliveryEtaService;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DeliveryEtaServiceTest {
    private final DeliveryEtaService service = new DeliveryEtaService(25);

    @Test
    void etaUsesPreparationPlusTravel() {
        DeliveryEtaService.Coordinates from = new DeliveryEtaService.Coordinates(0, 0);
        DeliveryEtaService.Coordinates to = new DeliveryEtaService.Coordinates(0, 0.2248);
        assertEquals(70, service.estimatedMinutes(from, to, 10));
    }

    @Test
    void unsupportedCityIsRejected() {
        assertThrows(ResponseStatusException.class, () -> service.cityCentre("Atlantis"));
    }
}
