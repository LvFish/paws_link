package com.example.remote.controller;

import com.example.remote.entity.BaseDevice;
import com.example.remote.entity.BaseDeviceButton;
import com.example.remote.service.DeviceService;
import com.example.remote.utils.ResponseVO;
import com.example.remote.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/device/base")
public class BaseDeviceController {

    @Autowired
    private DeviceService deviceService;

    @GetMapping(value = "/list")
    @ResponseBody
    public ResponseVO<List<BaseDevice>> GetBaseDeviceList() {
        try {
            List<BaseDevice> result = deviceService.getBaseDeviceList();
            return Result.success(result);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Result.error("操作失败", 500);
    }

    @PostMapping(value = "/add")
    @ResponseBody
    public ResponseVO<BaseDevice> AddBaseDevice(@RequestBody BaseDevice baseDevice) {
        try {
            BaseDevice result = deviceService.saveBaseDevice(baseDevice);
            return Result.success(result);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Result.error("操作失败", 500);
    }

    @GetMapping(value = "/{id}/button/list")
    @ResponseBody
    public ResponseVO<List<BaseDeviceButton>> GetBaseDeviceButtonList(@PathVariable(value = "id") long id) {
        try {
            List<BaseDeviceButton> result = deviceService.getBaseDeviceButtonList(id);
            return Result.success(result);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Result.error("操作失败", 500);
    }

    @PostMapping(value = "/{id}/button/add")
    @ResponseBody
    public ResponseVO<BaseDeviceButton> AddBaseDeviceButton(@PathVariable(value = "id") long id, @RequestBody BaseDeviceButton baseDeviceButton) {
        try {
            baseDeviceButton.setBaseDeviceId(id);
            BaseDeviceButton result = deviceService.saveBaseDeviceButton(baseDeviceButton);
            return Result.success(result);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Result.error("操作失败", 500);
    }
}
