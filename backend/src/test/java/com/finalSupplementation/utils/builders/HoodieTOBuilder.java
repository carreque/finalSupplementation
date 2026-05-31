package com.finalSupplementation.utils.builders;

import com.finalSupplementation.utils.dto.HoodieTO;
import com.finalSupplementation.utils.enums.Brand;
import com.finalSupplementation.utils.enums.Material;
import com.finalSupplementation.utils.enums.Size;

import java.util.List;
import java.util.UUID;

public class HoodieTOBuilder {
    private String name;
    private String description;
    private Brand brand;
    private Double price;
    private Double review;
    private Material material;
    private Size size;
    private Boolean hasHoodie;
    private Boolean hasPockets;
    private List<String> characteristics;

    public HoodieTOBuilder(){}

    public HoodieTO build(){
        return new HoodieTO(
                (UUID) null,
                this.name,
                this.description,
                this.brand,
                this.price,
                this.review,
                this.material,
                this.size,
                this.hasHoodie,
                this.hasPockets,
                this.characteristics
        );
    }

    public HoodieTOBuilder withName(String name){
        this.name = name;
        return this;
    }

    public HoodieTOBuilder withBrand(Brand brand){
        this.brand = brand;
        return this;
    }

    public HoodieTOBuilder withDescription(String description){
        this.description = description;
        return this;
    }

    public HoodieTOBuilder withReview(Double review){
        this.review = review;
        return this;
    }

    public HoodieTOBuilder withPrice(Double price){
        this.price = price;
        return this;
    }

    public HoodieTOBuilder withMaterial(Material material){
        this.material = material;
        return this;
    }

    public HoodieTOBuilder withSize(Size size){
        this.size = size;
        return this;
    }

    public HoodieTOBuilder withHasHoodie(Boolean hasHoodie){
        this.hasHoodie = hasHoodie;
        return this;
    }

    public HoodieTOBuilder withHasPockets(Boolean hasPockets){
        this.hasPockets = hasPockets;
        return this;
    }

    public HoodieTOBuilder withCharacteristics(List<String> characteristics){
        this.characteristics = characteristics;
        return this;
    }
}
