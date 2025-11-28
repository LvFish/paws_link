package com.example.remote.controller;

import com.example.remote.dao.DeviceRepository;
import com.example.remote.dto.MappingResponseDTO;
import com.example.remote.dto.ToyResponseDTO;
import com.example.remote.entity.BaseDevice;
import com.example.remote.entity.BaseDeviceButton;
import com.example.remote.entity.Device;
import com.example.remote.entity.DeviceMapping;
import com.example.remote.service.DeviceService;
import com.example.remote.utils.ResponseVO;
import com.example.remote.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/device")
public class DeviceController {

    @Autowired
    private DeviceService deviceService;

    @GetMapping(value = "/list/{userId}")
    @ResponseBody
    public ResponseVO<List<Device>> GetDeviceList(@PathVariable(value = "userId") String userId) {
        try {
            List<Device> list = deviceService.findDeviceByUserId(userId);
            return Result.success(list);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Result.error("操作失败", 500);
    }

    @PostMapping(value = "/add")
    @ResponseBody
    public ResponseVO<Device> AddDevice(@RequestBody Device device) {
        try {
            String openId = device.getOpenId();
            String mac = device.getMac();
            Device oldDevice = deviceService.getDevice(mac, openId);
            if (oldDevice != null) {
                return Result.success(oldDevice);
            }
            Device result = deviceService.saveDevice(device);
            return Result.success(result);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Result.error("操作失败", 500);
    }

    @PostMapping(value = "/delete/{userId}/{deviceId}")
    @ResponseBody
    public ResponseVO<Device>  DeleteDevice(@PathVariable(value = "userId") String userId, @PathVariable(value = "deviceId") long deviceId) {
        try {
            Device result = deviceService.deleteDevice(userId, deviceId);
            return Result.success(result);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Result.error("操作失败", 500);
    }

    @PostMapping(value = "/{deviceId}/update")
    @ResponseBody
    public ResponseVO<Device> UpdateDevice(@PathVariable(value = "deviceId") long deviceId, @RequestBody Device device) {
        // 仅支持修改名称
        try {
            long timeNow = System.currentTimeMillis();
            Device result = deviceService.findDeviceByDeviceId(deviceId);
            result.setName(device.getName());
            result.setUpdateTime(timeNow);
            deviceService.saveDevice(result);
            return Result.success(result);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Result.error("操作失败", 500);
    }

    @GetMapping(value = "/{deviceId}/base/list")
    @ResponseBody
    public ResponseVO<List<MappingResponseDTO>> GetBaseMapping(@PathVariable(value = "deviceId") long deviceId) {
        try {

            List<DeviceMapping> mappingList = deviceService.getDeviceMappingList(deviceId);
            if (mappingList.size() > 0) {
                List<BaseDevice> baseList = deviceService.getBaseDeviceList();
                Map<Long, BaseDevice> baseMap = new HashMap<>();
                baseList.forEach(baseDevice -> baseMap.put(baseDevice.getId(), baseDevice));
                List<Long> baseServiceIdList = mappingList.stream()
                        .map(DeviceMapping::getBaseId)
                        .distinct()
                        .collect(Collectors.toList()); // 自动去重
                Map<Long, List<BaseDeviceButton>> baseDeviceButtonMap = deviceService.mGetBaseDeviceButtonList(baseServiceIdList);
                List<MappingResponseDTO> mappingResponseDTOS = new ArrayList<>();

                for (int i = 0; i < mappingList.size(); i++) {
                    MappingResponseDTO mappingResponseDTO = new MappingResponseDTO();
                    DeviceMapping mapping =  mappingList.get(i);
                    BaseDevice base = baseMap.get(mapping.getBaseId());
                    mappingResponseDTO.setDeviceId(mapping.getDeviceId());
                    mappingResponseDTO.setBaseDeviceId(mapping.getBaseId());
                    mappingResponseDTO.setBaseDeviceName(base.getName());
                    mappingResponseDTO.setMappingId(mapping.getId());
                    mappingResponseDTO.setUrl(base.getUrl());
                    mappingResponseDTO.setButtons(baseDeviceButtonMap.get(mapping.getBaseId()));
                    mappingResponseDTOS.add(mappingResponseDTO);
                }
                return Result.success(mappingResponseDTOS);
            }

            return Result.success(null);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Result.error("操作失败", 500);
    }

    @GetMapping(value = "/{deviceId}/toy/list")
    @ResponseBody
    public ResponseVO<List<ToyResponseDTO>> GetToyMapping(@PathVariable(value = "deviceId") long deviceId) {
        try {
            List<DeviceMapping> mappingList = deviceService.getDeviceMappingList(deviceId);
            Map<Long, DeviceMapping> deviceMappingMap = new HashMap<>();
            mappingList.forEach(deviceMapping -> deviceMappingMap.put(deviceMapping.getBaseId(), deviceMapping));
            List<BaseDevice> baseList = deviceService.getBaseDeviceList();
            List<Long> baseServiceIdList = baseList.stream()
                    .map(BaseDevice::getId)
                    .distinct()
                    .collect(Collectors.toList()); // 自动去重
            Map<Long, List<BaseDeviceButton>> baseDeviceButtonMap = deviceService.mGetBaseDeviceButtonList(baseServiceIdList);
            List<ToyResponseDTO> toyResponseDTOs = new ArrayList<>();

            for (int i = 0; i < baseList.size(); i++) {
                BaseDevice baseDevice = baseList.get(i);
                ToyResponseDTO toyResponseDTO = new ToyResponseDTO();
                DeviceMapping mapping = deviceMappingMap.get(baseDevice.getId());

                toyResponseDTO.setDeviceId(deviceId);
                toyResponseDTO.setBaseDeviceId(baseDevice.getId());
                toyResponseDTO.setBaseDeviceName(baseDevice.getName());
                toyResponseDTO.setUrl(baseDevice.getUrl());
                if (mapping != null) {
                    toyResponseDTO.setEnable(true);
                    toyResponseDTO.setMappingId(mapping.getId());
                }
                toyResponseDTO.setButtons(baseDeviceButtonMap.get(baseDevice.getId()));
                toyResponseDTOs.add(toyResponseDTO);
            }
            return Result.success(toyResponseDTOs);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Result.error("操作失败", 500);
    }

    @PostMapping(value = "/{deviceId}/base/add")
    @ResponseBody
    public ResponseVO<DeviceMapping> AddBaseMapping(@PathVariable(value = "deviceId") long deviceId, @RequestBody DeviceMapping deviceMapping) {
        try {
            DeviceMapping oldMapping = deviceService.getDeviceMapping(deviceId, deviceMapping.getBaseId());
            DeviceMapping result;
            if (oldMapping != null) {
                oldMapping.setIsDelete(0);
                result = deviceService.saveDeviceMapping(oldMapping);
            } else {
                deviceMapping.setDeviceId(deviceId);
                result = deviceService.saveDeviceMapping(deviceMapping);
            }
            return Result.success(result);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Result.error("操作失败", 500);
    }

    @PostMapping(value = "/{deviceId}/base/{base_id}/delete")
    @ResponseBody
    public ResponseVO<DeviceMapping> DeleteBaseMappingV2(@PathVariable(value = "deviceId") long deviceId, @PathVariable(value = "base_id") long baseId) {
        try {
            DeviceMapping deviceMapping = deviceService.getDeviceMapping(deviceId, baseId);
            deviceMapping.setIsDelete(1);
            DeviceMapping result = deviceService.saveDeviceMapping(deviceMapping);
            return Result.success(result);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Result.error("操作失败", 500);
    }

    @PostMapping(value = "/{deviceId}/base/delete/{mappingId}")
    @ResponseBody
    public ResponseVO<DeviceMapping> DeleteBaseMapping(@PathVariable(value = "deviceId") long deviceId, @PathVariable(value = "mappingId") long mappingId) {
        try {
            DeviceMapping result = deviceService.deleteDeviceMapping(deviceId, mappingId);
            return Result.success(result);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Result.error("操作失败", 500);
    }

    @PostMapping(value = "/{deviceId}/base/{baseDeviceId}/click/{buttonId}")
    @ResponseBody
    public ResponseVO<String> ClickDeviceButton(@PathVariable(value = "deviceId") long deviceId,@PathVariable(value = "baseDeviceId") long baseDeviceId,
                                                @PathVariable(value = "buttonId") long buttonId, @RequestParam(value = "clickCount") long clickCount) {
        try {
            deviceService.clickDeviceButton(deviceId, baseDeviceId, buttonId, clickCount);
            return Result.success("");
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Result.error("操作失败", 500);
    }

}
