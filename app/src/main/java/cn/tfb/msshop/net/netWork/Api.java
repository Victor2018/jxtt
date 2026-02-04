package cn.tfb.msshop.net.netWork;

/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (17/5/2)
 */
public class Api {

    /**
     * 登录
     */
    public static final String LOGIN_URL = "user/login.do";

    /**
     * 短信登录发送验证码接口
     */
    public static final String GET_LOGIN_SMS_CODE_URL = "sms/login.do";

    /**
     * 短信登录接口
     */
    public static final String SMSLOGIN_URL = "user/smsLogin.do";

    /**
     * 退出登录
     */
    public static final String LOGOUT_URL = "user/logout.do";

    /**
     * 查询账户信息
     */
    public static final String FINDACCOUNTINFO_URL = "user/findAccountInfo.do";

    /**
     * 微信登陆
     */
    public static final String WECHAT_LOGIN_URL = "user/wxLogin.do";

    /**
     * 注册
     */
    public static final String REGISTER_URL = "user/register.do";

    /**
     * 2.12.2用户选择其他配送地址
     */
    public static final String DIAN_SHOP_GET_PROVINCE_URL = "mall-api/v1/mall/jd/jdarea/getProvince";

    /**
     * 2.12.1获取下级地址
     */
    public static final String DIAN_SHOP_GET_CODE_AREA_URL = "mall-api/v1/mall/jd/jdarea/getCodeArea";

    /**
     * V4.8.0 获取家乡地址
     */
    public static final String SET_HOMEADDRESS_URL = "mall-api/headline/home-address/add";
    /**
     * V4.8.0 获取家乡地址
     */
    public static final String QUERY_HOMEADDRESS_URL = "mall-api/headline/home-address/query";

    /**
     * V4.5.0 事件日志统计
     */
    public static final String STATISTICS_EVENT_URL = "mall-api/v4.8/mall/statistics/onEvent";

    /**
     * V4.8.0 商品详情页的停留时间
     */
    public static final String SET_DETAIL_TIME_URL = "mall-api/v1/mall/product/getDetailLog";

    /**
     * V4.8.0 分享商品
     */
    public static final String SET_SHARE_LOG_URL = "mall-api/v1/mall/product/getShareLog";

    /**
     * 附近头条视频列表(xjl)
     */
    public static final String GETNEARBYHEADLINEVIDEOLIST_URL = "dg-mall-news/headline/video/list";

    /**
     * 家乡头条视频列表(xjl)
     */
    public static final String GETHEADLINEVIDEOLIST_URL = "dg-mall-news/headline/video/list";

    /**
     * 我的头条视频(xjl)
     */
    public static final String GETMYSEARCHLIST_URL = "mall-api/headline/video/video-list";

    /**
     * 视频管理——发布视频(yjk)
     */
    public static final String VIDEO_PUBLISH_URL = "mall-api/headline/video/add";

    /**
     * 视频管理——判断是不是黑名单和是否设置了家乡地址(yjk)
     */
    public static final String CHECK_BLACKLIST_URL = "mall-api/headline/video/judge-blacklist";

    /**
     * 视频管理——视频点赞(yjk)
     */
    public static final String ADD_VIDEO_LIKE_URL = "mall-api/headline/video/video-like";

    /**
     * 腾讯云签名生成(wjq)
     */
    public static final String CREATESIGNATURE_URL = "mall-api/v1/mall/tc/create-signature";

    /**
     * 评论管理——评论列表(yjk)
     */
    public static final String VIDEO_COMMENT_LIST_URL = "mall-api/headline/comment/list";

    /**
     * 评论管理——添加评论(yjk)
     */
    public static final String ADD_VIDEO_COMMENT_URL = "mall-api/headline/comment/add";

    /**
     * 评论管理——评论点赞(yjk)
     */
    public static final String VIDEO_COMMENT_LIKE_URL = "mall-api/headline/comment/comment-like";

    /**
     * 视频管理——视频分享信息(yjk)
     */
    public static final String VIDEO_SHARE_INFO_URL = "mall-api/headline/video/share-info";

    /**
     * 视频——搜索提示(xjl)
     */
    public static final String GETCOMPLETIONSUGGEST_URL = "mall-search/v1/search/headline/getCompletionSuggest";

    /**
     * 视频——搜索头条(xjl)
     */
    public static final String GETSEARCHLIST_URL = "http://192.168.3.79:8080/dg-mall-news/headline/video/list";

    /**
     * 视频——删除(xjl)
     */
    public static final String VIDEO_DELETE_URL = "mall-api/headline/video/delete";

    /**
     * 音乐管理——音乐列表(yjk)
     */
    public static final String MUSIC_LIST_URL = "mall-api/headline/music/list";

    /**
     * 视频管理——分享后调用(yjk)
     */
    public static final String VIDEO_SHARE_URL = "mall-api/headline/video/video-share";

    /**
     * 视频管理——点击视频详情调用(yjk)
     */
    public static final String VIDEO_DETAIL_STATISTICS_URL = "mall-api/headline/video/video-details";

}
