package com.example.remote.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "device_mapping")
public class DeviceMapping {
    @Id
    @GeneratedValue
    @Column(name="id")
    private long id;

    @Column(name="device_id")
    private long deviceId;

    @Column(name="base_id")
    private long baseId;

    @Column(name="create_time")
    private long createTime;

    @Column(name="update_time")
    private long updateTime;

    @Column(name="is_delete")
    private int isDelete;

    public DeviceMapping() {
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(long deviceId) {
        this.deviceId = deviceId;
    }

    public long getBaseId() {
        return baseId;
    }

    public void setBaseId(long baseId) {
        this.baseId = baseId;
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
}

//CREATE TABLE `device_mapping` (
//  `id` bigint NOT NULL COMMENT 'id',
//  `device_id` bigint NOT NULL COMMENT '设备id',
//  `base_id` bigint NOT NULL COMMENT 'base id',
//  `create_time` bigint DEFAULT NULL COMMENT '创建时间',
//  `update_time` bigint DEFAULT NULL COMMENT '更新时间',
//  `is_delete` int DEFAULT NULL,
//  PRIMARY KEY (`id`),
//  KEY `idx_open_id` (`device_id`)
//);
//
