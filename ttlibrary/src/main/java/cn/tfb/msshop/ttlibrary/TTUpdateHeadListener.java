package cn.tfb.msshop.ttlibrary;

/**
 * @author Bill Xiang
 * @date 2019/9/23
 * @description  上传头像回调
 */
public interface TTUpdateHeadListener {

    /**
     * 回调
     * @param bool 操作是否成功
     * @param headUrl     图片地址
     * @param msg   预留说明
     */
    void onUpdateUserHeadResult(boolean bool, String headUrl, String msg);
}
