package com.mwu.eshopv1.service;

import com.mwu.eshopv1.threadPool.manualConfig.Request;

public interface RequestAsyncProcessService {
    void process(Request request);
}