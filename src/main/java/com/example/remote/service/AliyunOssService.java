package com.example.remote.service;

import com.aliyun.oss.OSS;
import com.aliyun.oss.model.PutObjectRequest;
import com.example.remote.config.AliyunOssConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

@Service
public class AliyunOssService {

    @Autowired
    private OSS ossClient;

    @Autowired
    private AliyunOssConfig ossConfig;

    /**
     * 上传图片到阿里云OSS
     * @param file 图片文件
     * @param folder 文件夹名称（可选）
     * @return 图片URL
     */
    public String uploadImage(MultipartFile file, String folder) throws IOException {
        // 验证文件类型
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !isImageFile(originalFilename)) {
            throw new IllegalArgumentException("只支持图片文件上传");
        }

        // 生成文件名
        String fileName = generateFileName(originalFilename, folder);

        // 上传到OSS
        try {
            PutObjectRequest putObjectRequest = new PutObjectRequest(
                    ossConfig.getBucketName(),
                    fileName,
                    new ByteArrayInputStream(file.getBytes())
            );

            ossClient.putObject(putObjectRequest);

            // 生成访问URL
            return generateFileUrl(fileName);
        } catch (Exception e) {
            throw new RuntimeException("上传文件到OSS失败", e);
        }
    }

    /**
     * 上传Base64图片到阿里云OSS
     * @param base64Data Base64编码的图片数据
     * @param fileExtension 文件扩展名
     * @param folder 文件夹名称（可选）
     * @return 图片URL
     */
    public String uploadBase64Image(String base64Data, String fileExtension, String folder) {
        try {
            // 解码Base64数据
            byte[] imageBytes = java.util.Base64.getDecoder().decode(base64Data);

            // 生成文件名
            String fileName = generateFileName("image" + fileExtension, folder);

            // 上传到OSS
            PutObjectRequest putObjectRequest = new PutObjectRequest(
                    ossConfig.getBucketName(),
                    fileName,
                    new ByteArrayInputStream(imageBytes)
            );

            ossClient.putObject(putObjectRequest);

            // 生成访问URL
            return generateFileUrl(fileName);
        } catch (Exception e) {
            throw new RuntimeException("上传Base64图片到OSS失败", e);
        }
    }

    public String uploadBase64ImageWithUri(String base64Data, String fileExtension, String folder) {
        try {
            // 解码Base64数据
            byte[] imageBytes = java.util.Base64.getDecoder().decode(base64Data);

            // 生成文件名
            String fileName = generateFileName("image" + fileExtension, folder);

            // 上传到OSS
            PutObjectRequest putObjectRequest = new PutObjectRequest(
                    ossConfig.getBucketName(),
                    fileName,
                    new ByteArrayInputStream(imageBytes)
            );

            ossClient.putObject(putObjectRequest);

            return fileName;
        } catch (Exception e) {
            throw new RuntimeException("上传Base64图片到OSS失败", e);
        }
    }

    /**
     * 检查是否为图片文件
     */
    private boolean isImageFile(String filename) {
        String[] imageExtensions = {".jpg", ".jpeg", ".png", ".gif", ".bmp", ".webp"};
        String lowerCaseFilename = filename.toLowerCase();
        for (String ext : imageExtensions) {
            if (lowerCaseFilename.endsWith(ext)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 生成唯一的文件名
     */
    private String generateFileName(String originalFilename, String folder) {
        String timestamp = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        String uuid = UUID.randomUUID().toString().replace("-", "").substring(0, 8);

        // 获取文件扩展名
        String extension = "";
        int dotIndex = originalFilename.lastIndexOf(".");
        if (dotIndex > 0) {
            extension = originalFilename.substring(dotIndex);
        }

        // 构建文件路径
        StringBuilder fileNameBuilder = new StringBuilder();
        fileNameBuilder.append(ossConfig.getKeyPrefix());

        if (folder != null && !folder.trim().isEmpty()) {
            fileNameBuilder.append(folder).append("/");
        }

        fileNameBuilder.append(timestamp).append("_").append(uuid).append(extension);

        return fileNameBuilder.toString();
    }

    private String generateFileNameWithMac(String mac, String originalFilename, String folder) {
        String timestamp = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        String uuid = UUID.randomUUID().toString().replace("-", "").substring(0, 8);

        // 获取文件扩展名
        String extension = "";
        int dotIndex = originalFilename.lastIndexOf(".");
        if (dotIndex > 0) {
            extension = originalFilename.substring(dotIndex);
        }

        // 构建文件路径
        StringBuilder fileNameBuilder = new StringBuilder();
        fileNameBuilder.append(ossConfig.getKeyPrefix());

        if (folder != null && !folder.trim().isEmpty()) {
            fileNameBuilder.append(folder).append("/");
        }

        fileNameBuilder.append(timestamp).append("_").append(mac).append("_").append(uuid).append(extension);

        return fileNameBuilder.toString();
    }

    /**
     * 生成文件访问URL（带签名）
     */
    private String generateFileUrl(String fileName) {
        try {
            // 设置URL过期时间（1小时）
            Date expiration = new Date(System.currentTimeMillis() + 3600 * 1000);

            // 生成带签名的URL
            URL signedUrl = ossClient.generatePresignedUrl(ossConfig.getBucketName(), fileName, expiration);

            return signedUrl.toString();
        } catch (Exception e) {
            // 如果签名失败，返回普通URL（但可能无法访问私有存储）
            return "https://" + ossConfig.getBucketName() + "." + ossConfig.getRegion() + ".aliyuncs.com/" + fileName;
        }
    }

    /**
     * 生成文件访问URL（可自定义过期时间）
     * @param fileName 文件名
     * @param expireMinutes 过期时间（分钟）
     * @return 带签名的URL
     */
    public String generateSignedUrl(String fileName, long expireMinutes) {
        try {
            Date expiration = new Date(System.currentTimeMillis() + expireMinutes * 60 * 1000);
            URL signedUrl = ossClient.generatePresignedUrl(ossConfig.getBucketName(), fileName, expiration);
            return signedUrl.toString();
        } catch (Exception e) {
            throw new RuntimeException("生成签名URL失败", e);
        }
    }

    /**
     * 根据文件路径生成签名URL
     * @param filePath 文件在OSS中的完整路径
     * @param expireMinutes 过期时间（分钟）
     * @return 带签名的URL
     */
    public String generateSignedUrlByPath(String filePath, long expireMinutes) {
        return generateSignedUrl(filePath, expireMinutes);
    }

    /**
     * 上传任意文件到阿里云OSS
     * @param file 文件
     * @param folder 文件夹名称（可选）
     * @return 文件URL
     */
    public String uploadFile(MultipartFile file, String folder, String mac) throws IOException {
        // 验证文件
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.trim().isEmpty()) {
            throw new IllegalArgumentException("文件名不能为空");
        }

        // 检查文件大小（限制为50MB）
        if (file.getSize() > 50 * 1024 * 1024) {
            throw new IllegalArgumentException("文件大小不能超过50MB");
        }

        // 生成文件名
        String fileName = generateFileNameWithMac(mac, originalFilename, folder);

        // 上传到OSS
        try {
            PutObjectRequest putObjectRequest = new PutObjectRequest(
                    ossConfig.getBucketName(),
                    fileName,
                    new ByteArrayInputStream(file.getBytes())
            );

            ossClient.putObject(putObjectRequest);

            // 生成访问URL
            return fileName;
        } catch (Exception e) {
            throw new RuntimeException("上传文件到OSS失败", e);
        }
    }
}