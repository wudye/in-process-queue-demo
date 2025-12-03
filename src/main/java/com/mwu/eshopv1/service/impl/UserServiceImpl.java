package com.mwu.eshopv1.service.impl;

import com.mwu.eshopv1.entity.User;
import com.mwu.eshopv1.repository.UserRepository;
import com.mwu.eshopv1.service.RedisService;
import com.mwu.eshopv1.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
public class UserServiceImpl implements UserService {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RedisService redisService;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public User getUserInfo() {


        return userRepository.findAll().get(0);
    }

    @Override
    public User getCachedUserInfo() {

        String g = null;
            g = redisService.get("cached_user");
        if (g != null) {
            redisService.delete("cached_user");
        }

        redisService.set("cached_user", "{\"name\": \"zhangsan\", \"age\": 25}");

        String json = redisService.get("cached_user");

        // 建议：若不想每次检查 null，用 path()；若需要区分“字段不存在”与“字段存在但值为 null”，用 get() 并检查返回值。
        try {
            JsonNode jsonObject = objectMapper.readTree( json);
            System.out.println("Cached User from Redis: " + jsonObject.toString());
            String name = jsonObject.get("name").asText(null);
            int age = jsonObject.get("age").asInt(-1);
            String name2 = jsonObject.path("name").asText(null);
            int age2 = jsonObject.path("age").asInt(-1);

            User user = new User();
            user.setName(name);
            user.setAge(age);
            return user;

        } catch (Exception e) {
            throw new RuntimeException("Failed to parse cached_user JSON", e);

        }


    }
}



