package com.finalSupplementation.utils.dto;

import com.finalSupplementation.utils.enums.Brand;
import com.finalSupplementation.utils.enums.Material;
import com.finalSupplementation.utils.enums.Size;

import java.util.List;
import java.util.UUID;

public record TrouserTO(
        UUID id,
        String name,
        String description,
        Brand brand,
        Double price,
        Double review,
        Material material,
        Size size,
        Boolean isBuggy,
        Boolean isShort,
        List<String> characteristics
) {
}
