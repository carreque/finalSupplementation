package com.finalSupplementation.utils.builders;

import com.finalSupplementation.model.Feedback;
import com.finalSupplementation.model.Trouser;
import com.finalSupplementation.utils.enums.Brand;
import com.finalSupplementation.utils.enums.Material;
import com.finalSupplementation.utils.enums.Size;

import java.util.List;

public class TrouserBuilder {
    private String name;
    private String description;
    private Brand brand;
    private Double price;
    private List<Feedback> feedback;
    private Material material;
    private Size size;
    private Boolean isBuggy;
    private Boolean isShort;
    private List<String> characteristics;

    public TrouserBuilder() {}

    public Trouser build() {
        Trouser trouser = new Trouser();
        trouser.setName(this.name);
        trouser.setDescription(this.description);
        trouser.setBrand(this.brand);
        trouser.setPrice(this.price);
        if (this.feedback != null) {
            trouser.setFeedback(this.feedback);
        }
        trouser.setMaterial(this.material);
        trouser.setSize(this.size);
        trouser.setBuggy(this.isBuggy);
        trouser.setShort(this.isShort);
        trouser.setCharacteristics(this.characteristics);
        return trouser;
    }

    public TrouserBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public TrouserBuilder withDescription(String description) {
        this.description = description;
        return this;
    }

    public TrouserBuilder withBrand(Brand brand) {
        this.brand = brand;
        return this;
    }

    public TrouserBuilder withPrice(Double price) {
        this.price = price;
        return this;
    }

    public TrouserBuilder withFeedback(List<Feedback> feedback) {
        this.feedback = feedback;
        return this;
    }

    public TrouserBuilder withMaterial(Material material) {
        this.material = material;
        return this;
    }

    public TrouserBuilder withSize(Size size) {
        this.size = size;
        return this;
    }

    public TrouserBuilder withBuggy(Boolean isBuggy) {
        this.isBuggy = isBuggy;
        return this;
    }

    public TrouserBuilder withShort(Boolean isShort) {
        this.isShort = isShort;
        return this;
    }

    public TrouserBuilder withCharacteristics(List<String> characteristics) {
        this.characteristics = characteristics;
        return this;
    }
}
