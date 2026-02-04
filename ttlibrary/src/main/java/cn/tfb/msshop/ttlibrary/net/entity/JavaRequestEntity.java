package cn.tfb.msshop.ttlibrary.net.entity;

/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (17/5/2)
 */
public class JavaRequestEntity<T> {

    String success;

    String resultCode;

    String resultMessage;

    T result;

    public String getSuccess() {
        return success;
    }

    public void setSuccess(String success) {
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
