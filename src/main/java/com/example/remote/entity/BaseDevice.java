package com.example.remote.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "base_device")
public class BaseDevice {
    @Id
    @GeneratedValue
    @Column(name="id")
    private long id;

    @Column(name="name")
    private String name;

    @Column(name="type")
    private int type;

    @Column(name = "url")
    private String url;

    @Column(name="create_time")
    private long createTime;

    @Column(name="update_time")
    private long updateTime;

    @Column(name="is_delete")
    private int isDelete;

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

    public int getIsDelete() {
        return isDelete;
    }

    public void setIsDelete(int isDelete) {
        this.isDelete = isDelete;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public BaseDevice() {
    }
}

//CREATE TABLE `base_device` (
//  `id` bigint NOT NULL COMMENT '设备扩展项id',
//  `name` varchar(255) DEFAULT NULL,
//  `type` int DEFAULT NULL,
//  `create_time` bigint DEFAULT NULL,
//  `update_time` bigint DEFAULT NULL,
//  `is_delete` int DEFAULT NULL,
//  PRIMARY KEY (`id`)
//);