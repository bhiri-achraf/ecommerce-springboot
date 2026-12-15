package com.shop.ecommerce.catalog.attribute.entity;

import com.shop.ecommerce.common.entity.BaseEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "attribute")
public class Attribute extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AttributeKind kind =AttributeKind.DROPDOWN;

    @Column(nullable = false)
    private int position;

    @Column(nullable = false)
    private boolean visible = true;



    public String getName() {return name;}
    public void setName(String name) {this.name = name;}
    public AttributeKind getKind() {return kind;}
    public void setKind(AttributeKind kind) {this.kind = kind;}
    public int getPosition() {return position;}
    public void setPosition(int position) {this.position = position;}
    public boolean isVisible() {return visible;}
    public void setVisible(boolean visible) {this.visible = visible;}

}
