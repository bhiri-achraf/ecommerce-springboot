package com.shop.ecommerce.catalog.category.entity;

import com.shop.ecommerce.common.entity.BaseEntity;
import jakarta.persistence.*;

@Entity
@Table(name="category")
public class Category extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="parent_id")
    private Category parent;

    @Column(nullable = false)
    private String label;

    @Column(nullable = false,unique = true)
    private String slug;

    @Column(nullable = false)
    private int position;

    @Column(nullable = false)
    private  boolean visible=true;


    public Category getParent() {return parent;}
    public void setParent(Category parent) {this.parent = parent;}
    public String getLabel() {return label;}
    public void setLabel(String label) {this.label = label;}
    public String getSlug() {return slug;}
    public void setSlug(String slug) {this.slug = slug;}
    public int getPosition() {return position;}
    public void setPosition(int position) {this.position = position;}
    public boolean isVisible() {return visible;}
    public void setVisible(boolean visible) {this.visible = visible;}
}
