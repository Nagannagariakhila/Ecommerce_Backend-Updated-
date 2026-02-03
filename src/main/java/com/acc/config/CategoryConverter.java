package com.acc.config;

import com.acc.entity.Category;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Converter(autoApply = true)
public class CategoryConverter implements AttributeConverter<Category, String> {

    private static final Logger log = LoggerFactory.getLogger(CategoryConverter.class);

    @Override
    public String convertToDatabaseColumn(Category category) {
        if (category == null) {
            return null;
        }
        return category.name();
    }

    @Override
    public Category convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.trim().isEmpty()) {
            log.warn("Found empty category in DB, defaulting to SNACKS");
            return Category.SNACKS;
        }

        try {
            return Category.valueOf(dbData.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            log.error("Unknown category '{}' found in DB, defaulting to SNACKS", dbData);
            return Category.SNACKS;
        }
    }
}