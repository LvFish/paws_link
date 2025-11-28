package com.example.remote.entity;

public class ButtonExtend {
    private long cmdType;
    private ButtonExtendData data;

    public ButtonExtend() {
    }

    public long getCmdType() {
        return cmdType;
    }

    public void setCmdType(long cmdType) {
        this.cmdType = cmdType;
    }

    public ButtonExtendData getData() {
        return data;
    }

    public void setData(ButtonExtendData data) {
        this.data = data;
    }
}
