package com.mvp.base.bean;

/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (17/5/2)
 */
public class RequestEntity<T> {
    String retMsg;

    String retCode;

    T data;

    String smId;

    public String getSmId() {
        return smId;
    }

    public void setSmId(String smId) {
        this.smId = smId;
    }

    public String getRetMsg() {
        return retMsg;
    }

    public void setRetMsg(String retMsg) {
        this.retMsg = retMsg;
    }

    public String getRetCode() {
        return retCode;
    }

    public void setRetCode(String retCode) {
        this.retCode = retCode;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    @Override
    public String toString() {
        return "RequestEntity{" +
                "retMsg='" + retMsg + '\'' +
                ", retCode='" + retCode + '\'' +
                ", data=" + data +
                '}';
    }
}
