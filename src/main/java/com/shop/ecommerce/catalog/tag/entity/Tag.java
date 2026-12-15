package com.shop.ecommerce.catalog.tag.entity;

import com.shop.ecommerce.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "tag")
@Getter
@Setter
@NoArgsConstructor
public class Tag extends BaseEntity {
   @Column(nullable = false,unique = true)
    private String label;

   @Column(nullable = false, unique = true)
   private String slug;


}
