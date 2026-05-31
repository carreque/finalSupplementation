package com.finalSupplementation.utils.builders;

import com.finalSupplementation.utils.dto.TrouserTO;
import com.finalSupplementation.utils.enums.Brand;
import com.finalSupplementation.utils.enums.Material;
import com.finalSupplementation.utils.enums.Size;

import java.util.List;
import java.util.UUID;

public class TrouserTOBuilder {
    private String name;
    private String description;
    private Brand brand;
    private Double price;
    private Double review;
    private Material material;
    private Size size;
    private Boolean isBuggy;
    private Boolean isShort;
    private List<String> characteristics;

    public TrouserTOBuilder() {}

    public TrouserTO build() {
        return new TrouserTO(
                (UUID) null,
                this.name,
                this.description,
                this.brand,
                this.price,
                this.review,
                this.material,
                this.size,
                this.isBuggy,
                this.isShort,
                this.characteristics
        );
    }

    public TrouserTOBuilder withName(String name) {
        this.name = name;
        return this;
    }

    public TrouserTOBuilder withDescription(String description) {
        this.description = description;
        return this;
    }

    public TrouserTOBuilder withBrand(Brand brand) {
        this.brand = brand;
        return this;
    }

    public TrouserTOBuilder withPrice(Double price) {
        this.price = price;
        return this;
    }

    public TrouserTOBuilder withReview(Double review) {
        this.review = review;
        return this;
    }

    public TrouserTOBuilder withMaterial(Material material) {
        this.material = material;
        return this;
    }

    public TrouserTOBuilder withSize(Size size) {
        this.size = size;
        return this;
    }

    public TrouserTOBuilder withBuggy(Boolean isBuggy) {
        this.isBuggy = isBuggy;
        return this;
    }

    public TrouserTOBuilder withShort(Boolean isShort) {
        this.isShort = isShort;
        return this;
    }

    public TrouserTOBuilder withCharacteristics(List<String> characteristics) {
        this.characteristics = characteristics;
        return this;
    }
}
