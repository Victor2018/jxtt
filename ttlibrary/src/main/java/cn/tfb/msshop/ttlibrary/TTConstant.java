package cn.tfb.msshop.ttlibrary;

import java.io.Serializable;

import cn.tfb.msshop.ttlibrary.util.WebConfig;
import cn.tfb.msshop.ttlibrary.util.points.entity.PUserBean;

/**
 * @author AJY
 * @date 2019/7/15
 * @description
 */
public class TTConstant {
    public static final String USER_ACCOUNT_CHANGE = "check.back.list.action";
    public static final String UPDATE_HOME_TOWN = "update.get.home.town.action";
    public static final String USER_IS_STATION = "user.is.station.action";
    public static final String REFRESH_DATA = "refresh.main.data";
    public static final String REFRESH_USER_DATA = "refresh.main.user.data";
    public static final String VIDEO_FROM_RECORD = "video_from_recode";    //视频来自录制
    public static final String VIDEO_FROM_IMG_LIST = "video_from_img_list";
    public static final String VIDEO_FROM_VIDEO_LIST = "video_from_video_list";
    public static final String VIDEO_FROM_SEND_GIFT = "video_from_send_gift";
    public static final String EDITER_VIDEO_TYPE = "video_edit_type";     //视频类型
    public static final float VIDEO_WATER_MARK_SIZE = 0.4F;
    public static final float VIDEO_WATER_MARK_X = 0.05F;
    public static final float VIDEO_WATER_MARK_Y = 0.03F;
    public static final int MIN_RECORD_TIME = 3 * 1000 + 100;
    public static final int MAX_RECORD_TIME = 30 * 1000 + 499;
    public static final int MAX_RECORD_GIFT_VIDEO_TIME = 15 * 1000 + 200;
    public static final int RECORD_VIDEO_BITRATE = 6400;
    public static final int RECORD_GIFT_VIDEO_BITRATE = 3200;
    public static final int SAVE_VIDEO_BITRATE = 3200;
    public static final int SAVE_VIDEO_MIN_BITRATE = 1500;
    public static final long MAX_RECORD_VOICE_TIME = 30;
    public static final long MAX_RECORD_VOICE_TIME_15 = 15;
    public static final String PORTRAIT_VIDEO = "tt_end_portrait.mp4";
    public static final String LANDSCAPE_VIDEO = "tt_end_landscape.mp4";
    public final static String ugcLicenceUrl = "https://license.vod2.myqcloud.com/license/v1/4fb9a60d86f24438ce10eaeea80cd717/TXUgcSDK.licence";
    public final static String ugcKey = "cc7938ac35047d3d0cd4e26d9cc194c3";

    public final static String POINT_SERVER_RELEASE_URL = "https://bigdata.diangoumall.com/dg/log/receiver/debug";      //埋点线上地址
    public final static String POINT_SERVER_DEBUG_URL = "http://192.168.11.167:9091/dg/log/receiver/debug";     //埋点测试地址

    public static final String BUY_VIP_URL = "http://agent.dg-mall.com/cvs-tfbpay-h5-agent/agent/agentindex.html";//购买代理商等级地址

    public final static String TT_TAKE_GOODS_PSP = "uniheadline/pages/cargoStrategy/index";//带货攻略

    public final static String TT_DIRECTORY_DEBUG = "http://192.168.11.101:88/#/main/area?zoneId=";   //地方特产名录 测试环境

    public final static String TT_DIRECTORY_RELEASE = "https://ml.diangoumall.com/directories-h5/#/main/area?zoneId=";//地方特产名录 正式环境

    public final static String TT_CHANNEL_SHOP_UPDATE_DEBUG = "https://mall-h5.dg-tom.com/mall-h5/channel-shop/apply?edit=true";//渠道点补充资料

    public final static String TT_CHANNEL_SHOP_UPDATE_RELEASE = "https://mall-h5.dg-mall.com/mall-h5/channel-shop/apply?edit=true";//渠道点补充资料

    public final static String TT_SWITCH_ARTICLE = "user/attach-goods";    //切换文章带货

    public final static String TT_CARD_URL = "user/card";   //智能名片

    public final static int AVATAR_SETTING_REQUEST_CODE = 0x6545;

    public static final int PAGE_SIZE = 20;

    public static String getTtDirectory(int proid,String townId){
        String url = TTConfig.netType.getType() > 2 ? TT_DIRECTORY_RELEASE:TT_DIRECTORY_DEBUG;
        url = url+ townId + "&provinceId=" + proid;
        if (TTConfig.hasLogin() && TTConfig.userAccount!=null){
            url = url+ "&userId="+TTConfig.getUserId()+"&userName="+TTConfig.userAccount.getUsername();
        }
        return url;
    }







    public enum VideoFrom implements Serializable {

        RECODE(0,"录制"),
        IMG_LIST(1,"图片合成"),
        VIDEO_LIST(2,"本地视频"),
        SEND_GIFT_RECODE(3,"送礼录制"),
        CLOUD_VIDEO(4,"视频库视频"),
        SEND_GIFT_VIDEO(5,"送礼选择本地视频"),
        SEND_GIFT_IMG(6,"送礼图片合成"),
        CLOUD_VIDEO_MARK(7,"去水印视频");

        int fromId;

        String explain;

        VideoFrom(int from,String explain){
            this.fromId = from;
            this.explain = explain;
        }

        public int getFromId() {
            return fromId;
        }

        public String getExplain() {
            return explain;
        }
    }

    public enum NetType{
        TEST(1,"http://192.168.11.171:8080"),//测试环境（深圳总裁办本地环境）
        DEV(0,"http://192.168.11.144:8080"),//开发环境
        TEST_NET(2,"http://119.145.8.174:8082"),//测试环境（外网测试环境）
        UAT(3,"https://uatjxmg.diangoumall.com"),//线上测试环境(预生产)
        RELEASE(4,"https://jxmg.diangoumall.com");//线上生产环境

        int type;
        String host;

        NetType(int type,String host){
            this.type = type;
            this.host = host;
        }

        public int getType() {
            return type;
        }

        public String getHost(){
            return host;
        }

        public boolean isRelease(){
            return type == RELEASE.type;
        }
    }
}
