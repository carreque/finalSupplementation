package com.finalSupplementation.utils.builders;

import com.finalSupplementation.utils.dto.ProteinTO;
import com.finalSupplementation.utils.enums.Brand;

import java.util.List;
import java.util.UUID;

public class ProteinTOBuilder {
    private String name;
    private String description;
    private Brand brand;
    private Double price;
    private Double review;
    private List<String> ingredients;
    private String flavour;
    private Boolean isVegan;
    private Boolean isNational;
    private Boolean isIsolate;
    private List<String> characteristics;

    public ProteinTOBuilder() {}

    public ProteinTO build() {
        return new ProteinTO(
                (UUID) null,
                this.name,
                this.description,
                this.brand,
                this.price,
                this.review,
                this.ingredients,
                this.flavour,
                this.isVegan,
                this.isNational,
                this.isIsolate,
                this.characteristics
        );
    }

    public ProteinTOBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public ProteinTOBuilder withDescription(String description) {
        this.description = description;
        return this;
    }

    public ProteinTOBuilder withBrand(Brand brand) {
        this.brand = brand;
        return this;
    }

    public ProteinTOBuilder withPrice(Double price) {
        this.price = price;
        return this;
    }

    public ProteinTOBuilder withReview(Double review) {
        this.review = review;
        return this;
    }

    public ProteinTOBuilder withIngredients(List<String> ingredients) {
        this.ingredients = ingredients;
        return this;
    }

    public ProteinTOBuilder withFlavour(String flavour) {
        this.flavour = flavour;
        return this;
    }

    public ProteinTOBuilder withVegan(Boolean isVegan) {
        this.isVegan = isVegan;
        return this;
    }

    public ProteinTOBuilder withNational(Boolean isNational) {
        this.isNational = isNational;
        return this;
    }

    public ProteinTOBuilder withIsolate(Boolean isIsolate) {
        this.isIsolate = isIsolate;
        return this;
    }

    public ProteinTOBuilder withCharacteristics(List<String> characteristics) {
        this.characteristics = characteristics;
        return this;
    }
}
