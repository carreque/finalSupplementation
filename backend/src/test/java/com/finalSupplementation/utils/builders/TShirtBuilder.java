package com.finalSupplementation.utils.builders;

import com.finalSupplementation.model.Feedback;
import com.finalSupplementation.model.TShirt;
import com.finalSupplementation.utils.enums.Brand;
import com.finalSupplementation.utils.enums.Collar;
import com.finalSupplementation.utils.enums.Material;
import com.finalSupplementation.utils.enums.Size;

import java.util.List;

public class TShirtBuilder {
    private String name;
    private String description;
    private Brand brand;
    private Double price;
    private List<Feedback> feedback;
    private Material material;
    private Size size;
    private Collar collar;
    private List<String> characteristics;

    public TShirtBuilder() {}

    public TShirt build() {
        TShirt tshirt = new TShirt();
        tshirt.setName(this.name);
        tshirt.setDescription(this.description);
        tshirt.setBrand(this.brand);
        tshirt.setPrice(this.price);
        if (this.feedback != null) {
            tshirt.setFeedback(this.feedback);
        }
        tshirt.setMaterial(this.material);
        tshirt.setSize(this.size);
        tshirt.setCollar(this.collar);
        tshirt.setCharacteristics(this.characteristics);
        return tshirt;
    }

    public TShirtBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public TShirtBuilder withDescription(String description) {
        this.description = description;
        return this;
    }

    public TShirtBuilder withBrand(Brand brand) {
        this.brand = brand;
        return this;
    }

    public TShirtBuilder withPrice(Double price) {
        this.price = price;
        return this;
    }

    public TShirtBuilder withFeedback(List<Feedback> feedback) {
        this.feedback = feedback;
        return this;
    }

    public TShirtBuilder withMaterial(Material material) {
        this.material = material;
        return this;
    }

    public TShirtBuilder withSize(Size size) {
        this.size = size;
        return this;
    }

    public TShirtBuilder withCollar(Collar collar) {
        this.collar = collar;
        return this;
    }

    public TShirtBuilder withCharacteristics(List<String> characteristics) {
        this.characteristics = characteristics;
        return this;
    }
}
