package com.example.remote.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.remote.dao.UserInfoRepository;
import com.example.remote.entity.UserInfo;

@Service
public class UserService {
    
    @Autowired
    private UserInfoRepository userInfoRepository;

    public UserInfo login(String openid) {
        UserInfo userInfo = findUserInfoByOpenid(openid);
        if (userInfo == null){
            userInfo = new UserInfo();
            userInfo.setOpenid(openid);
            Long timeNow = System.currentTimeMillis();
            userInfo.setCreateTime(timeNow);
            userInfo.setUpdateTime(timeNow);
            userInfoRepository.save(userInfo);
        }
        return userInfo;
    }

    public UserInfo createUserInfo(UserInfo userInfo) {
        if (userInfo == null) {
            return null;
        }
        Long timeNow = System.currentTimeMillis();
        userInfo.setCreateTime(timeNow);
        userInfo.setUpdateTime(timeNow);
        return userInfoRepository.save(userInfo);
    }

    public UserInfo findUserInfoByOpenid(String openid) {
        return userInfoRepository.findFirstByOpenidOrderByUpdateTimeDesc(openid);
    }
    public void updateUserInfo(UserInfo userInfo) {
        if (userInfo == null) {
            return;
        }
        // 获取数据库中现有的用户信息
        UserInfo existingUserInfo = findUserInfoByOpenid(userInfo.getOpenid());
        if (existingUserInfo != null) {
            // 反射获取所有字段并更新有值的字段
            java.lang.reflect.Field[] fields = UserInfo.class.getDeclaredFields();
            for (java.lang.reflect.Field field : fields) {
                field.setAccessible(true);
                try {
                    Object newValue = field.get(userInfo);
                    if (newValue != null) {
                        field.set(existingUserInfo, newValue);
                    }
                } catch (IllegalAccessException e) {
                    // 处理异常
                    e.printStackTrace();
                }
            }
            // 更新时间戳
            existingUserInfo.setUpdateTime(System.currentTimeMillis());
            userInfoRepository.save(existingUserInfo);
        }
    }
}