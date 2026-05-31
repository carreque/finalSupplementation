package com.finalSupplementation.utils.builders;

import com.finalSupplementation.utils.dto.VitaminTO;
import com.finalSupplementation.utils.enums.Brand;

import java.util.List;
import java.util.UUID;

public class VitaminTOBuilder {
    private String name;
    private String description;
    private Brand brand;
    private Double price;
    private Double review;
    private List<String> ingredients;
    private List<String> vitamins;
    private Boolean isVegan;
    private Boolean isNational;
    private List<String> characteristics;

    public VitaminTOBuilder() {}

    public VitaminTO build() {
        return new VitaminTO(
                (UUID) null,
                this.name,
                this.description,
                this.brand,
                this.price,
                this.review,
                this.ingredients,
                this.vitamins,
                this.isVegan,
                this.isNational,
                this.characteristics
        );
    }

    public VitaminTOBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public VitaminTOBuilder withDescription(String description) {
        this.description = description;
        return this;
    }

    public VitaminTOBuilder withBrand(Brand brand) {
        this.brand = brand;
        return this;
    }

    public VitaminTOBuilder withPrice(Double price) {
        this.price = price;
        return this;
    }

    public VitaminTOBuilder withReview(Double review) {
        this.review = review;
        return this;
    }

    public VitaminTOBuilder withIngredients(List<String> ingredients) {
        this.ingredients = ingredients;
        return this;
    }

    public VitaminTOBuilder withVitamins(List<String> vitamins) {
        this.vitamins = vitamins;
        return this;
    }

    public VitaminTOBuilder withVegan(Boolean isVegan) {
        this.isVegan = isVegan;
        return this;
    }

    public VitaminTOBuilder withNational(Boolean isNational) {
        this.isNational = isNational;
        return this;
    }

    public VitaminTOBuilder withCharacteristics(List<String> characteristics) {
        this.characteristics = characteristics;
        return this;
    }
}
