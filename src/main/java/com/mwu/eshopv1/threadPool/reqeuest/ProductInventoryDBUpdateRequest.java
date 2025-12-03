package com.mwu.eshopv1.threadPool.reqeuest;

import com.mwu.eshopv1.service.ProductInventoryService;
import com.mwu.eshopv1.entity.ProductInventory;
import com.mwu.eshopv1.threadPool.manualConfig.Request;

/**
 * 数据更新请求
 *
 * @author : zhuqiang
 * @date : 2019/4/3 23:05
 */
public class ProductInventoryDBUpdateRequest implements Request {
    private ProductInventory productInventory;
    private ProductInventoryService productInventoryService;

    public ProductInventoryDBUpdateRequest(ProductInventory productInventory, ProductInventoryService productInventoryService) {
        this.productInventory = productInventory;
        this.productInventoryService = productInventoryService;
    }

    @Override
    public void process() {
        //1. 删除缓存
        productInventoryService.removeProductInventoryCache(productInventory.getProductId());
        //2. 更新库存
        productInventoryService.updateProductInventory(productInventory);
    }

    @Override
    public Integer getProductId() {
        return productInventory.getProductId();
    }

    @Override
    public boolean isForceRfresh() {
        return false;
    }
}
