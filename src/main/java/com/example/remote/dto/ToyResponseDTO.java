package com.example.remote.dto;

import com.example.remote.entity.BaseDeviceButton;

import java.util.List;

public class ToyResponseDTO {
    private long deviceId;
    private String openId;
    private long mappingId;
    private long baseDeviceId;
    private String baseDeviceName;
    private String url;
    private List<BaseDeviceButton> buttons;
    private boolean enable;

    public ToyResponseDTO() {
    }

    public long getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(long deviceId) {
        this.deviceId = deviceId;
    }

    public String getOpenId() {
        return openId;
    }

    public void setOpenId(String openId) {
        this.openId = openId;
    }

    public long getMappingId() {
        return mappingId;
    }

    public void setMappingId(long mappingId) {
        this.mappingId = mappingId;
    }

    public long getBaseDeviceId() {
        return baseDeviceId;
    }

    public void setBaseDeviceId(long baseDeviceId) {
        this.baseDeviceId = baseDeviceId;
    }

    public String getBaseDeviceName() {
        return baseDeviceName;
    }

    public void setBaseDeviceName(String baseDeviceName) {
        this.baseDeviceName = baseDeviceName;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public List<BaseDeviceButton> getButtons() {
        return buttons;
    }

    public void setButtons(List<BaseDeviceButton> buttons) {
        this.buttons = buttons;
    }

    public boolean isEnable() {
        return enable;
    }

    public void setEnable(boolean enable) {
        this.enable = enable;
    }
}
