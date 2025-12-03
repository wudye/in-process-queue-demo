package com.mwu.eshopv1.service.impl;

import com.mwu.eshopv1.repository.ProductInventoryRepository;
import com.mwu.eshopv1.repository.RedisDAO;
import com.mwu.eshopv1.service.ProductInventoryService;
import com.mwu.eshopv1.entity.ProductInventory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.util.Optional;


@Service
public class ProductInventoryServiceImpl implements ProductInventoryService {
    @Autowired
    private ProductInventoryRepository productInventoryMapper;
    @Autowired
    private RedisDAO redisDAO;

    @Autowired
    private ObjectMapper objectMapper;
    private Logger log = LoggerFactory.getLogger(getClass());

    @Override
    public void updateProductInventory(ProductInventory productInventory) {
        long inventoryCnt  = productInventory.getInventoryCnt();
        if (inventoryCnt < 0) {
            throw new RuntimeException("库存数量不能小于0");
        }
        Optional<ProductInventory> optional = productInventoryMapper.findByInventoryCnt(inventoryCnt);
        if (!optional.isPresent()) {
            throw new RuntimeException("库存数量不存在");
        }
        ProductInventory productInventory1 = optional.get();
        productInventory1.setInventoryCnt(productInventory.getInventoryCnt());
        productInventoryMapper.save(productInventory1);
        log.info("已更新数据库：商品 ID={}，库存={}", productInventory1.getProductId(), productInventory.getInventoryCnt());
    }

    @Override
    public ProductInventory findProductInventory(Integer productId) {
        log.info("数据库获取商品，商品 ID={}", productId);
        return productInventoryMapper.findById(Long.valueOf(productId)).orElse(null);
    }

    @Override
    public void removeProductInventoryCache(Integer productId) {
        redisDAO.del(buildKey(productId));
        log.info("已删除缓存：商品 ID={}", productId);
    }

    @Override
    public void setProductInventoryCache(ProductInventory productInventory) {
        log.info("设置缓存：{}", objectMapper.writeValueAsString(productInventory));
        redisDAO.set(buildKey(productInventory.getProductId()), productInventory.getInventoryCnt() + "");
    }

    @Override
    public ProductInventory getProductInventoryCache(Integer productId) {
        String result = redisDAO.get(buildKey(productId));

        if (result != null && !"".equals(result)) {
            try {
                Long inventoryCnt = Long.valueOf(result);
                return new ProductInventory(productId, inventoryCnt);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return null;
    }

    public static String buildKey(Integer productId) {
        return "product:inventory:" + productId;
    }
}