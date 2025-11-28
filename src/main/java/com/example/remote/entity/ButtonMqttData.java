package com.example.remote.entity;

import java.util.List;

public class ButtonMqttData {
    private String signalName;
    private long loopNumber;
    private long addRess;
    private List<Long> codeData;

    public ButtonMqttData() {
    }

    public String getSignalName() {
        return signalName;
    }

    public void setSignalName(String signalName) {
        this.signalName = signalName;
    }

    public long getLoopNumber() {
        return loopNumber;
    }

    public void setLoopNumber(long loopNumber) {
        this.loopNumber = loopNumber;
    }

    public long getAddRess() {
        return addRess;
    }

    public void setAddRess(long addRess) {
        this.addRess = addRess;
    }

    public List<Long> getCodeData() {
        return codeData;
    }

    public void setCodeData(List<Long> codeData) {
        this.codeData = codeData;
    }
}
