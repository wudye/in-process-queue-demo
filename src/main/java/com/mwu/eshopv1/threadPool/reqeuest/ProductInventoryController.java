package com.mwu.eshopv1.threadPool.reqeuest;

import com.mwu.eshopv1.model.Response;
import com.mwu.eshopv1.service.ProductInventoryService;
import com.mwu.eshopv1.service.RequestAsyncProcessService;
import com.mwu.eshopv1.entity.ProductInventory;
import com.mwu.eshopv1.threadPool.manualConfig.Request;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 商品库存
 *
 * @author : zhuqiang
 * @date : 2019/4/6 15:23
 */
@RestController
public class ProductInventoryController {
    @Autowired
    private RequestAsyncProcessService requestAsyncProcessService;
    @Autowired
    private ProductInventoryService productInventoryService;

    /**
     * 更新商品库存
     */
    @RequestMapping("/updateProductInventory")
    public Response updateProductInventory(ProductInventory productInventory) {
        try {
            ProductInventoryDBUpdateRequest request = new ProductInventoryDBUpdateRequest(productInventory, productInventoryService);

//            productInventoryService.removeProductInventoryCache(productInventory.getProductId());
//            productInventoryService.updateProductInventory(productInventory);

            //2. 更新库存
            requestAsyncProcessService.process(request);
            return new Response(Response.SUCCESS);
        } catch (Exception e) {
            e.printStackTrace();
            return new Response(Response.FAILURE);
        }
    }

    @RequestMapping("/getProductInventory")
    public ProductInventory getProductInventory(Integer productId) {
        try {
            // 异步获取
            ProductInventoryCacheRefreshRequest request = new ProductInventoryCacheRefreshRequest(productId, productInventoryService, true);

//            ProductInventory productInventory = productInventoryService.findProductInventory(productId);
//            productInventoryService.setProductInventoryCache(productInventory);

            requestAsyncProcessService.process((Request) request);
            ProductInventory productInventory = null;

            long startTime = System.currentTimeMillis();
            long endTime = 0L;
            long waitTime = 0L;
            // 最多等待 200 毫秒
            while (true) {
                if (waitTime > 200) {
                    break;
                }
                // 尝试去redis中读取一次商品库存的缓存数据
                productInventory = productInventoryService.getProductInventoryCache(productId);

                // 如果读取到了结果，那么就返回
                if (productInventory != null) {
                    return productInventory;
                }
                // 如果没有读取到结果，那么等待一段时间
                else {
                    Thread.sleep(20);
                    endTime = System.currentTimeMillis();
                    waitTime = endTime - startTime;
                }
            }
            // 直接尝试从数据库中读取数据
            productInventory = productInventoryService.findProductInventory(productId);
            if (productInventory != null) {
                return productInventory;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new ProductInventory(productId, -1L);
    }
}
