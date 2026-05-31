package com.finalSupplementation.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@DiscriminatorValue("hoodie")
public class Hoodie extends Clothes{
    private Boolean hasHoodie;
    public Boolean getHasPockets() {
        return hasPockets;
    }

    public void setHasPockets(Boolean hasPockets) {
        this.hasPockets = hasPockets;
    }

    private Boolean hasPockets;

    public Boolean getHasHoodie() {
        return hasHoodie;
    }

    public void setHasHoodie(Boolean hasHoodie) {
        this.hasHoodie = hasHoodie;
    }


}
