package com.example.remote.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "update_record")
public class UpdateRecord {
    @Id
    @GeneratedValue
    @Column(name="record_id")
    private long record_id;

    @Column(name="mac")
    private String mac;

    @Column(name="create_time")
    private long createTime;

    public long getRecord_id() {
        return record_id;
    }

    public void setRecord_id(long record_id) {
        this.record_id = record_id;
    }

    public String getMac() {
        return mac;
    }

    public void setMac(String mac) {
        this.mac = mac;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public UpdateRecord() {
    }
}
