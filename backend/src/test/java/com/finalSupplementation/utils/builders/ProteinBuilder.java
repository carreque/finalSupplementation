package com.finalSupplementation.utils.builders;

import com.finalSupplementation.model.Feedback;
import com.finalSupplementation.model.Protein;
import com.finalSupplementation.utils.enums.Brand;

import java.util.List;

public class ProteinBuilder {
    private String name;
    private String description;
    private Brand brand;
    private Double price;
    private List<Feedback> feedback;
    private List<String> ingredients;
    private String flavour;
    private Boolean isVegan;
    private Boolean isNational;
    private Boolean isIsolate;
    private List<String> characteristics;

    public ProteinBuilder() {}

    public Protein build() {
        Protein protein = new Protein();
        protein.setName(this.name);
        protein.setDescription(this.description);
        protein.setBrand(this.brand);
        protein.setPrice(this.price);
        if (this.feedback != null) {
            protein.setFeedback(this.feedback);
        }
        protein.setIngredients(this.ingredients);
        protein.setVegan(this.isVegan);
        protein.setNational(this.isNational);
        protein.setFlavour(this.flavour);
        protein.setIsolate(this.isIsolate);
        protein.setCharacteristics(this.characteristics);
        return protein;
    }

    public ProteinBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public ProteinBuilder withDescription(String description) {
        this.description = description;
        return this;
    }

    public ProteinBuilder withBrand(Brand brand) {
        this.brand = brand;
        return this;
    }

    public ProteinBuilder withPrice(Double price) {
        this.price = price;
        return this;
    }

    public ProteinBuilder withFeedback(List<Feedback> feedback) {
        this.feedback = feedback;
        return this;
    }

    public ProteinBuilder withIngredients(List<String> ingredients) {
        this.ingredients = ingredients;
        return this;
    }

    public ProteinBuilder withFlavour(String flavour) {
        this.flavour = flavour;
        return this;
    }

    public ProteinBuilder withVegan(Boolean isVegan) {
        this.isVegan = isVegan;
        return this;
    }

    public ProteinBuilder withNational(Boolean isNational) {
        this.isNational = isNational;
        return this;
    }

    public ProteinBuilder withIsolate(Boolean isIsolate) {
        this.isIsolate = isIsolate;
        return this;
    }

    public ProteinBuilder withCharacteristics(List<String> characteristics) {
        this.characteristics = characteristics;
        return this;
    }
}
