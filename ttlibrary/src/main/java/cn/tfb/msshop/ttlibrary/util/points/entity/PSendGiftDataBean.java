package cn.tfb.msshop.ttlibrary.util.points.entity;


/**
 * @author AJY
 * @date 2019/9/30
 * @description
 */
public class PSendGiftDataBean extends BaseSensorsDataBean<String> {
    public PGiftInfo Gift_Info;

    public PSendGiftDataBean(PGiftInfo info) {
        super("Headline_DropGift_Set");
        this.Gift_Info = info;
    }
}
