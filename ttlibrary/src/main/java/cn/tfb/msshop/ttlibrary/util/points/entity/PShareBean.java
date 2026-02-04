package cn.tfb.msshop.ttlibrary.util.points.entity;

/**
 * @author AJY
 * @date 2019/9/26
 * @description
 */
public class PShareBean {
    public int Share_Target;//分享位置 1微信/2QQ/3朋友圈

    public PShareBean(int share_Target) {
        Share_Target = share_Target;
    }
}
