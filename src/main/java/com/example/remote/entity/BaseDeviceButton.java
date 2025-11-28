package com.example.remote.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "base_device_button")
public class BaseDeviceButton {
    @Id
    @GeneratedValue
    @Column(name="id")
    private long id;

    @Column(name="name")
    private String name;

    @Column(name="type")
    private int type;

    @Column(name="create_time")
    private long createTime;

    @Column(name="update_time")
    private long updateTime;

    @Column(name="base_device_id")
    private long baseDeviceId;

    @Column(name="extend")
    private String extend;

    @Column(name="is_delete")
    private int isDelete;

    public BaseDeviceButton() {
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public long getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(long updateTime) {
        this.updateTime = updateTime;
    }

    public long getBaseDeviceId() {
        return baseDeviceId;
    }

    public void setBaseDeviceId(long baseDeviceId) {
        this.baseDeviceId = baseDeviceId;
    }

    public String getExtend() {
        return extend;
    }

    public void setExtend(String extend) {
        this.extend = extend;
    }

    public int getIsDelete() {
        return isDelete;
    }

    public void setIsDelete(int isDelete) {
        this.isDelete = isDelete;
    }
}

//
//CREATE TABLE `base_device_button` (
//  `id` bigint NOT NULL COMMENT '设备按钮id',
//  `name` varchar(255) DEFAULT NULL,
//  `type` int DEFAULT NULL,
//  `create_time` bigint DEFAULT NULL,
//  `update_time` bigint DEFAULT NULL,
//  `base_device_id` bigint NOT NULL,
//  `extend` text ,
//  `is_delete` int DEFAULT NULL,
//  PRIMARY KEY (`id`),
//  KEY `idx_base_device_id` (`base_device_id`)
//);
//