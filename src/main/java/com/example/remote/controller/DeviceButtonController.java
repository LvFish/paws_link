package com.example.remote.controller;

import com.example.remote.entity.Device;
import com.example.remote.entity.DeviceButton;
import com.example.remote.service.DeviceButtonService;
import com.example.remote.utils.ResponseVO;
import com.example.remote.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/device/{deviceId}/button")
public class DeviceButtonController {
    @Autowired
    private DeviceButtonService deviceButtonService;

    @GetMapping(value = "/list")
    @ResponseBody
    public ResponseVO<List<DeviceButton>> GetDeviceButtonList(@PathVariable(value = "deviceId") long deviceId) {
        try {
            List<DeviceButton> list = deviceButtonService.findDeviceButtonByDeviceId(deviceId);
            return Result.success(list);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Result.error("操作失败", 500);
    }

    @PostMapping(value = "/add")
    @ResponseBody
    public ResponseVO<DeviceButton> AddDevice(@RequestBody DeviceButton deviceButton) {
        try {
            DeviceButton result = deviceButtonService.save(deviceButton);
            return Result.success(result);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Result.error("操作失败", 500);
    }

    @PostMapping(value = "/{buttonId}/delete")
    @ResponseBody
    public ResponseVO<DeviceButton> DeleteDeviceButton(@PathVariable(value = "deviceId") long deviceId, @PathVariable(value = "buttonId") long buttonId) {
        try {
            DeviceButton result = deviceButtonService.deleteDeviceButton(deviceId, buttonId);
            return Result.success(result);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Result.error("操作失败", 500);
    }

    @PostMapping(value = "/{buttonId}/click")
    @ResponseBody
    public ResponseVO ClickDeviceButton(@PathVariable(value = "deviceId") long deviceId, @PathVariable(value = "buttonId") long buttonId) {
        try {
            deviceButtonService.clickDeviceButton(deviceId, buttonId);
            return Result.success(null);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Result.error("操作失败", 500);
    }
}
