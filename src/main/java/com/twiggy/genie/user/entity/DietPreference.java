package com.twiggy.genie.user.entity;

public enum DietPreference {
    VEG,
    NONVEG,
    JAIN,
    EGGETARIAN;

    public static DietPreference fromRequest(String value) {
        if (value == null) {
            return null;
        }
        return switch (value.trim().toLowerCase()) {
            case "veg" -> VEG;
            case "nonveg" -> NONVEG;
            case "jain" -> JAIN;
            case "eggetarian" -> EGGETARIAN;
            default -> null;
        };
    }
}
