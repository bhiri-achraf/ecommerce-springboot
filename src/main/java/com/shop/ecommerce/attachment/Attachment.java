package com.shop.ecommerce.attachment;

import com.shop.ecommerce.common.BaseEntity;
import com.shop.ecommerce.product.Product;
import jakarta.persistence.*;

@Entity
@Table(name = "attachment")
public class Attachment extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name = "product_id")
    private Product product;

    @Column(nullable = false)
    private String label;

    private String url;

    private String externalLink;

    @Column(nullable = false)
    private int position;

    public void setProduct(Product product) {
        this.product = product;
    }
    public void setLabel(String label) {
        this.label = label;
    }
    public void setUrl(String url) {
        this.url = url;
    }
    public void setExternalLink(String externalLink) {
        this.externalLink = externalLink;
    }
    public void setPosition(int position) {
        this.position = position;
    }
    public Product getProduct() {
        return product;
    }
    public String getLabel() {
        return label;
    }
    public String getUrl() {
        return url;
    }
    public String getExternalLink() {
        return externalLink;
    }
    public int getPosition() {
        return position;
    }


}
