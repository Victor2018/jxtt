package cn.tfb.msshop.ttlibrary;

/**
 * @author AJY
 * @date 2019/8/29
 * @description  IM回调
 */
public interface TTIMListener {

    /**
     * 回调
     * @param bool 操作是否成功  比如  是否好友、加好友成功/失败
     * @param i     结果标识 如： 查询是否为好友时，可能有多种状态  好友、非好友、同体系非好友，不同状态不同标识
     *              添加好友时，返回  0为成功   1失败   2添加好友次数已用完  4已申请（待审核状态）
     * @param msg   预留说明
     */
    void onImResult(boolean bool,int i,String msg);
}
