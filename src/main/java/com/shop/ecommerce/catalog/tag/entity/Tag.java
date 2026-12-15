package com.shop.ecommerce.catalog.tag.entity;

import com.shop.ecommerce.common.entity.BaseEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "tag")
public class Tag extends BaseEntity {
   @Column(nullable = false,unique = true)
    private String label;

   @Column(nullable = false, unique = true)
   private String slug;


    public String getLabel() {return label;}
    public void setLabel(String label) {this.label = label;}
    public String getSlug() {return slug;}
    public void setSlug(String slug) {this.slug = slug;}
}
