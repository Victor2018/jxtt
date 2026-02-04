package cn.tfb.msshop.ttlibrary.util.points.entity;

import cn.tfb.msshop.ttlibrary.entity.GiftInfo;
import cn.tfb.msshop.ttlibrary.util.points.GsonUtils;

/**
 * @author AJY
 * @date 2019/9/30
 * @description
 */
public class PGiftReceiveDataBean<T> extends BaseSensorsDataBean<T> {
    public int Action_Kind;

    public String Gift_Info;

    public PGiftReceiveDataBean(int Action_Kind, GiftInfo info,T t) {
        super("Headline_SquareGift_Get");
        this.Action_Kind = Action_Kind;
        PGiftInfo PGInfo = new PGiftInfo();
        PGInfo.setGiftInfo(info);
        Gift_Info = GsonUtils.gson().toJson(PGInfo);
        Detail_Info = t;
    }

    public static class PGiftReceiBean{
        public int Get_Result;// 1领取成功    2领取失败

        public PGiftReceiBean(int get_Result) {
            Get_Result = get_Result;
        }
    }
}
