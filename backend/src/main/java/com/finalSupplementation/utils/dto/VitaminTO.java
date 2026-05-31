package com.finalSupplementation.utils.dto;

import com.finalSupplementation.utils.enums.Brand;

import java.util.List;
import java.util.UUID;

public record VitaminTO(
        UUID id,
        String name,
        String description,
        Brand brand,
        Double price,
        Double review,
        List<String> ingredients,
        List<String> vitamins,
        Boolean isVegan,
        Boolean isNational,
        List<String> characteristics
) {
}
