package com.mwu.eshopv1.service;

import com.mwu.eshopv1.entity.User;

public interface UserService {
    User getUserInfo();

    User getCachedUserInfo();
}
