package com.example.remote.controller;

import com.example.remote.entity.UserInfo;
import com.example.remote.service.UserService;
import com.example.remote.utils.ResponseVO;
import com.example.remote.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping("/user/{userId}")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("update")
    public ResponseVO<UserInfo> updateUserInfo(@RequestBody UserInfo userInfo) {
        if (userInfo != null) {
            userService.updateUserInfo(userInfo);
        }
        return Result.success(userInfo);
    }
}
