package com.tweb.ideashop.persistance;


import com.tweb.ideashop.modules.PasswordEncoderUtil;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class PasswordConverter implements AttributeConverter<String, String> {

    @Override
    public String convertToDatabaseColumn(String attribute) {
        if (attribute == null) {
            return null;
        }

        if (attribute.startsWith("$2a$") || attribute.startsWith("$2b$")) {
            return attribute;
        }
        return PasswordEncoderUtil.ENCODER.encode(attribute);
    }

    @Override
    public String convertToEntityAttribute(String dbData) {
        return dbData;
    }
}
