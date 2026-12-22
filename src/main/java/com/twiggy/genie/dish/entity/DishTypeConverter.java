package com.twiggy.genie.dish.entity;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class DishTypeConverter implements AttributeConverter<DishType, String> {

    @Override
    public String convertToDatabaseColumn(DishType attribute) {
        return attribute == null ? null : attribute.getValue();
    }

    @Override
    public DishType convertToEntityAttribute(String dbData) {
        return DishType.fromValue(dbData);
    }
}
