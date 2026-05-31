package com.finalSupplementation.utils.builders;

import com.finalSupplementation.model.Feedback;
import com.finalSupplementation.model.Vitamin;
import com.finalSupplementation.utils.enums.Brand;

import java.util.List;

public class VitaminBuilder {
    private String name;
    private String description;
    private Brand brand;
    private Double price;
    private List<Feedback> feedback;
    private List<String> ingredients;
    private List<String> vitamins;
    private Boolean isVegan;
    private Boolean isNational;
    private List<String> characteristics;

    public VitaminBuilder() {}

    public Vitamin build() {
        Vitamin vitamin = new Vitamin();
        vitamin.setName(this.name);
        vitamin.setDescription(this.description);
        vitamin.setBrand(this.brand);
        vitamin.setPrice(this.price);
        if (this.feedback != null) {
            vitamin.setFeedback(this.feedback);
        }
        vitamin.setIngredients(this.ingredients);
        vitamin.setVitamins(this.vitamins);
        vitamin.setVegan(this.isVegan);
        vitamin.setNational(this.isNational);
        vitamin.setCharacteristics(this.characteristics);
        return vitamin;
    }

    public VitaminBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public VitaminBuilder withDescription(String description) {
        this.description = description;
        return this;
    }

    public VitaminBuilder withBrand(Brand brand) {
        this.brand = brand;
        return this;
    }

    public VitaminBuilder withPrice(Double price) {
        this.price = price;
        return this;
    }

    public VitaminBuilder withFeedback(List<Feedback> feedback) {
        this.feedback = feedback;
        return this;
    }

    public VitaminBuilder withIngredients(List<String> ingredients) {
        this.ingredients = ingredients;
        return this;
    }

    public VitaminBuilder withVitamins(List<String> vitamins) {
        this.vitamins = vitamins;
        return this;
    }

    public VitaminBuilder withVegan(Boolean isVegan) {
        this.isVegan = isVegan;
        return this;
    }

    public VitaminBuilder withNational(Boolean isNational) {
        this.isNational = isNational;
        return this;
    }

    public VitaminBuilder withCharacteristics(List<String> characteristics) {
        this.characteristics = characteristics;
        return this;
    }
}
