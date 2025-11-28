package com.example.remote.entity;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "callback")
public class Callback implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "openid", nullable = false)
    private String openid;

    @Column(name = "suggest", length = 1000)
    private String suggest;

    @Column(name = "images", length = 1000)
    private String images;

    @Column(name = "contact_info", length = 255)
    private String contactInfo;

    @Column(name = "create_time")
    private Long createTime;

    // 无参构造函数
    public Callback() {
    }

    // 带参构造函数
    public Callback(String openid, String suggest, String images, String contactInfo, Long createTime) {
        this.openid = openid;
        this.suggest = suggest;
        this.images = images;
        this.contactInfo = contactInfo;
        this.createTime = createTime;
    }

    // Getters 和 Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public String getImages() {
        return images;
    }

    public void setImages(String images) {
        this.images = images;
    }

    public String getContactInfo() {
        return contactInfo;
    }

    public void setContactInfo(String contactInfo) {
        this.contactInfo = contactInfo;
    }

    public Long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Long createTime) {
        this.createTime = createTime;
    }
}