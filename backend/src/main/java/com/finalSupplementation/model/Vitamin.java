package com.finalSupplementation.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.util.List;

@Entity
@DiscriminatorValue("vitamin")
public class Vitamin extends Product{
    @ElementCollection
    private List<String> vitamins;

    public List<String> getVitamins() {
        return vitamins;
    }

    public void setVitamins(List<String> vitamins) {
        this.vitamins = vitamins;
    }
}
