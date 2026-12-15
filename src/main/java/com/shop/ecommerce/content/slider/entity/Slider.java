package com.shop.ecommerce.content.slider.entity;

import com.shop.ecommerce.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "slider")
@Getter
@Setter
@NoArgsConstructor
public class Slider extends BaseEntity {

    private String title;

    private String description;

    @Column(nullable = false)
    private String imageUrl;

    private String linkUrl;

    @Column(nullable = false)
    private int position;

    @Column(nullable = false)
    private boolean visible = true;


}
