package com.finalSupplementation.model;

import com.finalSupplementation.utils.enums.Collar;
import jakarta.persistence.*;

@Entity
@DiscriminatorValue("tshirt")
public class TShirt extends Clothes{
    @Enumerated(EnumType.STRING)
    private Collar collar;

    public Collar getCollar() {
        return collar;
    }

    public void setCollar(Collar collar) {
        this.collar = collar;
    }
}
