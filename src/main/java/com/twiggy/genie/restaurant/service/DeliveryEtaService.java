package com.twiggy.genie.restaurant.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@Service
public class DeliveryEtaService {

    public record Coordinates(double latitude, double longitude) {}

    private static final Map<String, Coordinates> CITY_CENTRES = Map.of(
            "bengaluru", new Coordinates(12.9716, 77.5946),
            "mumbai", new Coordinates(19.0760, 72.8777),
            "delhi", new Coordinates(28.6139, 77.2090),
            "hyderabad", new Coordinates(17.3850, 78.4867),
            "chennai", new Coordinates(13.0827, 80.2707),
            "pune", new Coordinates(18.5204, 73.8567));

    private final double averageSpeedKmPerHour;

    public DeliveryEtaService(@Value("${delivery.average-speed-kmph:25}") double averageSpeedKmPerHour) {
        this.averageSpeedKmPerHour = averageSpeedKmPerHour;
    }

    public Coordinates cityCentre(String city) {
        if (city == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "City is required to determine fallback delivery coordinates");
        }
        Coordinates coordinates = CITY_CENTRES.get(city.trim().toLowerCase(java.util.Locale.ROOT));
        if (coordinates == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Unsupported city '" + city + "'. Supported cities: Bengaluru, Mumbai, Delhi, Hyderabad, Chennai, Pune");
        }
        return coordinates;
    }

    public double distanceKm(Coordinates from, Coordinates to) {
        double earthRadiusKm = 6371.0;
        double latDistance = Math.toRadians(to.latitude() - from.latitude());
        double lonDistance = Math.toRadians(to.longitude() - from.longitude());
        double fromLat = Math.toRadians(from.latitude());
        double toLat = Math.toRadians(to.latitude());
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(fromLat) * Math.cos(toLat)
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        return earthRadiusKm * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    public int estimatedMinutes(Coordinates from, Coordinates to, int preparationMinutes) {
        double travelMinutes = distanceKm(from, to) / averageSpeedKmPerHour * 60.0;
        return (int) Math.ceil(preparationMinutes + travelMinutes);
    }
}
