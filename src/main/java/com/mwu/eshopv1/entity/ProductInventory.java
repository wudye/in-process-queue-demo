package com.mwu.eshopv1.entity;


import jakarta.persistence.*;

@Entity
@Table(name = "product_inventory")
public class ProductInventory {
    /**
     * 商品库存数量
     */

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer productId;
    private Long inventoryCnt;

    public ProductInventory() {
    }

    public ProductInventory(Integer productId, Long inventoryCnt) {
        this.productId = productId;
        this.inventoryCnt = inventoryCnt;
    }

    public Long getInventoryCnt() {
        return inventoryCnt;
    }

    public void setInventoryCnt(Long inventoryCnt) {
        this.inventoryCnt = inventoryCnt;
    }

    public Integer getProductId() {
        return productId;
    }

    public void setProductId(Integer productId) {
        this.productId = productId;
    }
}