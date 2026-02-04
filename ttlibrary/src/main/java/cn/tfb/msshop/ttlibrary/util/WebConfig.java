package cn.tfb.msshop.ttlibrary.util;

import android.content.Context;
import android.net.Uri;

import java.net.URI;
import java.util.HashMap;

import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.TTConstant;
import cn.tfb.msshop.ttlibrary.net.netWork.TTNetWork;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: WebConfig.java
 * Author: Victor
 * Date: 2019/3/22 11:44
 * Description: 网络请求接口及公共参数配置
 * -----------------------------------------------------------------
 */
public class WebConfig {
    public static final String DEBUG_BASE_URL    = "http://192.168.11.144:8080/dg-mall-news/";
    public static final String ONLINE_BASE_URL  = "https://jxmg.diangoumall.com/dg-mall-news/";

    public static final int PAGE_SIZE                                 = 20;
    public static final int PERSONAL_VIDEO_PAGE_SIZE               = 21;
    public static final int SHAKE_NUMBER_PAGE_SIZE               = 6;//摇家乡号每页数据条数

    public static final String TOPIC_DETAIL_URL                       = "headline/hottopic/inittopicdetail";//榜单汇总接口
    public static final String TOPIC_VIDEO_URL                       = "headline/hottopic/gettopicvideos";//榜单集合视频接口
    public static final String TOPIC_MYVIDEO_URL                       = "headline/hottopic/getmyvideo";//榜单集合我的视频接口
    public static final String VIDEO_VOTE_URL                       = "headline/topic/vote.do";//榜单集合视频投票接口
    public static final String USER_VOTE_URL                       = "headline/topic/uservote.do";//用户投票信息接口
    public static final String LIST_RULES_URL                       = "headlines/view/bangdan/rule/index.html";//榜单规则H5页面
    public static final String MY_FOLLOW_URL                       = "headline/follow/myFollow.do";//我的关注
    public static final String MY_FANS_URL                       = "headline/follow/myFans.do";//我的粉丝
    public static final String MY_VIDEO_URL                       = "headline/video/video-list";//我的视频
    public static final String SET_PRIVACY_URL                       = "headline/home-address/setPrivacy.do";//设置隐私
    public static final String WEBMAST_APPLY_URL                       = "headline/station/add.do";//站长申请
    public static final String AUTH_RECORDER_URL                       = "headline/station/addRecord.do";//授权记录员
    public static final String FOLLOW_URL                       = "headline/follow/follow.do";//关注
    public static final String UNFOLLOW_URL                       = "headline/follow/unFollow.do";//取消关注
    public static final String USER_INFO_URL                       = "headline/follow/getUserIInfo.do";//获取用户信息
    public static final String HOMETOWN_BUMBER_URL                    = "headline/search/homeNumber.do";//查询申请家乡号
    public static final String BIND_HOMETOWN_BUMBER_URL                = "headline/search/binding.do";//绑定家乡号
    public static final String CHECK_BLACK_URL              = "headline/video/judge-blacklist";//获取用户角色和地址
    public static final String HOMETOWN_URL              = "headline/hometownCircle/hometown-list.do";//获取家乡人列表
    public static final String HOMETOWN_CIRCLE_URL              = "headline/hometownCircle/hometown-count.do";//获取家乡圈数据
    public static final String ADD_VOICE_URL              = "headline/voice/addvoice";//添加家乡音
    public static final String UPDATE_VOICE_URL              = "headline/voice/updatevoice";//更新家乡音
    public static final String UPDATE_BACKGROUND_URL              = "headline/voice/updatebackground";//更新个人主页背景图片
    public static final String VIDEO_SQUARE_URL              = "headline/search/videoSquare";//获取视频广场数据
    public static final String GRANT_GIFT_URL              = "headline/gift/grantgift";//发礼包接口
    public static final String GIFT_DETAIL_URL              = "headline/gift/giftDetail";//获取礼包详情接口

    public static final String COMMON_SHARE_INFO_URL = "headline/voice/wechatUrlProxy";//通用分享数据
    public static final String MYPAGE_CONFIGURE_INFO_URL = "headline/search/getConfigure";//个人主页送礼包入口配置接口
    public static final String PRODUCT_LIST_URL = "headline/video/productList";//查询收藏夹商品(2.0版本使用)
    public static final String PRODUCT_LIST_URL2 = "headline/video/bringGoodsProductList";//查询视频可带货物商品列表。（2.1版使用）
    public static final String GIFT_RECV_LIST_URL = "headline/gift/getGiftRecvList";//获取最新礼包领取记录
    public static final String SQUARE_CONFIG_URL = "headline/cfg/getSysConfigs";//广场配置信息
    public static final String SQUARE_ONLINE_COUNT_URL = "headline/gift/getMaidanOnlineCount";//广场人数
    public static final String DEFAULT_GIFT_AD_INFO_URL = "headline/gift/getDefaultGiftAdInfo";//获取发送广场礼包时，后台配置的礼包掉落图片url
    public static final String ANNOUNCEMENT_URL = "headline/gift/getAnnouncement";//获取广场公告
    public static final String MY_IMAGES_URL = "headline/images/images-list";//我的图片
    public static final String VIDEO_COLLECTION_URL = "headline/collectioin/collection-list";//收藏视频
    public static final String SQUARE_SHOP_URL = "headline/gift/dituInfo";//广场细分数据
    public static final String SHOP_LABLE_URL = "headline/shop/getLabelLibList";//获取标签库
    public static final String SHOP_DETAIL_URL = "headline/shop/getShopDetail";//店铺详情
    public static final String SHOP_POINT_DETAIL_URL = "headline/shop/getShopPointDetail";//分销点详情
    public static final String VIDEO_DELETE_URL = "headline/video/delete";//删除视频
    public static final String IMAGE_DELETE_URL = "headline/images/delete";//删除图文
    public static final String CONNECTION_CANCEL_URL = "headline/collectioin/CancelCollection";//取消视频收藏
    public static final String WINNING_LIST_URL = "headline/shop/winningList";//开奖列表
    public static final String WINNING_INFO_URL = "headline/gift/getLatestWinningInfo";//开奖动画数据
    public static final String FIND_USER_IN_SQUARE_URL = "headline/gift/findUserInSquare";//获取指定用户是否可展示在广场中
    public static final String SQUARE_AD_URL = "headline/adverise/adveriseForMaidan";//广场广告
    public static final String PERFECT_USERINFO_URL = "headline/accountApi/perfectUserInfo";//修改用户信息
    public static final String STICK_VIDEO_INFO_TOP5_URL = "headline/video/getStickVideoInfoTop5";//推荐最新的5条视频数据
    public static final String SQUARE_SEARCH_VOICE_URL = "headline/gift/squareSearchVoice";//搜索提示声音

    private static final String H5_BASE_DEBUG_URL = "http://mall-h5.dg-tom.com:88/";
    private static final String H5_BASE_ONLINE_URL = "https://mall-h5.dg-mall.com/";

    public static final String H5_DOWNLOAD_APP_URL = "mall-h5/member/spread";//下载注册


    private static final String H5_JXTT_URL = "http://jxtt.dg-mall.com/";
    private static final String H5_JXTT_UAT_URL = "http://uatjxtt.dg-mall.com/";

    public static final String H5_VILLAGE_REPRESENTATIVE_RECRUIT_URL = "uniheadline/pages/villageRegister/recruit?userId=%s&userName=%s&doorType=app";//村文建设代表招募
    public static final String H5_HOMETOWN_RED_LIST_URL = "uniheadline/pages/bangdan/redPeople/redPeople?userId=%s&userName=%s&doorType=app";//家乡红人榜
    public static final String H5_MY_LEVEL_URL = "uniheadline/pages/userGrade/userGrade?userId=%s&userName=%s&doorType=app&appVersion=4.9.9.2";//用户晋级
    public static final String H5_SIGN_UP_URL = "headlineinfo/entrance.html?source=1?userId=%s&loginToken=%s&phone=%s";//报名入口
    public static final String H5_GIFT_GET_URL = "https://mall-h5.dg-mall.com/mall-h5/gift/get/index";//礼品领取

    private static String getServer (){
//        if (AppConfig.MODEL_ONLINE) {
//            return ONLINE_BASE_URL;
//        }
        return TTNetWork.getBaseUrl();
//        return DEBUG_BASE_URL;
    }

    public static String getServerIp () {
        Uri uri = Uri.parse(getServer());
        String serverIp = uri.getHost();
        return serverIp;
    }

    public static String getRequestUrl (String api) {
        return getServer() + api;
    }

    public static String getH5Url(String url){
        return TTNetWork.getWebHost()+url;
    }

    public static String getDownLoadAppH5Url(){
        if (TTConfig.netType.isRelease()) {
            return H5_BASE_ONLINE_URL + H5_DOWNLOAD_APP_URL;
        }
        return H5_BASE_DEBUG_URL + H5_DOWNLOAD_APP_URL;
    }

    public static HashMap<String,String> getHttpHeaderParm (Context context) {
        HashMap<String,String> header = new HashMap<>();
        header.put("appName","hometownNews");
        header.put("appVersion", AppUtil.getAppVersionName(context));
        header.put("systemType","Android");
        header.put("loginToken", TTConfig.getUserLoginToken());
        return header;
    }
}
