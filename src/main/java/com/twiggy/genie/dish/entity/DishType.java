package com.twiggy.genie.dish.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum DishType {
    VEG("veg"),
    EGG("egg"),
    NON_VEG("nonveg");

    private final String value;

    public static DishType fromValue(String value) {
        if (value == null) {
            return null;
        }
        for (DishType type : values()) {
            if (type.value.equalsIgnoreCase(value)) {
                return type;
            }
        }
        return null;
    }
}