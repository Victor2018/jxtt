package cn.tfb.msshop.ttlibrary;

/**
 * @author AJY
 * @date 2019/11/20
 * @description  是否绑定手机回调
 */
public interface TTBindPhoneStatusListener {
    /**
     * 是否绑定手机
     * @param isBind  true 已绑定  false 未绑定
     */
    void onResult(boolean isBind);
}
