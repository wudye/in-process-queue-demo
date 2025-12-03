package com.mwu.eshopv1.threadPool.reqeuest;

import com.mwu.eshopv1.entity.ProductInventory;
import com.mwu.eshopv1.service.ProductInventoryService;
import com.mwu.eshopv1.threadPool.manualConfig.Request;


public class ProductInventoryCacheRefreshRequest implements Request {

    private Integer productId;
    private ProductInventoryService productInventoryService;
    private boolean isForceRefresh;

    public ProductInventoryCacheRefreshRequest(Integer productId, ProductInventoryService productInventoryService, boolean isForceRefresh) {
        this.productId = productId;
        this.productInventoryService = productInventoryService;
        this.isForceRefresh = isForceRefresh;
    }

    @Override
    public void process() {
        // 1. 读取数据库库存
        ProductInventory productInventory = productInventoryService.findProductInventory(productId);
        // 2. 设置缓存
        productInventoryService.setProductInventoryCache(productInventory);
    }

    @Override
    public Integer getProductId() {
        return productId;
    }

    @Override
    public boolean isForceRfresh() {
        return isForceRefresh;
    }
}

