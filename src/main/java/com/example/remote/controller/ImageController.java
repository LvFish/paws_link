package com.example.remote.controller;

import com.example.remote.entity.UserInfo;
import com.example.remote.service.AliyunOssService;
import com.example.remote.service.UserService;
import com.example.remote.utils.ResponseVO;
import com.example.remote.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.UUID;

@RestController
@RequestMapping("/image/{userId}")
public class ImageController {

    @Autowired
    private UserService userService;

    @Autowired
    private AliyunOssService ossService;

    @PostMapping(("/upload"))
    public ResponseVO<String> saveBase64Image(@PathVariable String userId, @RequestBody String base64Image) {
        try {
            // 去除 Base64 字符串中的前缀（如果有）
            String base64Data = base64Image;
            if (base64Image.startsWith("data:image")) {
                int commaIndex = base64Image.indexOf(',');
                if (commaIndex != -1) {
                    base64Data = base64Image.substring(commaIndex + 1);
                }
            }

            // 解码 Base64 字符串
            byte[] imageBytes = Base64.getDecoder().decode(base64Data);

            // 获取 static 文件夹的路径
            ClassLoader classLoader = getClass().getClassLoader();
            String staticPath = classLoader.getResource("static").getPath();


            // 生成唯一文件名
            String fileExtension = getFileExtensionFromBase64(base64Image);
            String uniqueFileName = UUID.randomUUID().toString() + fileExtension;
            Path filePath = Paths.get(staticPath, uniqueFileName);

            // 保存图片文件
            try (FileOutputStream fos = new FileOutputStream(filePath.toFile())) {
                fos.write(imageBytes);
            }

            // 返回图片 URL
            String imageUrl = "/" + uniqueFileName;
            // 更新用户数据
            UserInfo userInfo = userService.findUserInfoByOpenid(userId);
            if (userInfo != null) {
                Long timeNow = System.currentTimeMillis();
                userInfo.setAvatarUrl(imageUrl);
                userInfo.setUpdateTime(timeNow);
                userService.updateUserInfo(userInfo);
            }
            return Result.success(imageUrl);
        } catch (IOException e) {
            e.printStackTrace();
            return Result.error("保存图片时出错", 500);
        }
    }

    /**
     * 上传Base64图片到阿里云OSS服务器
     * 新增接口，专门用于上传到阿里云OSS
     */
    @PostMapping("/upload-to-oss")
    public ResponseVO<String> uploadBase64ImageToOss(@PathVariable String userId, @RequestBody String base64Image) {
        try {
            // 去除 Base64 字符串中的前缀（如果有）
            String base64Data = base64Image;
            if (base64Image.startsWith("data:image")) {
                int commaIndex = base64Image.indexOf(',');
                if (commaIndex != -1) {
                    base64Data = base64Image.substring(commaIndex + 1);
                }
            }

            // 获取文件扩展名
            String fileExtension = getFileExtensionFromBase64(base64Image);
            
            // 上传到阿里云OSS
            String imageUrl = ossService.uploadBase64Image(base64Data, fileExtension, "avatars");
            
            // 更新用户数据
            UserInfo userInfo = userService.findUserInfoByOpenid(userId);
            if (userInfo != null) {
                Long timeNow = System.currentTimeMillis();
                userInfo.setAvatarUrl(imageUrl);
                userInfo.setUpdateTime(timeNow);
                userService.updateUserInfo(userInfo);
            }
            return Result.success(imageUrl);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("上传图片到OSS失败: " + e.getMessage(), 500);
        }
    }

    private String getFileExtensionFromBase64(String base64Image) {
        if (base64Image.contains("data:image/jpeg")) {
            return ".jpg";
        } else if (base64Image.contains("data:image/png")) {
            return ".png";
        }
        return ".jpg"; // 默认返回 jpg 格式
    }
}
