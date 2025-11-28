package com.example.remote.dto;

import java.util.List;

public class CallbackRequestDTO {
    
    private String openid;
    private String suggest;
    private List<String> images;
    private String contactInfo;

    // 无参构造函数
    public CallbackRequestDTO() {
    }

    // 带参构造函数
    public CallbackRequestDTO(String openid, String suggest, List<String> images, String contactInfo) {
        this.openid = openid;
        this.suggest = suggest;
        this.images = images;
        this.contactInfo = contactInfo;
    }

    // Getters 和 Setters
    public String getOpenid() {
        return openid;
    }

    public void setOpenid(String openid) {
        this.openid = openid;
    }

    public String getSuggest() {
        return suggest;
    }

    public void setSuggest(String suggest) {
        this.suggest = suggest;
    }

    public List<String> getImages() {
        return images;
    }

    public void setImages(List<String> images) {
        this.images = images;
    }

    public String getContactInfo() {
        return contactInfo;
    }

    public void setContactInfo(String contactInfo) {
        this.contactInfo = contactInfo;
    }
}