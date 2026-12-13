package com.shop.ecommerce.attributeValue;

import com.shop.ecommerce.attribute.Attribute;
import com.shop.ecommerce.common.BaseEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "attribute_value")
public class AttributeValue extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name="attribute_id", nullable = false)
    private Attribute attribute;

    @Column(nullable = false)
    private String label;


    private  String colorCode;

    @Column(nullable = false)
    private int position;

    public Attribute getAttribute() {
        return attribute;
    }
    public void setAttribute(Attribute attribute) {
        this.attribute = attribute;
    }
    public String getLabel() {
        return label;
    }
    public void setLabel(String label) {
        this.label = label;

    }
    public String getColorCode() {
        return colorCode;
    }
    public void setColorCode(String colorCode) {
        this.colorCode = colorCode;
    }
    public int getPosition() {
        return position;
    }
    public void setPosition(int position) {
        this.position = position;
    }
}
