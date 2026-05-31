package com.finalSupplementation.utils.builders;

import com.finalSupplementation.utils.dto.TShirtTO;
import com.finalSupplementation.utils.enums.Brand;
import com.finalSupplementation.utils.enums.Collar;
import com.finalSupplementation.utils.enums.Material;
import com.finalSupplementation.utils.enums.Size;

import java.util.List;
import java.util.UUID;

public class TShirtTOBuilder {
    private String name;
    private String description;
    private Brand brand;
    private Double price;
    private Double review;
    private Material material;
    private Size size;
    private Collar collar;
    private List<String> characteristics;

    public TShirtTOBuilder() {}

    public TShirtTO build() {
        return new TShirtTO(
                (UUID) null,
                this.name,
                this.description,
                this.brand,
                this.price,
                this.review,
                this.material,
                this.size,
                this.collar,
                this.characteristics
        );
    }

    public TShirtTOBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public TShirtTOBuilder withDescription(String description) {
        this.description = description;
        return this;
    }

    public TShirtTOBuilder withBrand(Brand brand) {
        this.brand = brand;
        return this;
    }

    public TShirtTOBuilder withPrice(Double price) {
        this.price = price;
        return this;
    }

    public TShirtTOBuilder withReview(Double review) {
        this.review = review;
        return this;
    }

    public TShirtTOBuilder withMaterial(Material material) {
        this.material = material;
        return this;
    }

    public TShirtTOBuilder withSize(Size size) {
        this.size = size;
        return this;
    }

    public TShirtTOBuilder withCollar(Collar collar) {
        this.collar = collar;
        return this;
    }

    public TShirtTOBuilder withCharacteristics(List<String> characteristics) {
        this.characteristics = characteristics;
        return this;
    }
}
