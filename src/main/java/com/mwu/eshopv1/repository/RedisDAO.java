package com.mwu.eshopv1.repository;


/**
 * redis dao
 *
 * @author : zhuqiang
 * @date : 2019/4/3 21:22
 */
public interface RedisDAO {
    void set(String key, String value);

    String get(String key);

    void del(String buildKey);
}