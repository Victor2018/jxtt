package cn.tfb.msshop.ttlibrary.net.netWork;

/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (17/5/2)
 */
public class TTApi {

    /**
     * 查询账户信息
     */
    public static final String FINDACCOUNTINFO_URL = "user/findAccountInfo.do";


    /**
     * 2.12.2用户选择其他配送地址
     */
    public static final String DIAN_SHOP_GET_PROVINCE_URL = "mall-api/v1/mall/jd/jdarea/getProvince";

    /**
     * 2.12.1获取下级地址
     */
    public static final String DIAN_SHOP_GET_CODE_AREA_URL = "mall-api/v1/mall/jd/jdarea/getCodeArea";

    /**
     * 获取省市县镇
     */
    public static final String QUERY_ADDRESS_LIST = "headline/home-address/queryArea.do";

    /**
     * V4.8.0 设置家乡地址
     */
    public static final String SET_HOMEADDRESS_URL = "headline/home-address/add";
    /**
     * V4.8.0 获取家乡地址
     */
    public static final String QUERY_HOMEADDRESS_URL = "headline/home-address/query";

    /**
     * V4.5.0 事件日志统计
     */
    public static final String STATISTICS_EVENT_URL = "mall-api/v4.8/mall/statistics/onEvent";


    /**
     * 附近头条视频列表(xjl)
     */
    public static final String GETNEARBYHEADLINEVIDEOLIST_URL = "headline/video/list";

    /**
     * 家乡头条视频列表(xjl)
     */
    public static final String GETHEADLINEVIDEOLIST_URL = "headline/video/home-list";

    /**
     * 我的头条视频(xjl)
     */
    public static final String GETMYSEARCHLIST_URL = "headline/video/video-list";

    /**
     * 我的头条数据
     */
    public static final String GET_MY_TT_DATA_URL = "headline/video/my-video-data";

    /**
     * 视频管理——发布视频(yjk)
     */
    public static final String VIDEO_PUBLISH_URL = "headline/video/add";

    /**
     * 送礼说的发布
     */
    public static final String RMS_PUBLISH_URL = "headline/rms/add";

    /**
     * 视频管理——判断是不是黑名单和是否设置了家乡地址(yjk)
     */
    public static final String CHECK_BLACKLIST_URL = "headline/video/judge-blacklist";


    public static final String CHECK_PERMISSION_URL = "headline/station/grant.do";


    /**
     * 视频管理——视频点赞(yjk)
     */
    public static final String ADD_VIDEO_LIKE_URL = "headline/video/video-like";

    /**
     * 腾讯云签名生成(wjq)
     */
    public static final String CREATESIGNATURE_URL = "headline/TencentCloud/create-signature";

    /**
     * 评论管理——评论列表(yjk)
     */
    public static final String VIDEO_COMMENT_LIST_URL = "headline/comment/list";

    /**
     * 评论管理——添加评论(yjk)
     */
    public static final String ADD_VIDEO_COMMENT_URL = "headline/comment/add";

    /**
     * 评论管理——评论点赞(yjk)
     */
    public static final String VIDEO_COMMENT_LIKE_URL = "headline/comment/comment-like";

    /**
     * 视频管理——视频分享信息(yjk)
     */
    public static final String VIDEO_SHARE_INFO_URL = "headline/video/share-info";

    /**
     * 视频管理——视频分享信息(yjk)
     */
    public static final String VIDEO_SHARE_INFO_WX_URL = "headline/video/wechatProxy";

    /**
     * 视频——搜索提示(xjl)
     */
    public static final String GETCOMPLETIONSUGGEST_URL = "mall-search/v1/search/headline/getCompletionSuggest";

    /**
     * 视频——搜索头条(xjl)
     */
    public static final String GETSEARCHLIST_URL = "headline/video/list";

    /**
     * 视频——删除(xjl)
     */
    public static final String VIDEO_DELETE_URL = "headline/video/delete";

    /**
     * 音乐管理——音乐列表(yjk)
     */
    public static final String MUSIC_LIST_URL = "headline/music/list";

    /**
     * 视频管理——分享后调用(yjk)
     */
    public static final String VIDEO_SHARE_URL = "headline/video/video-share";

    /**
     * 视频管理——点击视频详情调用(yjk)
     */
    public static final String VIDEO_DETAIL_STATISTICS_URL = "headline/video/video-details";

    /**
     * 记录员列表
     */
    public static final String GET_REGISTRAR_LIST_URL = "headline/station/list.do";

    /**
     * 删除纪录员
     */
    public static final String DEL_REGISTRAR_URL = "headline/station/delete.do";

    /**
     * 设置站长
     */
    public static final String SET_STATION_URL = "headline/station/add.do";

    /**
     * 设置记录员
     */
    public static final String SET_REGISTRAR_URL = "headline/station/addRecord.do";

    /**
     * 根据手机号码获取用户信息
     */
    public static final String GET_USER_DATA_BY_PHNE_URL = "headline/station/getMbPhnByRecorderInfo.do";

    /**
     * 是否是站长或家乡已存在站长
     */
    public static final String GET_HAS_STATION_URL = "headline/station/isSetSattion.do";

    /**
     * 同意协议
     */
    public static final String SET_AGREEMMENT_URL = "headline/home-address/readAgreement.do";
    /**
     * 使用背景音乐
     */
    public static final String USE_MUSIC_URL = "headline/music/record.do";

    /**
     * 视频举报APP-DGMALL-9ebfedea490f4f6d895b2c16b883483b
     */
    public static final String VIDEO_REPORT_URL = "headline/video/videoReport";

    /**
     * 保存视频到本地
     */
    public static final String VIDEO_SAVE_URL = "headline/behavior/savetolocal";

    /**
     * 不感兴趣
     */
    public static final String VIDEO_NO_INTEREST_URL = "headline/behavior/videounlike";

    /**
     * 视频观看时长
     */
    public static final String VIDEO_LOOK_LONG_TIME_URL = "headline/behavior/watchvideo";

    /**
     * 进店
     */
    public static final String INTO_THE_SHOP_URL = "headline/behavior/entershop";

    /**
     * 创建话题
     */
    public static final String ADD_TOPIC_URL = "headline/topic/addtopic.do";

    /**
     * 搜索话题列表
     */
    public static final String SEARCH_TOPIC_LIST_URL = "headline/topic/querytopic.do";

    /**
     * 全部话题列表
     */
    public static final String TOPIC_ALL_LIST_URL = "headline/topic/alllist.do";

    /**
     * 单个话题列表视频
     */
    public static final String TOPIC_LIST_URL = "headline/topic/list.do";

    /**
     * 话题分享微信
     */
    public static final String TOPIC_WX_URL = "headline/topic/wechatProxy.do";

    /**
     * 话题分享其他
     */
    public static final String TOPIC_OTHER_URL = "headline/topic/wechatProTopic.do";
    /**
     * 家乡话题排行榜列表
     */
    public static final String RANKING_LIST_URL = "headline/hottopic/list";

    /**
     * 家乡我的话题排行榜列表
     */
    public static final String RANKING_LIST_MY_URL = "headline/hottopic/getMyList";

    /**
     * 本镇本县视频数量
     */
    public static final String HOME_TOWN_VIDEO_COUNT_URL = "headline/video/home-top.do";

    /**
     * 复制链接
     */
    public static final String COPY_VIDEO_URL = "headline/video/copyShareUrl.do";

    /**
     * 搜索
     */
    public static final String SEARCH_LIST_URL = "headline/search/list.do";

    /**
     * 搜索默认列表2.3.0
     */
    public static final String SEARCH_LIST_URL2 = "headline/search/searchDefault";

    /**
     * 热门搜索
     */
    public static final String SEARCH_HOT_LIST_URL = "headline/search/hotsearch.do";

    /**
     * 搜索结果页
     */
    public static final String SEARCH_RESULT_LIST_URL = "headline/search/resultlist.do";


    /**
     * 搜索结果2.3.0
     */
    public static final String SEARCH_RESULT_LIST_URL2 = "headline/search/doSearch";


    /**
     * 榜单详情页榜单数据接口
     */
    public static final String GET_LEADERBOARD_LIST_URL = "headline/hottopic/gettopicvideos";

    /**
     * 榜单详情页，我的视频接口
     */
    public static final String GET_MY_LEADERBOARD_LIST_URL = "headline/hottopic/getmyvideo";

    /**
     * 关注
     */
    public static final String ATTENTION_USER_URL = "headline/follow/follow.do";

    /**
     * 取消关注
     */
    public static final String ATTENTION_CANCEL_USER_URL = "headline/follow/unFollow.do";

    /**
     * 获取视频播放页广告图
     */
    public static final String GET_ADV_URL = "headline/adverise/usableAdverise";

    /**
     * 添加评论回复
     */
    public static final String ADD_REPLY_URL = "headline/comment/add_second_comment";

    /**
     * 评论回复点赞
     */
    public static final String REPLY_LIKE_URL = "headline/comment/like_second_comment";

    /**
     * 根據地址獲取视频
     */
    public static final String GET_MAP_VIDEO_LIST = "headline/search/videolist.do";

    /**
     * 最近3天最新注册用户
     */
    public static final String GET_NEAREST_REGISTER_LIST = "hometown/nearest/register.do";

    /**
     * 核对通信录手机号码是否已注册状态返回
     */
    public static final String GET_CHECK_PHONE_STATE = "hometown/share/checkPhoneState.do";

    /**
     * 微信分享邀约
     */
    public static final String POST_SHARE_WECHAT_PROXY = "hometown/share/wechatProxy.do";

//    public static final String POST_SHARE_WECHAT_PROXY = "http://192.168.11.144:8081/dg-mall-news/hometown/share/wechatProxy.do";

    /**
     * 微信分享地区视频
     */
    public static final String MAP_SHARE_VIDEO_WECHAT = "headline/search/sharesearch.do";

    /**
     * 其他分享地区视频
     */
    public static final String MAP_SHARE_VIDEO_OTHER = "headline/search/share.do";
    /**
     * 获取更多回复
     */
    public static final String GET_MORE_REPLY_URL = "headline/comment/list_second_comment";

    /**
     * 获取家乡人数及最近三个登陆用户  / 获取家乡圈用户列表
     */
    public static final String GET_HOME_TOWN_LATELY_USER_URL = "headline/hometownCircle/hometown-count.do";

    /**
     * 获取邀请好友页面数据
     */
    public static final String GET_USER_INVITE_INFO = "hometown/share/userInfo.do";

    /**
     * 获取通讯录邀请好友文案
     */
    public static final String GET_USER_INVITE_SMS_DATA = "hometown/share/smsInvite.do";


//    public static final String GET_USER_INVITE_SMS_DATA = "http://192.168.11.144:8081/dg-mall-news/hometown/share/smsInvite.do";


    /**
     * 视频去水印
     */
    public static final String POST_VIDEO_DELETE_WATERMARK = "hometown/analysis.do";

    /**
     * 视频库列表
     */
    public static final String POST_VIDEO_LIB_LIST = "hometown/video/lib.do";


    /**
     * 家乡头条视频采集云相册之分类查询
     */
    public static final String POST_VIDEO_LIB_TAGLIST = "hometown/video/lib/tag.do";

    /**
     * 添加语音评论
     */
    public static final String ADD_VOICE_COMMENT_URL = "headline/voice/addvoice";

    /**
     * 获取语音评论列表
     */
    public static final String GET_VOICE_COMMENT_LISTT = "headline/voice/voicelist";

    /**
     * 获取首页推荐视频列表   V1.8修改
     */
    public static final String GET_HOT_VIDEO_LIST = "headline/video/bigData-video-list";

    /**
     * 播放页面推荐视频列表   V1.8修改
     */
    public static final String GET_HOT_VIDEO_LIST_PLAY = "headline/video/bigData-play-list2";

    /**
     * 获取通用分享数据
     */
    public static final String GET_COMMON_SHARE_INFO_URL = "headline/voice/wechatUrlProxy";

    /**
     * 获取用户升级信息
     */

    public static final String GET_USER_LEVEL_UPDATE_INFO_URL = "headline/userUpgrde/hand";

    /**
     * 上报用户通过引导
     */

    public static final String POST_USER_GUIDE_LEVEL = "headline/userUpgrde/updateGuideSts";

    /**
     * 获取腾讯短视频SDK Key
     */
    public static final String GET_TX_UGC_KEY = "headline/adverise/appInfos";

    /**
     * 音乐庫 推薦列表
     */
    public static final String MUSIC_RECOMMEN_LIST_URL = "headline/music/queryRecommendationList";

    /**
     * 音乐庫 音乐门面接口
     */
    public static final String MUSIC_BGM_LIST_URL = "headline/music/querySurface";

    /**
     * 音乐庫 lstSts:榜单状态：-1：不属于榜单1：热歌榜2：飙升榜，3：新歌榜
     */
    public static final String MUSIC_BGM_TAB_LIST_URL = "headline/music/queryList";

    /**
     * 音乐庫 搜索
     */
    public static final String MUSIC_BGM_SEARCH_LIST_URL = "headline/music/queryListByMusicName";

    /**
     * 首页推荐视频  V1.8.2
     */
    public static final String GET_RECOMMEND_VIDEO_LIST_URL = "headline/video/recommend-play-list2";


    /**
     * 系统配置信息
     */
    public static final String GET_SYSTEM_CONFIG_DATA = "headline/search/getConfigure";

    /**
     * 获取錄音時的圖片列表
     */
    public static final String GET_VOICE_IMAGE_LISTT = "headline/rms/selectResoureLibCnf";

    /**
     * 获取送礼说页面视频和语音的条数
     */
    public static final String GET_GIFTGIVING_TAB_COUNT = "headline/rms/getRmsTplCount";

    /**
     * 获取送礼说页面视频和语音的列表数据
     */
    public static final String GET_GIFTGIVING_TAB_LIST = "headline/rms/getRmsTpl";


    /**
     * 获取送礼说页面视频和语音删除
     */
    public static final String GET_GIFTGIVING_DELETE_LIST = "headline/rms/deleteRmsTpl";

    /**
     * 用户打开、退出广场接口
     */
    public static final String USER_LOGIN_SQUARE_URL = "headline/gift/maidanOnline";

    /**
     * 获取未领取礼包列表
     */
    public static final String GET_UNCLAIMED_GIFT_URL = "headline/gift/getAvailableGiftList";

    /**
     * 检查视频描述敏感词
     */
    public static final String CHECK_VIDEO_STRING_FORBID_WORDS = "headline/video/forbidWordsCheck";

    /**
     * 配置信息接口
     */
    public static final String CONFIG_DATA_URL = "headline/cfg/getSysConfigs";

    /**
     * 修改用户昵称
     */
    static final String MODIFY_USER_NICKNAME = "headline/accountApi/modifyUserNickname";

    /**
     * 修改用户头像
     */
    static final String MODIFY_USER_HEAD = "headline/accountApi/modifyHeadPortrait";

    /**
     * 添加家乡音
     */
    public static final String ADD_VOICE_URL = "headline/voice/addvoice";

    /**
     * 更新家乡音
     */
    public static final String UPDATE_VOICE_URL = "headline/voice/updatevoice";

    /**
     * 获取视频带货功能
     */
    static final String GET_VIDEO_DATA = "headline/whApply/getVideoData";

    /**
     * 获取视频带货提交
     */
    static final String GET_VIDEO_DATA_APPLY = "headline/whApply/apply";

    /**
     * 更新用户地址
     */
    static final String UPDATE_USER_LOCATION_URL = "headline/gift/updateLoginInfo";

    /**
     * 获取我的礼包
     */
    static final String GET_GIFT_PACKAGE_PRODUCT = "headline/video/giftPackageProduct";

    /**
     * 发布图文 -- 2.2版本添加
     */
    static final String PHOTO_PUBLISH_URL = "headline/images/add";

    /**
     * 删除图文 --  2.2版本添加
     */
    static final String PHOTO_DELETE_URL = "headline/images/delete";

    /**
     * 图文详情 --  2.2版本添加
     */
    static final String PHOTO_DETAILS = "headline/images/images-details";

    /**
     * 获取精选商品列表
     */
    static final String GET_PRODUCT_HOT_LIST = "headline/video/bringGoodsProductList";

    /**
     * 获取收藏夹商品列表
     */
    static final String GET_PRODUCT_COLLECT = "headline/video/productList";

    /**
     * 获取精選服務商品列表
     */
    static final String GET_PRODUCT_SERVICE = "headline/carry/service/list";

    /**
     * 添加视频收藏
     */
    static final String ADD_COLLECT = "headline/collectioin/add";

    /**
     * 删除视频收藏
     */
    static final String DEL_COLLECT = "headline/collectioin/CancelCollection";

    /**
     * 帶貨視頻收藏列表
     */
    static final String POST_VIDEO_COLLECT = "headline/collectioin/collection-list";

    /**
     * 帶貨視頻精选视频列表
     */
    static final String POST_VIDEO_CHOICE = "headline/collectioin/bestVideoList";

    //我的视频
    static final String MY_VIDEO_URL = "headline/video/video-list";

    //带货赚钱发布POST
    static final String GOODS_PUBLISH_URL = "headline/carrygoods/save";

    //带货赚钱发布POST
    static final String GET_GOODS_INFO_URL = "headline/video/initCarryGoodsAndVideo";
    /**
     * 获取店铺标签列表
     */
    public static final String GET_SHOP_LABEL_LIST_URL = "headline/shop/getLabelLibList";

    /**
     * 保存店铺标签列表
     */
    public static final String SAVE_SHOP_LABEL_URL = "headline/shop/upateShopLable";

    //廣場開獎
    static final String GET_SHOP_WINNINGLIST_URL = "headline/shop/winningList";

    /**
     * 获取用户名片信息
     */
    static final String GET_USER_CARD_URL = "headline/accountApi/getCard";

    /**
     * 获取用户橱窗信息
     */
    static final String GET_USER_SHOP_WINDOW_URL = "headline/displayWindow/getWindowUserInfo";

    /**
     * 获取橱窗列表信息
     */
    static final String GET_USER_SHOP_WINDOW_GOODS_LIST_URL = "headline/displayWindow/list";

    /**
     * 修改橱窗名称
     */
    static final String MODIFY_SHOP_WINDOW_NAME_URL = "headline/displayWindow/updateWindowUserInfo";

    /**
     * 橱窗添加商品
     */
    static final String SHOP_WINDOW_ADD_PRODUCT = "headline/displayWindow/add";

    /**
     * 橱窗删除商品
     */
    static final String SHOP_WINDOW_DEL_PRODUCT = "headline/displayWindow/delete";

    /**
     * 家乡圈动态列表
     */
    static final String HOME_TOWN_DYNAMIC_LIST = "headline/hometownCircle/circleDynamic";

    //搜索用户跳转的时候需要
    static final String SEARCH_FINDUSERINSQUARE_URL = " headline/gift/findUserInSquare";

    /**
     * 个人主页点亮/关闭渠道店显示
     */
    static final String UPDATE_SQUARE_CHANNEL_SHOP_SETTING = "headline/shop/updateShopSquareLightFlg";


    /**
     * 随机显示平台未领取完、未过期的三个拼团礼包
     */
    static final String GET_PINTUAN_GIFT_LIST = "headline/gift/getRandomPinTuanGift";

    /**
     * 发礼包接口
     */
    static final String GET_SEND_GIFT_URL = "headline/gift/grantgift";


    /**
     * 查看村镇信息
     */
    static final String GET_TOWN_DATA_URL = "headline/gift/difang";

    /**
     * 带货次数控制(本次是否可带货)
     */
    static final String IS_NEED_MORE_URL = "headline/carrygoods/isNeedMore";

    /**
     * 根據地址獲取圖文
     */
    public static final String GET_MAP_IMG_LIST = "headline/images/areaImageslist";

    /**
     * 获取贴纸列表
     */
    public static final String GET_PASTER_LIST = "headline/adverise/getVideoPaster";

    /**
     * 搜索收藏
     */
    public static final String GET_SEARCH_FAVORITES = "headline/music/updateFavorites";

    /**
     *获取弹幕列表
     */
    public static final String GET_SQUARE_DANMAKU_LIST = "headline/biubiubiu/getBiuBiuBiuList";

    /**
     * 发送弹幕
     */
    public static final String SEND_SQUARE_DANMAKU = "headline/biubiubiu/send";

    /**
     * 查询新用户礼包信息
     */
    public static final String GET_NEW_USER_GIFT_INFO = "headline/newUserGift/getGiftInfo";

    /**
     *  领取店铺优惠卷
     */
    public static final String GET_SHOP_RECEIVE_COUPON = "headline/shop/receiveCoupon";


    /**
     * 广场弹窗修改用户信息
     */
    public static final String SQUARE_PERFECT_USERINFO_URL = "headline/accountApi/perfectUserInfo";//修改用户信息

    /**
     * 家乡头条页榜单入口图片配置
     */
    public static final String GET_TT_RANK_IMAGE_URL = "headline/adverise/adveriseForHotTopic";

    /**
     * 获取广场图片配置
     */
    public static final String GET_SQUARE_IMAGE_CONFIG = "headline/msg/config";

    /**
     * 渠道点打卡
     */
    public static final String CHANNEL_SHOP_SIGN_URL = "headline/msg/pushMsg";

    /**
     * 用户各种开关设置
     */
    public static final String SET_PRIVACY_URL = "headline/home-address/setPrivacy.do";

    /**
     * 今日打卡人數
     */
    public static final String MY_CLOCK_HISTORY_LIST_URL = "headline/clock/getMyClockHistory";

    /**
     * 到店打卡记录
     */
    public static final String MY_CLOCK_HISTORY_SHOP_LIST_URL = "headline/clock/getClockUsersByShopId";

    /**
     * 获取店铺详情
     */
    public static final String GET_STORE_DETAIL_URL = "headline/shop/getShopDetail";

    /**
     * 查询当天已经送出新用户礼包数量信息
     */
    public static final String GET_SEND_OUT_GIFT_COUNT = "headline/newUserGift/getSendOutGiftCount";

    /**
     * 店铺业务类型相似度查询
     */
    public static final String SEARCH_MATCHSHOPBUSINESSTYPEDESC_URL= "headline/search/matchShopBusinessTypeDesc";

}
