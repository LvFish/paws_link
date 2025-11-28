package com.example.remote.service;

import com.example.remote.dao.CallbackRepository;
import com.example.remote.entity.Callback;
import com.example.remote.utils.JsonUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;

@Service
public class CallbackService {

    @Autowired
    private CallbackRepository callbackRepository;

    /**
     * 创建新的反馈记录
     * @param openid 用户openid（必填）
     * @param suggest 建议内容
     * @param images 图片数组，将序列化为JSON字符串存储
     * @param contactInfo 联系方式
     * @return 保存后的反馈记录
     */
    public Callback createCallback(String openid, String suggest, List<String> images, String contactInfo) {
        Callback callback = new Callback();
        callback.setOpenid(openid);
        callback.setSuggest(suggest);
        
        // 序列化图片数组为JSON字符串
        if (images != null && !images.isEmpty()) {
            try {
                String imagesJson = JsonUtil.toJson(images);
                callback.setImages(imagesJson);
            } catch (IOException e) {
                throw new RuntimeException("图片序列化失败", e);
            }
        }
        
        callback.setContactInfo(contactInfo);
        callback.setCreateTime(System.currentTimeMillis());
        
        return callbackRepository.save(callback);
    }

    /**
     * 根据ID获取反馈记录
     * @param id 反馈ID
     * @return 反馈记录
     */
    public Callback getCallbackById(Long id) {
        return callbackRepository.findById(id).orElse(null);
    }

    /**
     * 根据openid获取用户的反馈记录列表
     * @param openid 用户openid
     * @return 反馈记录列表
     */
    public List<Callback> getCallbacksByOpenid(String openid) {
        return callbackRepository.findByOpenid(openid);
    }

    /**
     * 获取所有反馈记录
     * @return 所有反馈记录
     */
    public List<Callback> getAllCallbacks() {
        return callbackRepository.findAll();
    }

    /**
     * 删除反馈记录
     * @param id 反馈ID
     */
    public void deleteCallback(Long id) {
        callbackRepository.deleteById(id);
    }
}