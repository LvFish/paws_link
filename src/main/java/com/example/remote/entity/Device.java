package com.example.remote.entity;


import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "device")
public class Device implements Serializable {

    @Id
    @GeneratedValue
    @Column(name="device_id")
    private long deviceId;

    @Column(name="name")
    private String name;

    @Column(name="url")
    private String url;

    @Column(name="mac")
    private String mac;

    @Column(name="open_id")
    private String openId;

    @Column(name="status")
    private long status;

    @Column(name="create_time")
    private long createTime;

    @Column(name="update_time")
    private long updateTime;

    @Column(name="is_delete")
    private int isDelete;

    @Column(name="version")
    private String version;

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public long getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(long deviceId) {
        this.deviceId = deviceId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getMac() {
        return mac;
    }

    public void setMac(String mac) {
        this.mac = mac;
    }

    public String getOpenId() {
        return openId;
    }

    public void setOpenId(String openId) {
        this.openId = openId;
    }

    public long getStatus() {
        return status;
    }

    public void setStatus(long status) {
        this.status = status;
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

    public Device() {
    }
}

/**
 * CREATE TABLE `device` (
 *   `device_id` bigint NOT NULL COMMENT '设备id',
 *   `name` varchar(255) DEFAULT NULL COMMENT '设备名称',
 *   `url` varchar(255) DEFAULT NULL COMMENT '设备图片',
 *   `mac` varchar(255) DEFAULT NULL COMMENT 'mac地址',
 *   `open_id` varchar(255) NOT NULL DEFAULT '' COMMENT 'open_id',
 *   `status` bigint DEFAULT 0 COMMENT  '设备状态',
 *   `create_time` bigint DEFAULT NULL COMMENT '创建时间',
 *   `update_time` bigint DEFAULT NULL COMMENT '更新时间',
 *   `is_delete` int DEFAULT NULL,
 *   PRIMARY KEY (`device_id`),
 *   KEY `idx_open_id` (`open_id`)
 * );
 */
