package org.example.model;

import java.util.Optional;

public enum FuelType {
    GASOLINE, DIESEL, LPG;

    public static Optional<FuelType> from(String raw){
        String normalized = raw.trim().toUpperCase();
        for(FuelType type : values()){
            if(type.name().equals(normalized))
                return Optional.of(type);
        }
        return Optional.empty();
    }
}
