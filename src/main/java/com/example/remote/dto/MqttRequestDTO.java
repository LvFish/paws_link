package com.example.remote.dto;

import java.util.Map;

public class MqttRequestDTO {
    private long cmdType;
    private long sn;
    private Map<String, Object> data;

    public MqttRequestDTO() {
    }

    public long getCmdType() {
        return cmdType;
    }

    public void setCmdType(long cmdType) {
        this.cmdType = cmdType;
    }

    public long getSn() {
        return sn;
    }

    public void setSn(long sn) {
        this.sn = sn;
    }

    public Map<String, Object> getData() {
        return data;
    }

    public void setData(Map<String, Object> data) {
        this.data = data;
    }
}
