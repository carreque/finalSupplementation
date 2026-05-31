package com.finalSupplementation.utils.builders;

import com.finalSupplementation.model.Feedback;
import com.finalSupplementation.model.Hoodie;
import com.finalSupplementation.utils.enums.Brand;
import com.finalSupplementation.utils.enums.Material;
import com.finalSupplementation.utils.enums.Size;

import java.util.List;

public class HoodieBuilder {
    private String name;
    private String description;
    private Brand brand;
    private Double price;
    private List<Feedback> feedback;
    private Material material;
    private Size size;
    private Boolean hasHoodie;
    private Boolean hasPockets;
    private List<String> characteristics;

    public HoodieBuilder(){}

    public Hoodie build(){
        Hoodie hoodie = new Hoodie();
        hoodie.setName(this.name);
        hoodie.setDescription(this.description);
        hoodie.setBrand(this.brand);
        if (this.feedback != null) {
            hoodie.setFeedback(this.feedback);
        }
        hoodie.setMaterial(this.material);
        hoodie.setSize(this.size);
        hoodie.setPrice(this.price);
        hoodie.setHasHoodie(this.hasHoodie);
        hoodie.setHasPockets(this.hasPockets);
        hoodie.setCharacteristics(this.characteristics);
        return hoodie;
    }

    public HoodieBuilder withName(String name){
        this.name = name;
        return this;
    }

    public HoodieBuilder withBrand(Brand brand){
        this.brand = brand;
        return this;
    }

    public HoodieBuilder withFeedback(List<Feedback> feedback){
        this.feedback = feedback;
        return this;
    }

    public HoodieBuilder withSize(Size size){
        this.size = size;
        return this;
    }

    public HoodieBuilder withDescription(String description){
        this.description = description;
        return this;
    }

    public HoodieBuilder withPrice(Double price){
        this.price = price;
        return this;
    }

    public HoodieBuilder withMaterial(Material material){
        this.material = material;
        return this;
    }

    public HoodieBuilder withHasHoodie(Boolean hasHoodie){
        this.hasHoodie = hasHoodie;
        return this;
    }

    public HoodieBuilder withHasPockets(Boolean hasPockets){
        this.hasPockets = hasPockets;
        return this;
    }

    public HoodieBuilder withCharacteristics(List<String> characteristics){
        this.characteristics = characteristics;
        return this;
    }
}
