package cn.tfb.msshop.ttlibrary.net.entity;

/**
 * @author AJY
 * @date 2019/8/30
 * @description
 */
public class BaseEntity<T> {
    boolean success;

    String resultCode;

    String resultMessage;

    T result;

    public boolean getSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getResultCode() {
        return resultCode;
    }

    public void setResultCode(String resultCode) {
        this.resultCode = resultCode;
    }

    public String getResultMessage() {
        return resultMessage;
    }

    public void setResultMessage(String resultMessage) {
        this.resultMessage = resultMessage;
    }

    public T getResult() {
        return result;
    }

    public void setResult(T result) {
        this.result = result;
    }

    @Override
    public String toString() {
        return "JavaRequestEntity{" +
                "success='" + success + '\'' +
                ", resultCode='" + resultCode + '\'' +
                ", resultMessage='" + resultMessage + '\'' +
                ", result=" + result +
                '}';
    }
}
