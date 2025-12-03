package com.mwu.eshopv1.threadPool.manualConfig;
public interface Request {
    void process();

    Integer getProductId();

    boolean isForceRfresh();
}