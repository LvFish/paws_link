package com.example.remote.controller;

import com.example.remote.dto.CallbackRequestDTO;
import com.example.remote.entity.Callback;
import com.example.remote.service.CallbackService;
import com.example.remote.utils.ResponseVO;
import com.example.remote.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/callback")
public class CallbackController {

    @Autowired
    private CallbackService callbackService;

    /**
     * 新增反馈接口
     * @param requestDTO 反馈请求数据
     * @return 创建成功的反馈记录
     */
    @PostMapping("/create")
    public ResponseVO<Callback> createCallback(@RequestBody CallbackRequestDTO requestDTO) {
        try {
            // 创建反馈记录
            Callback callback = callbackService.createCallback(
                requestDTO.getOpenid(),
                requestDTO.getSuggest(),
                requestDTO.getImages(),
                requestDTO.getContactInfo()
            );

            return Result.success(callback);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("创建反馈失败: " + e.getMessage(), 500);
        }
    }

    /**
     * 根据ID获取反馈详情
     * @param id 反馈ID
     * @return 反馈详情
     */
    @GetMapping("/{id}")
    public ResponseVO<Callback> getCallbackById(@PathVariable Long id) {
        try {
            Callback callback = callbackService.getCallbackById(id);
            if (callback == null) {
                return Result.error("反馈记录不存在", 404);
            }
            return Result.success(callback);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取反馈详情失败: " + e.getMessage(), 500);
        }
    }

    /**
     * 根据openid获取用户的反馈列表
     * @param openid 用户openid
     * @return 反馈列表
     */
    @GetMapping("/user/{openid}")
    public ResponseVO<List<Callback>> getCallbacksByOpenid(@PathVariable String openid) {
        try {
            List<Callback> callbacks = callbackService.getCallbacksByOpenid(openid);
            return Result.success(callbacks);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取用户反馈列表失败: " + e.getMessage(), 500);
        }
    }

    /**
     * 获取所有反馈记录（管理员使用）
     * @return 所有反馈记录
     */
    @GetMapping("/all")
    public ResponseVO<List<Callback>> getAllCallbacks() {
        try {
            List<Callback> callbacks = callbackService.getAllCallbacks();
            return Result.success(callbacks);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取所有反馈失败: " + e.getMessage(), 500);
        }
    }

    /**
     * 删除反馈记录
     * @param id 反馈ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public ResponseVO<String> deleteCallback(@PathVariable Long id) {
        try {
            Callback callback = callbackService.getCallbackById(id);
            if (callback == null) {
                return Result.error("反馈记录不存在", 404);
            }
            
            callbackService.deleteCallback(id);
            return Result.success("删除成功");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("删除反馈失败: " + e.getMessage(), 500);
        }
    }
}