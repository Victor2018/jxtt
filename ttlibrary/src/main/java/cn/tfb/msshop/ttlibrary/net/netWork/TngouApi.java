package cn.tfb.msshop.ttlibrary.net.netWork;


import android.support.annotation.NonNull;

import com.mvp.base.bean.RequestEntity;

import java.io.File;
import java.util.LinkedList;
import java.util.List;
import java.util.Observer;

import cn.tfb.msshop.ttlibrary.entity.AddressInfo;
import cn.tfb.msshop.ttlibrary.entity.AdvInfo;
import cn.tfb.msshop.ttlibrary.entity.BringGoodsVideoCollectInfo;
import cn.tfb.msshop.ttlibrary.entity.CopyVideoInfo;
import cn.tfb.msshop.ttlibrary.entity.GiftDetailReq;
import cn.tfb.msshop.ttlibrary.entity.GiftGivingTabCountEntity;
import cn.tfb.msshop.ttlibrary.entity.GiftGivingTabListEntity;
import cn.tfb.msshop.ttlibrary.entity.GiftInfo;
import cn.tfb.msshop.ttlibrary.entity.GiftPackageInfo;
import cn.tfb.msshop.ttlibrary.entity.GoodsMoneyInfo;
import cn.tfb.msshop.ttlibrary.entity.HometownCircleData;
import cn.tfb.msshop.ttlibrary.entity.InvitationInfo;
import cn.tfb.msshop.ttlibrary.entity.MusicRootEntity;
import cn.tfb.msshop.ttlibrary.entity.MyImagesData;
import cn.tfb.msshop.ttlibrary.entity.MyVideoBean;
import cn.tfb.msshop.ttlibrary.entity.ProductInfo;
import cn.tfb.msshop.ttlibrary.entity.RankingInfo;
import cn.tfb.msshop.ttlibrary.entity.HomeTownCountBean;
import cn.tfb.msshop.ttlibrary.entity.RecordingImgeEntity;
import cn.tfb.msshop.ttlibrary.entity.RegisterUserInfo;
import cn.tfb.msshop.ttlibrary.entity.ScorerInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchHotInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchReusltInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchShopOpenInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchUserResultInfo;
import cn.tfb.msshop.ttlibrary.entity.SendGiftInfo;
import cn.tfb.msshop.ttlibrary.entity.ShopDetailData;
import cn.tfb.msshop.ttlibrary.entity.SquareConfigEntity;
import cn.tfb.msshop.ttlibrary.entity.TTDanmakuInfo;
import cn.tfb.msshop.ttlibrary.entity.TTGiftCount;
import cn.tfb.msshop.ttlibrary.entity.TTPerfectUserResultBean;
import cn.tfb.msshop.ttlibrary.entity.TTRankImageBean;
import cn.tfb.msshop.ttlibrary.entity.TTReceiveCouponBean;
import cn.tfb.msshop.ttlibrary.entity.TTShopUser;
import cn.tfb.msshop.ttlibrary.entity.TTShopWindowInfo;
import cn.tfb.msshop.ttlibrary.entity.ServiceInfo;
import cn.tfb.msshop.ttlibrary.entity.SmsInviteInfo;
import cn.tfb.msshop.ttlibrary.entity.SquareConfigInfo;
import cn.tfb.msshop.ttlibrary.entity.TTContactsInfo;
import cn.tfb.msshop.ttlibrary.entity.TTPhotoInfo;
import cn.tfb.msshop.ttlibrary.entity.TTScorerData;
import cn.tfb.msshop.ttlibrary.entity.TTShopLabelInfo;
import cn.tfb.msshop.ttlibrary.entity.TTShopWindowProductInfo;
import cn.tfb.msshop.ttlibrary.entity.TTSystemConfig;
import cn.tfb.msshop.ttlibrary.entity.TTTakeGoodEntity;
import cn.tfb.msshop.ttlibrary.entity.TTTownDynamicInfo;
import cn.tfb.msshop.ttlibrary.entity.TTTownInfo;
import cn.tfb.msshop.ttlibrary.entity.TTUserAccount;
import cn.tfb.msshop.ttlibrary.entity.MineVideoEntity;
import cn.tfb.msshop.ttlibrary.entity.MusicEntity;
import cn.tfb.msshop.ttlibrary.entity.TTMyData;
import cn.tfb.msshop.ttlibrary.entity.TTUserLevelUpdateInfo;
import cn.tfb.msshop.ttlibrary.entity.TTUserSmartCardInfo;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.entity.TTVideoPasterInfo;
import cn.tfb.msshop.ttlibrary.entity.TTVoiceListEntity;
import cn.tfb.msshop.ttlibrary.entity.TXUGCKeyInfo;
import cn.tfb.msshop.ttlibrary.entity.TopicInfo;
import cn.tfb.msshop.ttlibrary.entity.TopicShareInfoEntity;
import cn.tfb.msshop.ttlibrary.entity.TopicVideoInfo;
import cn.tfb.msshop.ttlibrary.entity.UnclaimedGiftInfo;
import cn.tfb.msshop.ttlibrary.entity.UserPersonalInfoData;
import cn.tfb.msshop.ttlibrary.entity.VideoCommentEntity;
import cn.tfb.msshop.ttlibrary.entity.VideoGoodsInfo;
import cn.tfb.msshop.ttlibrary.entity.VideoLibInfo;
import cn.tfb.msshop.ttlibrary.entity.VideoLibListInfo;
import cn.tfb.msshop.ttlibrary.entity.VideoReplyEntity;
import cn.tfb.msshop.ttlibrary.entity.VideoShareInfoEntity;
import cn.tfb.msshop.ttlibrary.net.entity.BaseEntity;
import cn.tfb.msshop.ttlibrary.net.entity.JavaRequestEntity;
import cn.tfb.msshop.ttlibrary.net.entity.ListEntity;
import cn.tfb.msshop.ttlibrary.net.subscriber.FileDownloadObserver;
import cn.tfb.msshop.ttlibrary.widget.entity.AddressBean;
import cn.tfb.msshop.ttlibrary.widget.entity.CodeAreaEntity;
import cn.tfb.msshop.ttlibrary.widget.entity.FourLevelEntity;
import io.reactivex.Observable;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Streaming;
import retrofit2.http.Url;

/**
 * by y on 2016/5/17.
 */
public interface TngouApi {


    @POST(TTApi.FINDACCOUNTINFO_URL)
    Observable<RequestEntity<UserPersonalInfoData>> findAccountInfo(@Body RequestBody body);

    @POST(TTApi.DIAN_SHOP_GET_PROVINCE_URL)
    Observable<JavaRequestEntity<LinkedList<FourLevelEntity>>> getProvince(@Body RequestBody body);

    @POST(TTApi.DIAN_SHOP_GET_CODE_AREA_URL)
    Observable<JavaRequestEntity<LinkedList<CodeAreaEntity>>> getCodeArea(@Body RequestBody body);

    @POST(TTApi.QUERY_ADDRESS_LIST)
    Observable<JavaRequestEntity<List<AddressBean>>> getAddressList(@Body RequestBody body);

    @POST(TTApi.SET_HOMEADDRESS_URL)
    Observable<JavaRequestEntity> setHomeAddress(@Body RequestBody body);

    @POST(TTApi.QUERY_HOMEADDRESS_URL)
    Observable<JavaRequestEntity<AddressInfo>> getHomeAddress(@Body RequestBody body);

    @POST(TTApi.STATISTICS_EVENT_URL)
    Observable<JavaRequestEntity> statisticsEventUrl(@Body RequestBody body);

    @POST(TTApi.GETNEARBYHEADLINEVIDEOLIST_URL)
    Observable<JavaRequestEntity<ListEntity<TTVideoInfo>>> getNearbyHeadlineVideoList(@Body RequestBody body);

    @POST(TTApi.GETHEADLINEVIDEOLIST_URL)
    Observable<JavaRequestEntity<ListEntity<TTVideoInfo>>> getHeadlineVideoList(@Body RequestBody body);

    @POST(TTApi.GETMYSEARCHLIST_URL)
    Observable<JavaRequestEntity<MineVideoEntity>> getMySearchList(@Body RequestBody body);

    @POST(TTApi.GET_MY_TT_DATA_URL)
    Observable<JavaRequestEntity<TTMyData>> getMyTTData(@Body RequestBody body);

    @POST(TTApi.VIDEO_PUBLISH_URL)
    Observable<JavaRequestEntity<Integer>> videoPublish(@Body RequestBody body);

    @POST(TTApi.RMS_PUBLISH_URL)
    Observable<JavaRequestEntity<Integer>> rmsPublish(@Body RequestBody body);

    @POST(TTApi.CHECK_BLACKLIST_URL)
    Observable<JavaRequestEntity<TTUserAccount>> checkBlacklist(@Body RequestBody body);

    @POST(TTApi.CHECK_PERMISSION_URL)
    Observable<JavaRequestEntity<Integer>> checkSubmitPermission(@Body RequestBody body);

    @POST(TTApi.ADD_VIDEO_LIKE_URL)
    Observable<JavaRequestEntity> addVideoLike(@Body RequestBody body);

    @POST(TTApi.CREATESIGNATURE_URL)
    Observable<JavaRequestEntity<String>> createSignature(@Body RequestBody body);

    @POST(TTApi.VIDEO_COMMENT_LIST_URL)
    Observable<JavaRequestEntity<ListEntity<VideoCommentEntity>>> getVideoCommentList(@Body RequestBody body);

    @POST(TTApi.ADD_VIDEO_COMMENT_URL)
    Observable<JavaRequestEntity<VideoCommentEntity>> addVideoComment(@Body RequestBody body);

    @POST(TTApi.VIDEO_COMMENT_LIKE_URL)
    Observable<JavaRequestEntity> videoCommentLike(@Body RequestBody body);

    @POST(TTApi.VIDEO_SHARE_INFO_URL)
    Observable<JavaRequestEntity<VideoShareInfoEntity>> getVideoShareInfo(@Body RequestBody body);

    @POST(TTApi.VIDEO_SHARE_INFO_WX_URL)
    Observable<JavaRequestEntity<VideoShareInfoEntity>> getVideoShareInfoWX(@Body RequestBody body);

    @POST(TTApi.GETCOMPLETIONSUGGEST_URL)
    Observable<JavaRequestEntity<List<String>>> getCompletionSuggest(@Body RequestBody body);

    @POST(TTApi.GETSEARCHLIST_URL)
    Observable<JavaRequestEntity<ListEntity<TTVideoInfo>>> getSearchList(@Body RequestBody body);

    @POST(TTApi.VIDEO_DELETE_URL)
    Observable<JavaRequestEntity> videoDelete(@Body RequestBody body);

    @POST(TTApi.MUSIC_LIST_URL)
    Observable<JavaRequestEntity<List<MusicEntity>>> getMusicList(@Body RequestBody body);

    @POST(TTApi.VIDEO_SHARE_URL)
    Observable<JavaRequestEntity> videoShareStatistics(@Body RequestBody body);

    @POST(TTApi.VIDEO_DETAIL_STATISTICS_URL)
    Observable<JavaRequestEntity<TTVideoInfo>> videoDetailStatistics(@Body RequestBody body);


    @POST(TTApi.GET_REGISTRAR_LIST_URL)
    Observable<JavaRequestEntity<List<ScorerInfo>>> getRegisterList(@Body RequestBody body);


    @POST(TTApi.SET_STATION_URL)
    Observable<JavaRequestEntity> setStation(@Body RequestBody body);

    @POST(TTApi.SET_REGISTRAR_URL)
    Observable<JavaRequestEntity> setRegister(@Body RequestBody body);

    @POST(TTApi.GET_HAS_STATION_URL)
    Observable<JavaRequestEntity> hasStation(@Body RequestBody body);

    @POST(TTApi.SET_AGREEMMENT_URL)
    Observable<JavaRequestEntity> readAgreement(@Body RequestBody body);

    @POST(TTApi.GET_USER_DATA_BY_PHNE_URL)
    Observable<JavaRequestEntity<TTScorerData>> getUserForMobile(@Body RequestBody body);

    @POST(TTApi.GET_HAS_STATION_URL)
    Observable<JavaRequestEntity> getHasStation(@Body RequestBody body);

    @POST(TTApi.DEL_REGISTRAR_URL)
    Observable<JavaRequestEntity> delRegistrar(@Body RequestBody body);

    @POST(TTApi.USE_MUSIC_URL)
    Observable<JavaRequestEntity> useMusice(@Body RequestBody body);

    @POST(TTApi.VIDEO_REPORT_URL)
    Observable<JavaRequestEntity> videoReport(@Body RequestBody body);


    @POST(TTApi.VIDEO_SAVE_URL)
    Observable<JavaRequestEntity> videoSave(@Body RequestBody body);

    @POST(TTApi.VIDEO_NO_INTEREST_URL)
    Observable<JavaRequestEntity> videoNoInterest(@Body RequestBody body);

    @POST(TTApi.VIDEO_LOOK_LONG_TIME_URL)
    Observable<JavaRequestEntity> videoLookLongTime(@Body RequestBody body);

    @POST(TTApi.INTO_THE_SHOP_URL)
    Observable<JavaRequestEntity> intoTheShop(@Body RequestBody body);


    @Streaming
    @GET
    Observable<ResponseBody> downloadFile(@NonNull @Url String url);

    @POST(TTApi.ADD_TOPIC_URL)
    Observable<JavaRequestEntity<Integer>> addTopic(@Body RequestBody body);

    @POST(TTApi.SEARCH_TOPIC_LIST_URL)
    Observable<JavaRequestEntity<List<TopicInfo>>> searchTopicList(@Body RequestBody body);

    @POST(TTApi.TOPIC_ALL_LIST_URL)
    Observable<JavaRequestEntity<List<TopicInfo>>> topicAllList(@Body RequestBody body);

    @POST(TTApi.TOPIC_LIST_URL)
    Observable<JavaRequestEntity<TopicInfo>> topicList(@Body RequestBody body);


    @POST(TTApi.HOME_TOWN_VIDEO_COUNT_URL)
    Observable<JavaRequestEntity<List<HomeTownCountBean>>> homeTownCount(@Body RequestBody body);

    @POST(TTApi.RANKING_LIST_URL)
    Observable<JavaRequestEntity<RankingInfo>> rankingList(@Body RequestBody body);

    @POST(TTApi.RANKING_LIST_MY_URL)
    Observable<JavaRequestEntity<RankingInfo>> rankingListMy(@Body RequestBody body);

    @POST(TTApi.TOPIC_WX_URL)
    Observable<JavaRequestEntity<TopicShareInfoEntity>> getTopicShareInfoWX(@Body RequestBody body);

    @POST(TTApi.TOPIC_OTHER_URL)
    Observable<JavaRequestEntity<TopicShareInfoEntity>> getTopicShareInfoOther(@Body RequestBody body);

    @POST(TTApi.COPY_VIDEO_URL)
    Observable<JavaRequestEntity<CopyVideoInfo>> copyVideoUrl(@Body RequestBody body);

    @POST(TTApi.ATTENTION_USER_URL)
    Observable<JavaRequestEntity<Integer>> attentionUser(@Body RequestBody body);

    @POST(TTApi.ATTENTION_CANCEL_USER_URL)
    Observable<JavaRequestEntity> attentionCancelUser(@Body RequestBody body);

    @POST(TTApi.SEARCH_LIST_URL)
    Observable<JavaRequestEntity<SearchInfo>> searchList(@Body RequestBody body);

    @POST(TTApi.SEARCH_LIST_URL2)
    Observable<JavaRequestEntity<SearchInfo>> searchList2(@Body RequestBody body);

    @POST(TTApi.SEARCH_HOT_LIST_URL)
    Observable<JavaRequestEntity<ListEntity<SearchHotInfo>>> searchHotList(@Body RequestBody body);

    @POST(TTApi.SEARCH_RESULT_LIST_URL)
    Observable<JavaRequestEntity<SearchReusltInfo>> searchReusltList(@Body RequestBody body);

    @POST(TTApi.SEARCH_RESULT_LIST_URL2)
    Observable<JavaRequestEntity<SearchInfo>> searchReusltList2(@Body RequestBody body);

    @POST(TTApi.GET_LEADERBOARD_LIST_URL)
    Observable<JavaRequestEntity<TopicVideoInfo>> getLeaderboardList(@Body RequestBody body);

    @POST(TTApi.GET_MY_LEADERBOARD_LIST_URL)
    Observable<JavaRequestEntity<TopicVideoInfo>> getMyLeaderboardList(@Body RequestBody body);

    @POST(TTApi.GET_ADV_URL)
    Observable<JavaRequestEntity<List<AdvInfo>>> getAdv(@Body RequestBody body);

    @POST(TTApi.ADD_REPLY_URL)
    Observable<JavaRequestEntity<VideoReplyEntity>> addReply(@Body RequestBody body);

    @POST(TTApi.REPLY_LIKE_URL)
    Observable<JavaRequestEntity> likeReply(@Body RequestBody body);

    @POST(TTApi.GET_MAP_VIDEO_LIST)
    Observable<JavaRequestEntity<ListEntity<TTVideoInfo>>> getMapVideoList(@Body RequestBody body);

    @POST(TTApi.GET_MORE_REPLY_URL)
    Observable<JavaRequestEntity<ListEntity<VideoReplyEntity>>> getMoreReplyList(@Body RequestBody body);

    @POST(TTApi.GET_NEAREST_REGISTER_LIST)
    Observable<JavaRequestEntity<List<RegisterUserInfo>>> getNearestRegisterList(@Body RequestBody body);

    @POST(TTApi.GET_CHECK_PHONE_STATE)
    Observable<JavaRequestEntity<List<TTContactsInfo>>> getCheckPhoneState(@Body RequestBody body);

    @POST(TTApi.POST_SHARE_WECHAT_PROXY)
    Observable<JavaRequestEntity<VideoShareInfoEntity>> postShareWechatInvite(@Body RequestBody body);

    @POST(TTApi.MAP_SHARE_VIDEO_WECHAT)
    Observable<JavaRequestEntity<VideoShareInfoEntity>> getMapShareVideoWeachat(@Body RequestBody body);

    @POST(TTApi.MAP_SHARE_VIDEO_OTHER)
    Observable<JavaRequestEntity<VideoShareInfoEntity>> getMapShareVideoOther(@Body RequestBody body);

    @POST(TTApi.GET_HOME_TOWN_LATELY_USER_URL)
    Observable<JavaRequestEntity<HometownCircleData>> getHomeTownLatelyUserList(@Body RequestBody body);

    @POST(TTApi.GET_USER_INVITE_INFO)
    Observable<JavaRequestEntity<InvitationInfo>> getUserInviteInfo(@Body RequestBody body);

    @POST(TTApi.GET_USER_INVITE_SMS_DATA)
    Observable<JavaRequestEntity<SmsInviteInfo>> getUserInviteSmsData(@Body RequestBody body);

    @POST(TTApi.POST_VIDEO_DELETE_WATERMARK)
    Observable<JavaRequestEntity<VideoLibInfo>> postDeleteVideoWatermark(@Body RequestBody body);

    @POST(TTApi.POST_VIDEO_LIB_LIST)
    Observable<JavaRequestEntity<VideoLibListInfo>> postVideoLibList(@Body RequestBody body);

    @POST(TTApi.POST_VIDEO_LIB_TAGLIST)
    Observable<JavaRequestEntity<VideoLibListInfo>> postVideoLibTagList(@Body RequestBody body);

    @POST(TTApi.ADD_VOICE_COMMENT_URL)
    Observable<JavaRequestEntity> addVoiceComment(@Body RequestBody body);

    @POST(TTApi.GET_VOICE_COMMENT_LISTT)
    Observable<JavaRequestEntity<TTVoiceListEntity>> getVoiceList(@Body RequestBody body);

    @POST(TTApi.GET_HOT_VIDEO_LIST)
    Observable<JavaRequestEntity<ListEntity<TTVideoInfo>>> getHotVideoList(@Body RequestBody body);

    @POST(TTApi.GET_HOT_VIDEO_LIST_PLAY)
    Observable<JavaRequestEntity<ListEntity<TTVideoInfo>>> getHotVideoListPlay(@Body RequestBody body);

    @POST(TTApi.GET_COMMON_SHARE_INFO_URL)
    Observable<JavaRequestEntity<TopicShareInfoEntity>> getCommonShareApi(@Body RequestBody body);

    @POST(TTApi.GET_USER_LEVEL_UPDATE_INFO_URL)
    Observable<JavaRequestEntity<TTUserLevelUpdateInfo>> getUserLevelUpdateInfo(@Body RequestBody body);

    @POST(TTApi.POST_USER_GUIDE_LEVEL)
    Observable<JavaRequestEntity> pushUserLevelGuide(@Body RequestBody body);

    @POST(TTApi.MUSIC_RECOMMEN_LIST_URL)
    Observable<JavaRequestEntity<List<MusicEntity>>> getBgmRecommendList(@Body RequestBody body);

    @POST(TTApi.MUSIC_BGM_LIST_URL)
    Observable<JavaRequestEntity<MusicRootEntity>> getBgmList(@Body RequestBody body);

    @POST(TTApi.MUSIC_BGM_TAB_LIST_URL)
    Observable<JavaRequestEntity<List<MusicEntity>>> getBgmTabList(@Body RequestBody body);

    @POST(TTApi.MUSIC_BGM_SEARCH_LIST_URL)
    Observable<JavaRequestEntity<List<MusicEntity>>> getBgmSearchList(@Body RequestBody body);

    @POST(TTApi.GET_RECOMMEND_VIDEO_LIST_URL)
    Observable<JavaRequestEntity<ListEntity<TTVideoInfo>>> getRecommendVideoList(@Body RequestBody body);

    @POST(TTApi.GET_TX_UGC_KEY)
    Observable<JavaRequestEntity<TXUGCKeyInfo>> getTxUGCKey(@Body RequestBody body);

    @POST(TTApi.GET_SYSTEM_CONFIG_DATA)
    Observable<JavaRequestEntity<TTSystemConfig>> getTTSystemConfig();

    @POST(TTApi.GET_VOICE_IMAGE_LISTT)
    Observable<JavaRequestEntity<List<RecordingImgeEntity>>> getVoiceImageList(@Body RequestBody body);

    @POST(TTApi.GET_GIFTGIVING_TAB_COUNT)
    Observable<JavaRequestEntity<GiftGivingTabCountEntity>> getGiftGivingTabCount(@Body RequestBody body);

    @POST(TTApi.GET_GIFTGIVING_TAB_LIST)
    Observable<JavaRequestEntity<List<GiftGivingTabListEntity>>> getGiftGivingTabList(@Body RequestBody body);

    @POST(TTApi.GET_GIFTGIVING_DELETE_LIST)
    Observable<JavaRequestEntity> getGiftGivingDelete(@Body RequestBody body);

    @POST(TTApi.USER_LOGIN_SQUARE_URL)
    Observable<JavaRequestEntity> userLoginSquare(@Body RequestBody body);

    @POST(TTApi.GET_UNCLAIMED_GIFT_URL)
    Observable<JavaRequestEntity<List<UnclaimedGiftInfo>>> getUnclaimedGiftList(@Body RequestBody body);

    @POST(TTApi.CHECK_VIDEO_STRING_FORBID_WORDS)
    Observable<BaseEntity> checkVideoStringForbidWords(@Body RequestBody body);

    @POST(TTApi.CONFIG_DATA_URL)
    Observable<JavaRequestEntity<List<SquareConfigInfo>>> configData(@Body RequestBody body);

    @POST(TTApi.MODIFY_USER_NICKNAME)
    Observable<JavaRequestEntity> modifyUserNickname(@Body RequestBody body);

    @POST(TTApi.MODIFY_USER_HEAD)
    Observable<JavaRequestEntity> modifyUserHead(@Body RequestBody body);

    @POST(TTApi.ADD_VOICE_URL)
    Observable<JavaRequestEntity> addVoice(@Body RequestBody body);

    @POST(TTApi.UPDATE_VOICE_URL)
    Observable<JavaRequestEntity> updateVoice(@Body RequestBody body);

    @POST(TTApi.GET_VIDEO_DATA)
    Observable<JavaRequestEntity<VideoGoodsInfo>> getVideoData(@Body RequestBody body);

    @POST(TTApi.GET_VIDEO_DATA_APPLY)
    Observable<JavaRequestEntity> getVideoDataApply(@Body RequestBody body);

    @POST(TTApi.UPDATE_USER_LOCATION_URL)
    Observable<JavaRequestEntity> updateUserLocation(@Body RequestBody body);

    @POST(TTApi.GET_GIFT_PACKAGE_PRODUCT)
    Observable<JavaRequestEntity<GiftPackageInfo>> getPackageProduct(@Body RequestBody body);

    @POST(TTApi.PHOTO_PUBLISH_URL)
    Observable<JavaRequestEntity<Integer>> publishPhoto(@Body RequestBody body);

    @POST(TTApi.PHOTO_DELETE_URL)
    Observable<JavaRequestEntity> delPhoto(@Body RequestBody body);

    @POST(TTApi.PHOTO_DETAILS)
    Observable<JavaRequestEntity<TTPhotoInfo>> photoDetails(@Body RequestBody body);

    @POST(TTApi.GET_PRODUCT_HOT_LIST)
    Observable<JavaRequestEntity<ListEntity<ProductInfo>>> getProductHotList(@Body RequestBody body);

    @POST(TTApi.GET_PRODUCT_COLLECT)
    Observable<JavaRequestEntity<List<ProductInfo>>> getProductCollectList(@Body RequestBody body);

    @POST(TTApi.GET_PRODUCT_SERVICE)
    Observable<JavaRequestEntity<ListEntity<ServiceInfo>>> getProductServiceList(@Body RequestBody body);

    @POST(TTApi.ADD_COLLECT)
    Observable<JavaRequestEntity> addCollect(@Body RequestBody body);

    @POST(TTApi.DEL_COLLECT)
    Observable<JavaRequestEntity> delCollect(@Body RequestBody body);

    @POST(TTApi.POST_VIDEO_COLLECT)
    Observable<JavaRequestEntity<BringGoodsVideoCollectInfo>> getBringGoodsVideoCollect(@Body RequestBody body);

    @POST(TTApi.POST_VIDEO_CHOICE)
    Observable<JavaRequestEntity<BringGoodsVideoCollectInfo>> getBringGoodsVideoChoice(@Body RequestBody body);

    @POST(TTApi.GET_SHOP_LABEL_LIST_URL)
    Observable<JavaRequestEntity<List<TTShopLabelInfo>>> getShopLabelList(@Body RequestBody body);

    @POST(TTApi.SAVE_SHOP_LABEL_URL)
    Observable<JavaRequestEntity> saveShopLabel(@Body RequestBody body);

    @POST(TTApi.MY_VIDEO_URL)
    Observable<JavaRequestEntity<MyVideoBean>> getMyVideoList(@Body RequestBody body);

    @POST(TTApi.GOODS_PUBLISH_URL)
    Observable<JavaRequestEntity> goodsPublish(@Body RequestBody body);

    @POST(TTApi.GET_GOODS_INFO_URL)
    Observable<JavaRequestEntity<GoodsMoneyInfo>> getGoodsInfo(@Body RequestBody body);

    @POST(TTApi.GET_SHOP_WINNINGLIST_URL)
    Observable<JavaRequestEntity<List<GiftPackageInfo.GiftPackageInfoItem>>> getShopWinningList(@Body RequestBody body);

    @POST(TTApi.GET_USER_CARD_URL)
    Observable<JavaRequestEntity<TTUserSmartCardInfo>> getUserCardInfo(@Body RequestBody body);

    @POST(TTApi.GET_USER_SHOP_WINDOW_URL)
    Observable<JavaRequestEntity<TTShopWindowInfo>> getShopWindowInfo(@Body RequestBody body);

    @POST(TTApi.GET_USER_SHOP_WINDOW_GOODS_LIST_URL)
    Observable<JavaRequestEntity<ListEntity<TTShopWindowProductInfo>>> getShopWindowProductList(@Body RequestBody body);

    @POST(TTApi.SHOP_WINDOW_ADD_PRODUCT)
    Observable<JavaRequestEntity<Integer>> shopWindowAddProduct(@Body RequestBody body);

    @POST(TTApi.SHOP_WINDOW_DEL_PRODUCT)
    Observable<JavaRequestEntity> shopWindowDelProduct(@Body RequestBody body);

    @POST(TTApi.MODIFY_SHOP_WINDOW_NAME_URL)
    Observable<JavaRequestEntity> modifyShopWindowName(@Body RequestBody body);

    @POST(TTApi.HOME_TOWN_DYNAMIC_LIST)
    Observable<JavaRequestEntity<List<TTTownDynamicInfo>>> getHomeTownDynamicList(@Body RequestBody body);

    @POST(TTApi.SEARCH_FINDUSERINSQUARE_URL)
    Observable<JavaRequestEntity<List<SearchUserResultInfo>>> findUserInSquare(@Body RequestBody body);

    @POST(TTApi.UPDATE_SQUARE_CHANNEL_SHOP_SETTING)
    Observable<JavaRequestEntity> updateChannelShopSetting(@Body RequestBody body);

    @POST(TTApi.GET_TOWN_DATA_URL)
    Observable<JavaRequestEntity<TTTownInfo>> getTownData(@Body RequestBody body);

    @POST(TTApi.GET_PINTUAN_GIFT_LIST)
    Observable<JavaRequestEntity<List<GiftInfo>>> getPinTuanGiftList(@Body RequestBody body);

    @POST(TTApi.GET_SEND_GIFT_URL)
    Observable<JavaRequestEntity<SendGiftInfo>> sendGift(@Body RequestBody body);

    @POST(TTApi.IS_NEED_MORE_URL)
    Observable<JavaRequestEntity<TTTakeGoodEntity>> isNeedMoreVideo(@Body RequestBody body);


    @POST(TTApi.GET_MAP_IMG_LIST)
    Observable<JavaRequestEntity<MyImagesData>> getMapImgList(@Body RequestBody body);

    @POST(TTApi.GET_PASTER_LIST)
    Observable<JavaRequestEntity<ListEntity<TTVideoPasterInfo>>> getPasterList(@Body RequestBody body);

    @POST(TTApi.GET_SEARCH_FAVORITES)
    Observable<JavaRequestEntity<MusicEntity>> getSearchFavorites(@Body RequestBody body);

    @POST(TTApi.GET_SQUARE_DANMAKU_LIST)
    Observable<JavaRequestEntity<List<TTDanmakuInfo>>> getSquareDanmakuList(@Body RequestBody body);

    @POST(TTApi.SEND_SQUARE_DANMAKU)
    Observable<JavaRequestEntity> sendSquareDanmaku(@Body RequestBody body);

    @POST(TTApi.GET_SHOP_RECEIVE_COUPON)
    Observable<JavaRequestEntity<TTReceiveCouponBean>> getShopReceiveCoupon(@Body RequestBody body);

    @POST(TTApi.GET_NEW_USER_GIFT_INFO)
    Observable<JavaRequestEntity<List<ProductInfo>>> getNewUserGiftInfo(@Body RequestBody body);

    @POST(TTApi.SQUARE_PERFECT_USERINFO_URL)
    Observable<JavaRequestEntity<TTPerfectUserResultBean>> perfectUserInfo(@Body RequestBody body);

    @POST(TTApi.GET_TT_RANK_IMAGE_URL)
    Observable<JavaRequestEntity<TTRankImageBean>> getTTRankImage(@Body RequestBody body);

    @POST(TTApi.GET_SQUARE_IMAGE_CONFIG)
    Observable<JavaRequestEntity<SquareConfigEntity>> getSquareImageConfig(@Body RequestBody body);

    @POST(TTApi.CHANNEL_SHOP_SIGN_URL)
    Observable<JavaRequestEntity> channelShopSign(@Body RequestBody body);

    @POST(TTApi.SET_PRIVACY_URL)
    Observable<JavaRequestEntity> setPrivacy(@Body RequestBody body);

    @POST(TTApi.MY_CLOCK_HISTORY_LIST_URL)
    Observable<JavaRequestEntity<List<ShopDetailData>>> getMyClockHistoryList(@Body RequestBody body);

    @POST(TTApi.MY_CLOCK_HISTORY_SHOP_LIST_URL)
    Observable<JavaRequestEntity<List<TTShopUser>>> getClockUsersByShopId(@Body RequestBody body);

    @POST(TTApi.GET_STORE_DETAIL_URL)
    Observable<JavaRequestEntity<ShopDetailData>> getStoreDetail(@Body RequestBody body);

    @POST(TTApi.GET_SEND_OUT_GIFT_COUNT)
    Observable<JavaRequestEntity<TTGiftCount>> getSendOutGiftCount(@Body RequestBody body);

    @POST(TTApi.SEARCH_MATCHSHOPBUSINESSTYPEDESC_URL)
    Observable<JavaRequestEntity<SearchShopOpenInfo>> matchShopBusinessTypeDesc(@Body RequestBody body);
}

