package com.example.remote.dao;

import com.example.remote.entity.UserInfo;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UserInfoRepository extends JpaRepository<UserInfo, Long> {

//    UserInfo findUserInfoByOpenid(String openid);

    UserInfo findFirstByOpenidOrderByUpdateTimeDesc(String openid);
}
