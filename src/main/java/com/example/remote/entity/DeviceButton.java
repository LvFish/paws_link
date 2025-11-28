package com.example.remote.entity;

import lombok.Data;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "device_button")
public class DeviceButton implements Serializable {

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

    @Column(name="is_delete")
    private int isDelete;

    @Column(name="device_id")
    private long deviceId;

    @Column(name="extend")
    private String extend;

    public String getExtend() {
        return extend;
    }

    public void setExtend(String extend) {
        this.extend = extend;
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

    public int getIsDelete() {
        return isDelete;
    }

    public void setIsDelete(int isDelete) {
        this.isDelete = isDelete;
    }

    public long getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(long deviceId) {
        this.deviceId = deviceId;
    }
}

/**
 * CREATE TABLE `device_button` (
 *   `id` bigint NOT NULL COMMENT '设备扩展项id',
 *   `name` varchar(255) DEFAULT NULL,
 *   `type` int DEFAULT NULL,
 *   `create_time` bigint DEFAULT NULL,
 *   `update_time` bigint DEFAULT NULL,
 *   `device_id` bigint NOT NULL,
 *   `extend` text,
 *   PRIMARY KEY (`id`),
 *   KEY `idx_device_id` (`device_id`)
 * ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
 */
