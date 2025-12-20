package com.example.remote.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "ota_info")
public class OtaInfo {
    @Id
    @GeneratedValue
    @Column(name = "id")
    private int id;

    @Column(name = "url")
    private String url;

    @Column(name = "version")
    private String version;

    @Column(name = "is_delete")
    private long isDelete;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public long getIsDelete() {
        return isDelete;
    }

    public void setIsDelete(long isDelete) {
        this.isDelete = isDelete;
    }

    public OtaInfo() {
    }
}