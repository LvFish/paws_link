package com.example.remote.dao;

import com.example.remote.entity.Callback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CallbackRepository extends JpaRepository<Callback, Long> {
    
    /**
     * 根据openid查询反馈记录
     * @param openid 用户openid
     * @return 反馈记录列表
     */
    List<Callback> findByOpenid(String openid);
}