package com.finalSupplementation.utils.dto;

import com.finalSupplementation.utils.enums.Brand;

import java.util.List;
import java.util.UUID;

public record ProteinTO(
UUID id,
String name,
String description,
Brand brand,
Double price,
Double review,
List<String> ingredients,
String flavour,
Boolean isVegan,
Boolean isNational,
Boolean isIsolate,
List<String> characteristics
) {
}
