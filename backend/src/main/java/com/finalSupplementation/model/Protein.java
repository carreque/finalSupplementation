package com.finalSupplementation.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("protein")
public class Protein extends Product{
    private String flavour;
    private Boolean isIsolate;

    public String getFlavour() {
        return flavour;
    }

    public void setFlavour(String flavour) {
        this.flavour = flavour;
    }

    public Boolean getIsolate() {
        return isIsolate;
    }

    public void setIsolate(Boolean isolate) {
        isIsolate = isolate;
    }
}
