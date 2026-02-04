package cn.tfb.msshop.ttlibrary.util.points;

/**
 * @author AJY
 * @date 2019/9/16
 * @description
 */
public class PointConstant {

    /**
     * 家乡
     */
   public interface HomeTownPage{
        String PAGE = "00";                                                         //家乡页编号
        String CLIKC_HOME_TOWN_USER = "hometownuser";                               //点击家乡人
        String CLICK_SAME_TOWN_VIDEO = "sametown";                                  //点击同镇视频
        String CLICK_SAME_AREA_VIDEO = "sameuptown";                                //点击同区（镇）视频
        String CLICK_OTHER_VIDEO = "playvideo";                                    //点击其他视频
        String CLICK_SEARCH = "search";                                             //点击搜索
        String CLICK_ME_INFO = "userhead";                                          //点击我的信息
        String CLICK_SQUARE = "square";                                             //点击广场
        String CLICK_VIDEO_RELEASE = "videorelease";                                //点击发布视频
    }


    /**
     *
     * 家乡人
     */
    public interface MyHomeTownPeoplePage{
        String PAGE = "01";
        String PULL_DOWN = "downpush";                                              //下拉
        String ADD_USER = "addhometownuser";
        String CLICK_FAMOUS_USER = "hometownfamous";
        String CLICK_NEW_MESSAGE = "news";
        String CLICK_MORE = "moreattend";
        String CLICK_USER = "attenduser";
    }

    /**
     * 添加家乡人
     */
    public interface AddHomeTownUserPage{
        String PAGE = "03";
        String CLICK_Contacts = "invitelist";
        String CLICK_WECHAT = "invitewechat";
        String CLICK_QQ = "inviteQQ";
    }

    /**
     * 搜索视频
     */
    public interface SearchVideoPage{
        String PAGE = "04";
        String CLICK_MORE_TOPIC = "moretopic";
        String CLICK_TOPIC = "clicktopic";
        String CLICK_VIDEO = "playvideo";
        String CLICK_SEARCH = "search";
        String CLICK_HOT = "recommend";
    }

    /**
     * 话题列表
     */
    public interface TopicListPage{
        String PAGE = "05";
        String SLIDE = "slide";
        String CLICK_VIDEO = "playvideo";
        String SLIDE_TO_DETAIL = "slidetodetail";
    }

    /**
     * 话题详情
     */
    public interface TopicDetailPage{
        String PAGE = "06";
        String CLICK_SHARE = "share";
        String CLICK_VIDEO = "playvideo";
    }

    /**
     * 搜索结果页
     */
    public interface SearchResultPage{
        String PAGE = "07";
        String CLICK_TAB_ONE = "tabone";
        String CLICK_TAB_TWO = "tabtwo";
        String CLICK_TAB_THREE = "tabthree";
        String CLICK_TAB_FOUR = "tabfour";
        String CLICK_USER_PIC = "userheadclick";
        String CLICK_ATTENTION = "followornot";
        String CLICK_MORE_USER = "clicktopic";
        String CLICK_TOPIC = "moretopic";
        String CLICK_MORE_TOPIC = "moretopic";
        String CLICK_VIDEO = "playvideo";
        String CLICK_MORE_VIDEO = "morevideo";
    }

    /**
     * 我的个人主页
     */
    public interface MeInfoPage{
        String PAGE = "08";
        String CLICK_BG = "changebg";
        String CLICK_HOME_NUM = "hometownno";
        String CLICK_LEVEL_UP = "wantupgrade";
        String CLICK_RECODE_HOME_VOICE = "myhometownaccent";
        String CLICK_HOEM_USER_NUM = "attenduser";
        String CLICK_MY_FOLLOW = "myfollow";
        String CLICK_MY_FANS = "myfans";
        String CLICK_LEFT_RECODE_HOME_VOICE = "setaccentsign";
        String CLICK_LEFT_SET_ADDRESS = "sethometown";
        String CLICK_LEFT_BG = "setbg";
        String CLICK_PRIVACY_SET = "setprivacy";
        String CLICK_SQUARE_ANIM_SET = "setplanevoice";
        String CLICK_GIVE_GIFT = "sentgift";
        String CLICK_VIDEO = "playvideo";
    }

    /**
     * 设置家乡地址页
     */
    public interface SetHomeTownAddressPage{
        String PAGE = "09";
        String CLICK_SET = "sethometown";
    }

    /**
     * 我的等级页
     */
    public interface MyLevelPage{
        String PAGE = "10";
        String CLICK_SHARE = "share";
    }

    /**
     * 我的关注页
     */
    public interface MyAttentionPage{
        String PAGE = "11";
        String CLICK_UNATTENTION = "followornot";
        String CLICK_USER = "clickmyfollow";
    }


    public interface MyFansPage{
        String PAGE = "12";
        String CLICK_ATTENTION = "followornot";
        String CLICK_USER = "clickmyfans";
    }

    /**
     * 申请家乡号页
     */
    public interface registHomeNumPage{
        String PAGE = "13";
        String CLICK_RE_GET = "reshake";
        String CLICK_REGIST = "registerhometownno";
    }

    /**
     * 他人主页
     */
    public interface otherUserPage{
        String PAGE = "14";
        String CHAT = "letschat";
        String ADD_fRIEND = "addfriend";
        String CLICK_FOLLOW = "followornot";
        String CLICK_VIDEO = "playvideo";
    }

    /**
     * 广场页
     */
    public interface SquarePage{
        String PAGE = "15";
        String SHARE = "share";
        String CLICK_SHAKE = "clickshake";
        String CLICK_GIVE_GIFT = "sentgiftbysky";
        String SHAKE_PHONE = "shakephone";
        String REFRESH = "refreshmap";
        String CLICK_USER_PIC = "clickmanhead";
        String CLICK_GIFT = "clickgift";
        String CLICK_GROUP_GIFT = "clickgroupgift";
        String CLICK_MORE_USER = "clickmoreuser";
        String CLICK_RIGHT_LIST_USER = "moreuserlistclick";
        String CLICK_DIALOG_USER_PIC = "hp-clickmanhead";
        String CLICK_DIALOG_CHAT = "hp-letschat";
        String CLICK_DIALOG_ADD_FIREND = "hp-addfriend";
        String CLICK_DIALOG_FOLLOW = "hp-followornot";
        String CLICK_DIALOG_VIDEO = "playvideo";
    }

    /**
     * 播放页
     */
    public interface TTPlayViedeoPage{
        public String PAGE = "16";
        String CLICK_LEFT_TOP_ADV = "tobecaptain";
        String CLICK_PAUSE_PLAY = "suspend";
        String CLICK_LIKE = "likeit";
        String CLICK_COMMENT = "comment";
        String CLICK_SHARE = "share";
        String CLICK_SHOP_ADV = "goodstitleclick";
        String CLICK_SHOP_LAYOUT = "goodsdivclick";
        String CLICK_USER_PIC = "clickmanhead";
        String CLICK_FOLLOW = "followornot";
        String CLICK_ADDRESS = "hometownclick";
        String CLICK_TOPIC = "topicclick";
        String CLICK_VOICE_COMMENT = "commentaccent";
        String CLICK_COMMENT_PIC = "clist-clickmanhead";
        String CLICK_COMMENT_LICK = "clist-likeit";
        String COMMENT = "clist-sentcomment";
        String REPLY = "clist-reply";
    }
}
