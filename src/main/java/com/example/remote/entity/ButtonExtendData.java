package com.example.remote.entity;

public class ButtonExtendData {
    private String signalName;
    private long loopNumber;
    private long addRess;
    private long[] codeData;

    public ButtonExtendData() {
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

    public long[] getCodeData() {
        return codeData;
    }

    public void setCodeData(long[] codeData) {
        this.codeData = codeData;
    }
}
