package com.management.user.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * Converter giúp map enum Java ↔ PostgreSQL enum (txn_type)
 */
@Converter(autoApply = true)
public class TxnTypeConverter implements AttributeConverter<TxnType, String> {

    @Override
    public String convertToDatabaseColumn(TxnType attribute) {
        return attribute == null ? null : attribute.name();
    }

    @Override
    public TxnType convertToEntityAttribute(String dbData) {
        return dbData == null ? null : TxnType.valueOf(dbData);
    }
}
