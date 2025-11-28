package com.example.remote.entity;

import java.util.Map;

public class ResponseMqtt {
    private long cmdType;

    private long sn;

    private Map<String, Object> data;

    public ResponseMqtt() {
    }

    public long getCmdType() {
        return cmdType;
    }

    public void setCmdType(long cmdType) {
        this.cmdType = cmdType;
    }

    public Map<String, Object> getData() {
        return data;
    }

    public void setData(Map<String, Object> data) {
        this.data = data;
    }

    public long getSn() {
        return sn;
    }

    public void setSn(long sn) {
        this.sn = sn;
    }
}
