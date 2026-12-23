package com.twiggy.genie.restaurant.service;

import com.twiggy.genie.dish.entity.Dish;
import com.twiggy.genie.dish.entity.DishType;
import com.twiggy.genie.user.entity.DietPreference;
import com.twiggy.genie.user.entity.UserProfile;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class DietaryCompatibilityService {

    public boolean isCompatible(Dish dish, UserProfile profile) {
        if (dish == null || profile == null) {
            return false;
        }
        if (!dietAllows(dish, profile.getDiet())) {
            return false;
        }
        Set<String> userAllergens = normalize(profile.getAllergens());
        Set<String> dishAllergens = normalize(dish.getAllergens());
        for (String allergen : userAllergens) {
            if (dishAllergens.contains(allergen)) {
                return false;
            }
        }
        return true;
    }

    public boolean dietAllows(Dish dish, DietPreference diet) {
        DishType type = dish.getVegType();
        if (diet == DietPreference.VEG) {
            return type == DishType.VEG;
        }
        if (diet == DietPreference.NONVEG) {
            return type == DishType.VEG || type == DishType.EGG || type == DishType.NON_VEG;
        }
        if (diet == DietPreference.EGGETARIAN) {
            return type == DishType.VEG || type == DishType.EGG;
        }
        if (diet == DietPreference.JAIN) {
            return type == DishType.VEG && dish.isJainFriendly();
        }
        return false;
    }

    public Set<String> normalize(Set<String> values) {
        if (values == null) {
            return Set.of();
        }
        return values.stream()
                .filter(value -> value != null && !value.isBlank())
                .map(value -> value.trim().toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());
    }
}
