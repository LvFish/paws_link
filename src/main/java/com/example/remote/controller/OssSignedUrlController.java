package com.example.remote.controller;

import com.example.remote.service.AliyunOssService;
import com.example.remote.utils.ResponseVO;
import com.example.remote.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 阿里云OSS签名URL控制器
 * 用于生成私有存储文件的临时访问URL
 */
@RestController
@RequestMapping("/oss/signed-url")
public class OssSignedUrlController {

    @Autowired
    private AliyunOssService ossService;

    /**
     * 根据文件路径生成签名URL
     * @param filePath 文件在OSS中的完整路径
     * @param expireMinutes 过期时间（分钟，可选，默认60分钟）
     * @return 带签名的临时访问URL
     */
    @GetMapping("/generate")
    public ResponseVO<String> generateSignedUrl(@RequestParam("filePath") String filePath,
                                                 @RequestParam(value = "expireMinutes", defaultValue = "60") long expireMinutes) {
        try {
            String signedUrl = ossService.generateSignedUrl(filePath, expireMinutes);
            return Result.success(signedUrl);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("生成签名URL失败: " + e.getMessage(), 500);
        }
    }

    /**
     * 批量生成多个文件的签名URL
     * @param filePaths 文件路径数组
     * @param expireMinutes 过期时间（分钟，可选，默认60分钟）
     * @return 签名URL列表
     */
    @PostMapping("/batch-generate")
    public ResponseVO<java.util.List<String>> batchGenerateSignedUrls(@RequestBody java.util.List<String> filePaths,
                                                                       @RequestParam(value = "expireMinutes", defaultValue = "60") long expireMinutes) {
        try {
            java.util.List<String> signedUrls = new java.util.ArrayList<>();
            for (String filePath : filePaths) {
                String signedUrl = ossService.generateSignedUrl(filePath, expireMinutes);
                signedUrls.add(signedUrl);
            }
            return Result.success(signedUrls);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("批量生成签名URL失败: " + e.getMessage(), 500);
        }
    }

    /**
     * 生成用户头像的签名URL
     * @param userId 用户ID
     * @param expireMinutes 过期时间（分钟，可选，默认60分钟）
     * @return 头像的签名URL
     */
    @GetMapping("/avatar/{userId}")
    public ResponseVO<String> generateAvatarSignedUrl(@PathVariable String userId,
                                                       @RequestParam(value = "expireMinutes", defaultValue = "60") long expireMinutes) {
        try {
            // 假设用户头像存储在avatars文件夹下，文件名为userId.jpg
            String filePath = "wx-images/avatars/" + userId + ".jpg";
            String signedUrl = ossService.generateSignedUrl(filePath, expireMinutes);
            return Result.success(signedUrl);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("生成头像签名URL失败: " + e.getMessage(), 500);
        }
    }

    /**
     * 验证签名URL是否有效
     * @param signedUrl 签名URL
     * @return 验证结果
     */
    @GetMapping("/validate")
    public ResponseVO<Boolean> validateSignedUrl(@RequestParam("signedUrl") String signedUrl) {
        try {
            // 简单的URL格式验证
            if (signedUrl == null || signedUrl.trim().isEmpty()) {
                return Result.success(false);
            }
            
            // 检查是否包含签名参数
            boolean isValid = signedUrl.contains("Signature=") && 
                            signedUrl.contains("Expires=") && 
                            signedUrl.contains("OSSAccessKeyId=");
            
            return Result.success(isValid);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("验证签名URL失败: " + e.getMessage(), 500);
        }
    }
}