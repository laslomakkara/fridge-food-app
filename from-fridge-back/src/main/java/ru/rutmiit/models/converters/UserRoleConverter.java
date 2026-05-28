package ru.rutmiit.models.converters;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import ru.rutmiit.models.enums.UserRoles;

@Converter
public class UserRoleConverter implements AttributeConverter<UserRoles, String> {

    @Override
    public String convertToDatabaseColumn(UserRoles attribute) {
        if (attribute == null) return null;
        return attribute.name();
    }

    @Override
    public UserRoles convertToEntityAttribute(String dbData) {
        if (dbData == null) return null;
        return UserRoles.valueOf(dbData);
    }
}