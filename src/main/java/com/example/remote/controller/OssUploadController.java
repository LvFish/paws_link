package com.example.remote.controller;

import com.example.remote.service.AliyunOssService;
import com.example.remote.utils.ResponseVO;
import com.example.remote.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 阿里云OSS图片上传控制器
 * 提供通用的图片上传功能
 */
@RestController
@RequestMapping("/oss")
public class OssUploadController {

    @Autowired
    private AliyunOssService ossService;

    /**
     * 上传图片文件到阿里云OSS
     * @param file 图片文件
     * @param folder 文件夹名称（可选）
     * @return 图片URL
     */
    @PostMapping("/upload-image")
    public ResponseVO<String> uploadImage(@RequestParam("file") MultipartFile file,
                                          @RequestParam(value = "folder", required = false) String folder) {
        try {
            String imageUrl = ossService.uploadImage(file, folder);
            return Result.success(imageUrl);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("上传图片失败: " + e.getMessage(), 500);
        }
    }

    /**
     * 上传Base64图片到阿里云OSS
     * @param base64Image Base64编码的图片数据
     * @param folder 文件夹名称（可选）
     * @return 图片URL
     */
    @PostMapping("/upload-base64")
    public ResponseVO<String> uploadBase64Image(@RequestBody String base64Image,
                                                 @RequestParam(value = "folder", required = false) String folder) {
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
            
            String uri = ossService.uploadBase64ImageWithUri(base64Data, fileExtension, folder);
            return Result.success(uri);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("上传Base64图片失败: " + e.getMessage(), 500);
        }
    }

    /**
     * 批量上传图片文件到阿里云OSS
     * @param files 图片文件数组
     * @param folder 文件夹名称（可选）
     * @return 图片URL列表
     */
    @PostMapping("/upload-images")
    public ResponseVO<java.util.List<String>> uploadImages(@RequestParam("files") MultipartFile[] files,
                                                            @RequestParam(value = "folder", required = false) String folder) {
        try {
            java.util.List<String> imageUrls = new java.util.ArrayList<>();
            for (MultipartFile file : files) {
                String imageUrl = ossService.uploadImage(file, folder);
                imageUrls.add(imageUrl);
            }
            return Result.success(imageUrls);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("批量上传图片失败: " + e.getMessage(), 500);
        }
    }

    @PostMapping("/upload-file2/{mac}")
    public ResponseVO<String> uploadFile(@PathVariable String mac, @RequestParam("file") MultipartFile file,
                                                           @RequestParam(value = "folder", required = false) String folder) {
        try {
            String fileUrl = ossService.uploadFile(file, folder, mac);
            return Result.success(fileUrl);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("上传文件失败: " + e.getMessage(), 500);
        }
    }

    /**
     * 根据Base64字符串获取文件扩展名
     */
    private String getFileExtensionFromBase64(String base64Image) {
        if (base64Image.contains("data:image/jpeg")) {
            return ".jpg";
        } else if (base64Image.contains("data:image/png")) {
            return ".png";
        } else if (base64Image.contains("data:image/gif")) {
            return ".gif";
        } else if (base64Image.contains("data:image/webp")) {
            return ".webp";
        } else if (base64Image.contains("data:image/bmp")) {
            return ".bmp";
        }
        return ".jpg"; // 默认返回 jpg 格式
    }
}