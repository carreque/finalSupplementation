package com.finalSupplementation.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@DiscriminatorValue("trouser")
public class Trouser extends Clothes{
    private Boolean isBuggy;
    private Boolean isShort;

    public Boolean getBuggy() {
        return isBuggy;
    }

    public void setBuggy(Boolean buggy) {
        isBuggy = buggy;
    }

    public Boolean getShort() {
        return isShort;
    }

    public void setShort(Boolean aShort) {
        isShort = aShort;
    }
}
