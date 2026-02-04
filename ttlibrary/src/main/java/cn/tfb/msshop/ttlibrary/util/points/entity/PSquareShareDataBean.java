package cn.tfb.msshop.ttlibrary.util.points.entity;

/**
 * @author AJY
 * @date 2019/9/30
 * @description
 */
public class PSquareShareDataBean extends BaseSensorsDataBean<String>{
    public int Share_Target;//1：分享到朋友圈  2：分享给微信好友  3：分享给QQ好友  4：保存图片


    public PSquareShareDataBean(int share_Target) {
        super("Headline_SquarePage_Share");
        this.Share_Target = share_Target;
    }
}
