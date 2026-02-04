package cn.tfb.msshop.ttlibrary.util;

/**
 * Created by victor on 2017/9/26.
 */

public class Constant {

    public static final String MA_DATA                           = "madata";
    public static final String IS_HOMWTOWN_ARROW_DOWN_SHOW_KEY   = "IS_HOMWTOWN_ARROW_DOWN_SHOW_KEY";
    public static final String SP_MAP_STYLE_FILE_MD5_KEY = "SP_MAP_STYLE_FILE_MD5_KEY";
    public static final String INTENT_DATA_KEY                  = "INTENT_DATA_KEY";
    public static final String INTENT_TYPE_KEY                  = "INTENT_TYPE_KEY";
    public static final String INTENT_ACTION_KEY                  = "INTENT_ACTION_KEY";
    public static final String GIFT_TYPE_KEY                  = "GIFT_TYPE_KEY";
    public static final String GIFT_ID_KEY                  = "GIFT_ID_KEY";
    public static final String GIFT_URL_KEY                  = "GIFT_URL_KEY";
    public static final String AIRDROP_DATA_KEY                  = "AIRDROP_DATA_KEY";
    public static final String AIRDROP_GIFT_DATA_KEY                  = "AIRDROP_GIFT_DATA_KEY";
    public static final String SQUARE_MAP_MODE_KEY                  = "SQUARE_MAP_MODE_KEY";

    public static final String SHOW_NEW_USER_GIFT_NO_LOGIN_KEY = "SHOW_NEW_USER_GIFT_NO_LOGIN_KEY";//用户首次进入未登录
    public static final String SHOW_NEW_USER_GIFT_COMPLETE_KEY = "SHOW_NEW_USER_GIFT_COMPLETE_KEY";//用户首次进入已完善资料

    public static final String SQUARE_NEW_YEAR_STYLE_KEY = "SQUARE_NEW_YEAR_STYLE_KEY";//广场新年样式
    public static final String SQUARE_FLY_NEW_YEAR_STYLE_KEY = "SQUARE_FLY_NEW_YEAR_STYLE_KEY";//广场飞机新年样式

    public static final String REMAING_VOTES_FORMAT                  = "我有%s票";
    public static final String GET_VOTES_FORMAT                  = "获得%s票";
    public static final String GET_VOTES_REMAIN_FORMAT                  = "(%d/%d)";
    public static final String HOMETOWN_COUNT_FORMAT                  = "家乡人：%d";

    public static class Action {
        public static final int SEND_CHECK_BLACK_REQUEST                  = 0x6001;
        public static final int SAVE_STYLE_DATA_REQUEST                   = 0x6002;
        public static final int CLOSE_MYPAGE_MENU                         = 0x6003;
        public static final int REFRESH_FOLLOW_STATUS                     = 0x6004;
        public static final int AIRDROP_GIFT_SUCCESS                      = 0x6005;//礼包发送成功
        public static final int MODIFY_AVATAR_SUCCESS                     = 0x6006;
        public static final int DISMISS_SQUARE_USER_DLG                   = 0x6007;
        public static final int LOGIN_SUCCESS                             = 0x6008;
        public static final int EXIT_LOGIN                                = 0x6009;
        public static final int REFRESH_SQUARE_CHANNEL_SHOP               = 0x6010;//刷新广场渠道店点亮/置灰
    }

    public static class SquareConfig {
        public static final String SQUARE_GIFT_PLAIN_SWITCH = "squareGiftPlainSwitch";//广场礼包飞机开关:1 开：0:关闭
        public static final String SQUARE_GIFT_RECV_RECORD_SWITCH = "squareGiftRecvRecordSwitch";//广场礼包领取记录开关:1 开：0:关闭
        public static final String SQUARE_GIFT_TOTAL_ONLINE_SWITCH = "squareGiftTotalOnlineSwitch";//广场礼包在线人数开关:1 开：0:关闭
        public static final String SQUARE_GIFT_PLAIN_PLAY_INTERVAL = "squareGiiftPlainPlayInterval";//广场飞机动画间的间隔（秒）
        public static final String SQUARE_GIFT_PLAIN_QUERY_INTERVAL = "squareGiiftPlainQueryInterval";//广场飞机两次请求间的最小间隔时间（秒）
        public static final String SQUARE_GIFT_RECV_RECORD_QUERY_INTERVAL = "squareGiiftRecvRecordQueryInterval";//广场跑马灯两次请求间的最小隔时间（秒）
        public static final String SQUARE_GIFT_TOTAL_ONLINE_QUERY_INTERVAL = "squareGiiftTotalOnlineQueryInterval";//广场总人数两次请求间的最小隔时间（秒）
        public static final String SQUARE_GIFT_GIFT_DISPLAY_SIZE = "squareGiftGiftDisplaySize";//广场显示的礼包数量
        public static final String SQUARE_GIFT_USER_DISPLAY_SIZE = "squareGiftUserDisplaySize";//广场显示的用户数量
        public static final String SQUARE_LESS_PERSON_SIZE = "lessPersonSize";//引导用户邀请好友触发条件配置,人数+礼包 < lessPersonSize  添加一个邀请兔子
        public static final String SQUARE_GIFT_SERVICE_SIZE = "squareGiftServiceSize";//(20,5）只有N个礼包和用户，显示M个服务,礼包和用户数 < 20 添加 5(rabittlist)
        public static final String SQUARE_GIFT_PLANE_PLAY_MAX_INTERVAL = "squareGiftPlanePlayMaxInterval";//广场飞机动画间的间隔最大（秒）
        public static final String SQUARE_GIFT_PLANE_PLAY_LEBEL_POSTFIX = "squareGiftPlainSloganSuffix";
    }

    public static class MarkerType {
        public static final int USER                        = 0;//用户
        public static final int ME                          = 1;//自己
        public static final int GIFT                        = 2;//礼包
        public static final int DISTRIBUTION_POINT          = 3;//分销网点
        public static final int SHOP                        = 4;//门店
        public static final int TOWN                        = 5;//镇
        public static final int SHOP_NEW                    = 6;//新开门店
        public static final int RABBIT                      = 7;//兔子
        public static final int COUNTY                      = 8;//县
        public static final int VILLAGE                     = 9;//村
        public static final int SEACH_USER                  = 10;//搜索用户
        public static final int INVITE_RABBIT               = 11;//邀请兔子
        public static final int MINE_DISTRIBUTION_POINT     = 12;//自己的分销网点
    }
}
