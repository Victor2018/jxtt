package cn.tfb.msshop.ttlibrary.net.encryanddecry;

public final class HmacAttributes {

    /**
     * 用户请求签名的时间戳.
     */
    public static final String X_HMAC_AUTH_DATE = "x-hmac-auth-date";
    
    /**
     * 用于请求签名的签名方法.默认为 HmacSHA256.
     */
    public static final String X_HMAC_AUTH_METHOD = "x-hmac-signature-method";

    /**
     * 接口版本号
     */
    public static final String X_HMAC_AUTH_VERSION = "version";

}
