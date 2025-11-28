package com.example.remote.entity;

public class ButtonMqtt {
    private long cmdType;

    private long sn;

    private ButtonMqttData data;

    public ButtonMqtt() {
    }

    public long getCmdType() {
        return cmdType;
    }

    public void setCmdType(long cmdType) {
        this.cmdType = cmdType;
    }

    public ButtonMqttData getData() {
        return data;
    }

    public void setData(ButtonMqttData data) {
        this.data = data;
    }

    public long getSn() {
        return sn;
    }

    public void setSn(long sn) {
        this.sn = sn;
    }
}
