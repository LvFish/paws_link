package com.example.remote.controller;

import com.example.remote.dto.LoginRequestDTO;
import com.example.remote.dto.LoginResponseDTO;
import com.example.remote.dto.RegisterRequestDTO;
import com.example.remote.entity.DeviceButton;
import com.example.remote.entity.UserInfo;
import com.example.remote.service.ApiService;
import com.example.remote.service.OtaService;
import com.example.remote.service.UserService;

import com.example.remote.utils.ResponseVO;
import com.example.remote.utils.Result;
import org.apache.catalina.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Controller
@RequestMapping("/api/auth")
public class AuthController {

    @Value("${wx.appid}")
    private String appId;

    @Value("${wx.secret}")
    private String secret;

    @Autowired
    private ApiService apiService;

    @Autowired
    private UserService userService;

    @Autowired
    private OtaService otaService;

    @PostMapping("/login")
    @ResponseBody
    public ResponseVO<LoginResponseDTO> login(@RequestBody LoginRequestDTO request) {
        // 调用微信接口
        String url = "https://api.weixin.qq.com/sns/jscode2session?appid=" + appId +
                "&secret=" + secret +
                "&js_code=" + request.getCode() +
                "&grant_type=authorization_code";
        try {
            var resultMap = apiService.sendRequest(url);
            if (resultMap.containsKey("errcode")){
                return Result.error("操作失败", 500);
            }
            String openId = resultMap.get("openid").toString();
            String sessionKey = resultMap.get("session_key").toString();
            UserInfo userInfo = userService.findUserInfoByOpenid(openId);
            if (userInfo == null) {
                //注册账号
                userInfo = new UserInfo();
                userInfo.setOpenid(openId);
                userInfo.setAvatarUrl("/f9f6f665-1e4c-44e7-9634-5bbde432ad6e.jpg");
                userInfo.setNickName("铲屎官momo");
                userInfo.setCreateTime(System.currentTimeMillis());
                userInfo.setUpdateTime(System.currentTimeMillis());
                userService.createUserInfo(userInfo);
            }
            LoginResponseDTO respData = new LoginResponseDTO();
            respData.setLogin(true);
            respData.setUserInfo(userInfo);
            respData.setOpenid(openId);
            respData.setSessionKey(sessionKey);
            return Result.success(respData);
        } catch (IOException e) {
            return Result.error("操作失败", 500);
        }
    }

    @PostMapping("/{open_id}/update")
    @ResponseBody
    public ResponseVO<UserInfo> updateUserInfo(@PathVariable(value = "open_id") String openId, @RequestBody RegisterRequestDTO req) {
        UserInfo userInfo = userService.findUserInfoByOpenid(openId);
        //更新nickName
        if (req.getNickName() != null || req.getBase64Image() != null) {
            if (req.getNickName() != null && req.getNickName().length() > 0) {
                userInfo.setNickName(req.getNickName());
            } else {
                String base64Image =  req.getBase64Image();
                String imageUrl = saveBase64Image(base64Image);
                userInfo.setAvatarUrl(imageUrl);
            }
            userService.updateUserInfo(userInfo);
        }
        return Result.success(userInfo);
    }

    @PostMapping("/{open_id}/mac/{mac}/ota_check")
    @ResponseBody
    public ResponseVO<Boolean> otaCheck(@PathVariable(value = "open_id") String openId, @PathVariable(value = "mac") String mac, @RequestBody RegisterRequestDTO req) {
        boolean needOta = otaService.NeedOta(openId, mac);
        return Result.success(needOta);
    }
    
    @PostMapping("/{open_id}/mac/{mac}/check_ota_result")
    @ResponseBody
    public ResponseVO<Boolean> checkOtaResult(@PathVariable(value = "open_id") String openId, @PathVariable(value = "mac") String mac, @RequestBody RegisterRequestDTO req) {
        boolean otaResult = otaService.checkOtaResult(openId, mac);
        return Result.success(otaResult);
    }

    @PostMapping("/{open_id}/mac/{mac}/device_ota")
    @ResponseBody
    public ResponseVO<Boolean> deviceOta(@PathVariable(value = "open_id") String openId, @PathVariable(value = "mac") String mac, @RequestBody RegisterRequestDTO req) {
        boolean otaSuccess = otaService.deviceOta(openId, mac);
        return Result.success(otaSuccess);
    }

    @PostMapping("/register")
    @ResponseBody
    public ResponseVO<String> register(@RequestBody RegisterRequestDTO req) {
        try {
            String base64Image =  req.getBase64Image();
            if (base64Image.isEmpty()) {
                return Result.error("图片不能为空", 500);
            }
            if (req.getNickName().isEmpty() ) {
                return Result.error("昵称不能为空", 500);
            }
            if (req.getCode().isEmpty() ) {
                return Result.error("code不能为空", 500);
            }
            String url = "https://api.weixin.qq.com/sns/jscode2session?appid=" + appId +
                    "&secret=" + secret +
                    "&js_code=" + req.getCode() +
                    "&grant_type=authorization_code";
            var resultMap = apiService.sendRequest(url);
            if (resultMap.containsKey("errcode")){
                return Result.error("操作失败", 500);
            }
            String openId = resultMap.get("openid").toString();
            String imageUrl = saveBase64Image(base64Image);
            UserInfo userInfo = userService.findUserInfoByOpenid(openId);
            if (userInfo != null) {
                //直接更新，然后返回
                userInfo.setNickName(req.getNickName());
                userInfo.setAvatarUrl(imageUrl);
                userService.updateUserInfo(userInfo);
            } else {
                userInfo = new UserInfo();
                userInfo.setNickName(req.getNickName());
                userInfo.setAvatarUrl(imageUrl);
                userInfo.setOpenid(openId);
                userInfo.setCreateTime(System.currentTimeMillis());
                userInfo.setUpdateTime(System.currentTimeMillis());
                userService.createUserInfo(userInfo);
            }
            return Result.success("注册成功");
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Result.error("操作失败", 500);
    }

    private String saveBase64Image(String base64Image) {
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

            String staticPath = "/var/remote/images";


            // 生成唯一文件名
            String fileExtension = getFileExtensionFromBase64(base64Image);
            String uniqueFileName = UUID.randomUUID().toString() + fileExtension;
            Path filePath = Paths.get(staticPath, uniqueFileName);

            // 保存图片文件
            try (FileOutputStream fos = new FileOutputStream(filePath.toFile())) {
                fos.write(imageBytes);
            }
            return "/" + uniqueFileName;
        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException("保存图片失败", e);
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