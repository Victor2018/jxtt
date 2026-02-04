package cn.tfb.msshop.ttlibrary.fragment;

import android.Manifest;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.content.res.AssetFileDescriptor;
import android.graphics.Bitmap;
import android.graphics.Point;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Message;
import android.provider.Settings;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v4.app.FragmentActivity;
import android.support.v4.content.ContextCompat;
import android.support.v4.view.GravityCompat;
import android.support.v4.widget.DrawerLayout;
import android.support.v7.widget.CardView;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewStub;
import android.widget.AdapterView;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.amap.api.location.AMapLocation;
import com.amap.api.maps.AMap;
import com.amap.api.maps.CameraUpdateFactory;
import com.amap.api.maps.MapView;
import com.amap.api.maps.Projection;
import com.amap.api.maps.UiSettings;
import com.amap.api.maps.model.BitmapDescriptorFactory;
import com.amap.api.maps.model.CameraPosition;
import com.amap.api.maps.model.CustomMapStyleOptions;
import com.amap.api.maps.model.LatLng;
import com.amap.api.maps.model.LatLngBounds;
import com.amap.api.maps.model.Marker;
import com.amap.api.maps.model.VisibleRegion;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.resource.gif.GifDrawable;
import com.bumptech.glide.request.animation.GlideAnimation;
import com.bumptech.glide.request.target.SimpleTarget;
import com.mvp.base.activity.ActivityManager;
import com.opensource.svgaplayer.SVGADrawable;
import com.opensource.svgaplayer.SVGAImageView;
import com.opensource.svgaplayer.SVGAParser;
import com.opensource.svgaplayer.SVGAVideoEntity;


import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Observable;
import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTBindPhoneStatusListener;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.TTConstant;
import cn.tfb.msshop.ttlibrary.adapter.SquareMessageAdapter;
import cn.tfb.msshop.ttlibrary.adapter.SquareUserAdapter;
import cn.tfb.msshop.ttlibrary.constants.BroadcastAction;
import cn.tfb.msshop.ttlibrary.entity.AnnouncementData;
import cn.tfb.msshop.ttlibrary.entity.AnnouncementReq;
import cn.tfb.msshop.ttlibrary.entity.CheckBlackReq;
import cn.tfb.msshop.ttlibrary.entity.CountyInfo;
import cn.tfb.msshop.ttlibrary.entity.DistributionPointInfo;
import cn.tfb.msshop.ttlibrary.entity.FindUserInSquareReq;
import cn.tfb.msshop.ttlibrary.entity.GiftDetailReq;
import cn.tfb.msshop.ttlibrary.entity.GiftInfo;
import cn.tfb.msshop.ttlibrary.entity.GiftRecvInfo;
import cn.tfb.msshop.ttlibrary.entity.GiftRecvListReq;
import cn.tfb.msshop.ttlibrary.entity.MarkerInfo;
import cn.tfb.msshop.ttlibrary.entity.ProductInfo;
import cn.tfb.msshop.ttlibrary.entity.RabbitInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchUserResultInfo;
import cn.tfb.msshop.ttlibrary.entity.ShopDetailData;
import cn.tfb.msshop.ttlibrary.entity.ShopInfo;
import cn.tfb.msshop.ttlibrary.entity.ShopNewInfo;
import cn.tfb.msshop.ttlibrary.entity.SquareAdInfo;
import cn.tfb.msshop.ttlibrary.entity.SquareAdReq;
import cn.tfb.msshop.ttlibrary.entity.SquareConfigEntity;
import cn.tfb.msshop.ttlibrary.entity.SquareConfigInfo;
import cn.tfb.msshop.ttlibrary.entity.SquareConfigReq;
import cn.tfb.msshop.ttlibrary.entity.SquareIconConfigBean;
import cn.tfb.msshop.ttlibrary.entity.SquareOnlineCountReq;
import cn.tfb.msshop.ttlibrary.entity.SquareShopReq;
import cn.tfb.msshop.ttlibrary.entity.SquareStyleConfigBean;
import cn.tfb.msshop.ttlibrary.entity.StickVideoInfoTop5Req;
import cn.tfb.msshop.ttlibrary.entity.TTDanmakuInfo;
import cn.tfb.msshop.ttlibrary.entity.TTPerfectUserResultBean;
import cn.tfb.msshop.ttlibrary.entity.TownInfo;
import cn.tfb.msshop.ttlibrary.entity.UnclaimedGiftInfo;
import cn.tfb.msshop.ttlibrary.entity.VideoSquareInfo;
import cn.tfb.msshop.ttlibrary.entity.VideoSquareReq;
import cn.tfb.msshop.ttlibrary.entity.VillageInfo;
import cn.tfb.msshop.ttlibrary.entity.WinningListReq;
import cn.tfb.msshop.ttlibrary.net.netWork.TTNetWork;
import cn.tfb.msshop.ttlibrary.presenter.impl.SquarePresenterImpl;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTSearchPresenterImpl2;
import cn.tfb.msshop.ttlibrary.ucg.TTPlayVideoActivity;
import cn.tfb.msshop.ttlibrary.ui.AirdropGiftActivity;
import cn.tfb.msshop.ttlibrary.ui.MyGiftPackageActivity;
import cn.tfb.msshop.ttlibrary.ui.MyPageActivity;
import cn.tfb.msshop.ttlibrary.ui.OtherPageActivity;
import cn.tfb.msshop.ttlibrary.ui.SearchActivity2;
import cn.tfb.msshop.ttlibrary.ui.SearchResultActivity;
import cn.tfb.msshop.ttlibrary.ui.ShopCheckInPeopleAct;
import cn.tfb.msshop.ttlibrary.ui.ShopCheckInRecordingAct;
import cn.tfb.msshop.ttlibrary.ui.TTHomeCircleActivity;
import cn.tfb.msshop.ttlibrary.ui.TTHomeTownSettingActivity;
import cn.tfb.msshop.ttlibrary.ui.TTNoticeActivity;
import cn.tfb.msshop.ttlibrary.ui.addressbook.TTInviteFriendsActivity;
import cn.tfb.msshop.ttlibrary.ui.dialog.GiftGivingSuccessDialog;
import cn.tfb.msshop.ttlibrary.ui.dialog.PerfectPersonalInfoDialog;
import cn.tfb.msshop.ttlibrary.ui.dialog.ReceiveGiftsDialog;
import cn.tfb.msshop.ttlibrary.ui.dialog.ReceiveGiftsFailedDialog;
import cn.tfb.msshop.ttlibrary.ui.dialog.SquareDistributionStoreInfoDialog;
import cn.tfb.msshop.ttlibrary.ui.dialog.SquareLoadDataFailedDialog;
import cn.tfb.msshop.ttlibrary.ui.dialog.SquareMoreDialog;
import cn.tfb.msshop.ttlibrary.ui.dialog.SquareShareDialog;
import cn.tfb.msshop.ttlibrary.ui.dialog.SquareShopBottomSheetDialog;
import cn.tfb.msshop.ttlibrary.ui.dialog.SquareStoreDetailDialog;
import cn.tfb.msshop.ttlibrary.ui.dialog.SquareStoreInfoDialog;
import cn.tfb.msshop.ttlibrary.ui.dialog.SquareUserInfoDialog;
import cn.tfb.msshop.ttlibrary.ui.dialog.VoiceSearchDialog;
import cn.tfb.msshop.ttlibrary.util.AMapStyleHelper;
import cn.tfb.msshop.ttlibrary.util.ConfigLocal;
import cn.tfb.msshop.ttlibrary.util.Constant;
import cn.tfb.msshop.ttlibrary.util.DensityUtil;
import cn.tfb.msshop.ttlibrary.util.GlideCircleTransform;
import cn.tfb.msshop.ttlibrary.util.LocationUtil;
import cn.tfb.msshop.ttlibrary.util.GiftAnimManage;
import cn.tfb.msshop.ttlibrary.util.LocationUtils;
import cn.tfb.msshop.ttlibrary.util.LogUtils;
import cn.tfb.msshop.ttlibrary.util.Loger;
import cn.tfb.msshop.ttlibrary.util.MainHandler;
import cn.tfb.msshop.ttlibrary.util.PermissionConstants;
import cn.tfb.msshop.ttlibrary.util.PermissionUtils;
import cn.tfb.msshop.ttlibrary.util.Player;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.ShakeManager;
import cn.tfb.msshop.ttlibrary.util.SharePreferenceManager;
import cn.tfb.msshop.ttlibrary.util.SharePreferencesUtil;
import cn.tfb.msshop.ttlibrary.util.ShotUtil;
import cn.tfb.msshop.ttlibrary.util.StatusBarUtil;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.util.WebConfig;
import cn.tfb.msshop.ttlibrary.util.danmaku.TTDanmakuView;
import cn.tfb.msshop.ttlibrary.util.points.SensorsUtils;
import cn.tfb.msshop.ttlibrary.util.points.entity.PGiftInfo;
import cn.tfb.msshop.ttlibrary.util.points.entity.PSquareActionDataBean;
import cn.tfb.msshop.ttlibrary.util.points.entity.PSquareClickUserActionBean;
import cn.tfb.msshop.ttlibrary.util.square.AvatarAnimHelper;
import cn.tfb.msshop.ttlibrary.util.square.BadgeView;
import cn.tfb.msshop.ttlibrary.util.square.Cluster;
import cn.tfb.msshop.ttlibrary.util.square.IClusterItem;
import cn.tfb.msshop.ttlibrary.util.square.LotteryAnimationHelper;
import cn.tfb.msshop.ttlibrary.util.square.MapInfoWindowAdapter;
import cn.tfb.msshop.ttlibrary.util.square.MarkerHelper;
import cn.tfb.msshop.ttlibrary.util.square.MarkerViewUtil;
import cn.tfb.msshop.ttlibrary.util.square.RandomUtil;
import cn.tfb.msshop.ttlibrary.view.ISquareView;
import cn.tfb.msshop.ttlibrary.widget.CircleBorderImageView;
import cn.tfb.msshop.ttlibrary.widget.LMRecyclerView;
import cn.tfb.msshop.ttlibrary.widget.LoadingDialog;
import cn.tfb.msshop.ttlibrary.widget.MarqueeLayout;
import cn.tfb.msshop.ttlibrary.widget.MarqueeView;
import cn.tfb.msshop.ttlibrary.widget.RoundRectImageView;
import cn.tfb.msshop.ttlibrary.widget.ScrollingLinearLayoutManager;
import cn.tfb.msshop.ttlibrary.widget.SquareHeadlineMarqueeView;
import cn.tfb.msshop.ttlibrary.widget.TTMsgDialog;
import cn.tfb.msshop.ttlibrary.widget.TTNewUserDialog;
import cn.tfb.msshop.ttlibrary.widget.TTNewYearActionDialog;
import cn.tfb.msshop.ttlibrary.widget.TTTownDataDialog;
import cn.tfb.msshop.ttlibrary.widget.VoiceSearchBezierView;

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: SquareFragment.java
 * Author: Victor
 * Date: 2019/7/12 14:24
 * Description:
 * -----------------------------------------------------------------
 */
public class SquareFragment extends BaseFragment implements View.OnClickListener,
        AMap.OnMarkerClickListener, AMap.OnMapLoadedListener, AMap.OnCameraChangeListener,
        ShakeManager.OnShakeListener, AMapStyleHelper.OnSaveStyleDataListener,
        AMap.OnMapScreenShotListener, AMap.OnMapLongClickListener,
        MainHandler.OnMainHandlerImpl,
        AdapterView.OnItemClickListener,
        SquareLoadDataFailedDialog.OnRetryLoadListener, DrawerLayout.DrawerListener, ISquareView {
    private String TAG = "SquareFragment";
    private static final int ACCESS_RECORD_AUDIO_CODE = 0x301;
    public static final int ACCESS_WRITE_EXTERNAL_STORAGE_CODE = 0x302;
    public static final int ACCESS_LOCATION_CODE = 0x303;
    public static final int REQUEST_GPS_SERVICE_CODE = 0x401;//gps服务
    public static final int REQUEST_GIFT_RECV_LIST = 0x304;//请求礼包领取记录
    public static final int REQUEST_SQUARE_CONFIG = 0x305;//请求广场配置
    public static final int HIDE_GIFT_RECY_RV = 0x306;//隐藏跑马灯
    public static final int REQUEST_ONLINE_COUNT = 0x307;//请求广场在线人数
    public static final int SHOW_LOAD_DATA_FAILED_DLG = 0x308;//显示marker数据加载失败对话框
    public static final int REFRESH_DRAWER_DATA = 0x309;//刷新侧滑菜单用户数据
    public static final int REFRESH_VIDEO_SQUARE = 0x310;//请求广场marker数据
    public static final String SEARCH_RESULT_KEY = "SEARCH_RESULT_KEY";
    public static final String SHOP_DETAIL_KEY = "SHOP_DETAIL_KEY";

    private ProductInfo newUserGift;

    private FragmentActivity mActivity;
    private RelativeLayout mRlMain;
    private DrawerLayout drawer;
    private ImageView mIvLocation;
    private TextView mTvPeopleCount;
    private MapView mMvSquare;
    private MarqueeLayout mMlNotify;
    private TextView mTvShake;
    private TextView mTvAirdropGift;
    private RecyclerView mRvNavMenu;
    private FrameLayout mFlMessage;
    private LMRecyclerView mRvMessage;
    private SVGAImageView svgaView;
    private SVGAImageView svgaShareView;
    private AMap aMap;
    private MarqueeView mMvNotify;
    private ImageView mIvCloseNotify;
    private LinearLayout mLlNotify;
    private ImageView mIvHome;
    private TextView mTvSearch;
    private TextView mTvShare, mTvMyGift, mTvLife;
    private FrameLayout mFlNotifyCount;
    private BadgeView mBvNotifyCount;
    private ImageView mIvSquareMapStub;
    private SquareHeadlineMarqueeView mIsHomeHeadlines;
    private CircleBorderImageView mCivAvatar;
    private View mViewAnimEnd;
    private TextView mTvNickName;
    private View mViewVoiceSearchIcon;
    private LinearLayout mLlSearch;
    private ImageView mIvHometown, mIvVoiceSearch, mIvVoiceSearchIconEnd;
    private CardView mCvAd;
    private ImageView mIvAd, mIvAdClose;
    private TextView mTvAdTitle, mTvAdContent,mTvMore;
    private ImageView mIvNewYearAction, mIvshopChcek,mIvSquareShopMore;
    private TTDanmakuView mDanmakuView;
    private LinearLayout mLlBottomMenuLayout;
    private ImageView mIvClickGift;
    private RelativeLayout mControlLayout;

    private SquarePresenterImpl squarePresenter;


    private ScrollingLinearLayoutManager mScrollingLinearLayoutManager;

    private LatLng farLeft; //可视区域的左上角。
    private LatLng farRight; //可视区域的右上角。
    private LatLng nearLeft; //可视区域的左下角。
    private LatLng nearRight; //可视区域的右下角。

    private AMapStyleHelper mAMapStyleHelper;
    private String stylePath;

    private float level = 0f; //地图的当前的缩放级别

    private float defaultLevel = 5.2f;//初始化地图比例尺200公里
    //    private float locLevel = 20f;//点击我的位置地图比例尺1米
    private float locLevel = 17f;//点击我的位置地图比例尺50米
    private float searchLevel = 20f;

    private double defaultLatitude = 30;//默认地图中心纬度
    private double defaultLongitude = 110;//默认地图中心经度

    private int userGiftMarkerCount = 5;//地图用户小于5开始添加兔子marker并播放动画

    private Player mPlayer;
    private boolean shakeEnable = true;

    private MarkerHelper mMarkerHelper;

    //    private GiftControl giftControl;
    private HashMap<String, SquareConfigInfo> configMap = new HashMap<>();
    private List<Cluster> userClusterList = new ArrayList<>();

    private LoadingDialog mLoadingDialog;
    private SquareUserAdapter mSquareUserAdapter;
    private SquareMessageAdapter mSquareMessageAdapter;
    private int requestSquareConfigCount;//请求广场配置次数
    private int requestVideoSquareCount;//请求广场marker数据次数

    private SquareLoadDataFailedDialog mSquareLoadDataFailedDialog;
    private MessageCountBroadcastReceiver messageCountBroadcastReceiver;
    private AvatarAnimHelper mAvatarAnimHelper;

    private OnSquareBackClickListener mOnSquareBackClickListener;
    private List<SearchUserResultInfo> searchUserResultInfoList;
    private ShopDetailData shopDetailData;
    private PerfectPersonalInfoDialog mPerfectPersonalInfoDialog;
    private VoiceSearchDialog mVoiceSearchDialog;

    private OnSquareScreenShotListener mOnSquareScreenShotListener;


    private List<SquareAdInfo> advList;

    private boolean isFlyPlaying = false;

    private boolean isShowVoiceAnim = false;

    private boolean fragmentPuase = false;

    private boolean isCreate;

    private boolean isInit = false;

    private boolean hasShowVoiceDialog = false;

    private boolean showDanmakuView;

    private SquareConfigEntity squareStyleConfigEntity;

    private int mMapMode = SquareMoreDialog.MAP_ALL_MODE;
    private boolean showShareShopMoreDlg;//是否显示更多门店入口

    public static SquareFragment newInstance() {
        return new SquareFragment();
    }

    public static SquareFragment newInstance(List<SearchUserResultInfo> datas) {
        SquareFragment fragment = new SquareFragment();
        Bundle bundle = new Bundle();
        bundle.putSerializable(SEARCH_RESULT_KEY, (Serializable) datas);
        fragment.setArguments(bundle);
        return fragment;
    }

    public static SquareFragment newInstance(ShopDetailData data) {
        SquareFragment fragment = new SquareFragment();
        Bundle bundle = new Bundle();
        bundle.putSerializable(SHOP_DETAIL_KEY, (Serializable) data);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    public boolean handleBackEvent() {
        if (drawer != null) {
            if (drawer.isDrawerOpen(GravityCompat.END)) {
                drawer.closeDrawer(GravityCompat.END);
                return true;
            }
        }
        return false;
    }

    @Override
    public void freshFragData() {

    }

    @Override
    protected int getLayoutResource() {
        return R.layout.frag_square;
    }


    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        Loger.e(TAG, "onActivityCreated()......");
        squarePresenter = new SquarePresenterImpl(this);
        initialize(savedInstanceState);
        initData();
        isCreate = true;
    }

    private void initialize(Bundle savedInstanceState) {
        Loger.e(TAG, "initialize()......");
        MainHandler.get().register(this);
        mActivity = getActivity();
        ShakeManager.with(getActivity()).startShakeListener(this);
        mPlayer = new Player(MainHandler.get());
        mLoadingDialog = new LoadingDialog(mActivity);
        mSquareLoadDataFailedDialog = new SquareLoadDataFailedDialog();
        mSquareLoadDataFailedDialog.setOnRetryLoadListener(this);
        mPerfectPersonalInfoDialog = new PerfectPersonalInfoDialog();

        mAMapStyleHelper = new AMapStyleHelper(getActivity(), this);

        mRlMain = rootView.findViewById(R.id.main_content);
        drawer = rootView.findViewById(R.id.drawer_layout);
        mRvNavMenu = rootView.findViewById(R.id.rv_nav_menu);
        mTvShare = rootView.findViewById(R.id.tv_share);
        mIvLocation = rootView.findViewById(R.id.iv_location);
        mTvPeopleCount = rootView.findViewById(R.id.tv_people_count);
        mMvSquare = rootView.findViewById(R.id.mv_square);
        mFlMessage = rootView.findViewById(R.id.fl_message);
        mRvMessage = rootView.findViewById(R.id.rv_message);
        svgaView = rootView.findViewById(R.id.anim_view);
        svgaShareView = rootView.findViewById(R.id.svga_share);
        mMlNotify = rootView.findViewById(R.id.ml_notify);
        mTvShake = rootView.findViewById(R.id.tv_shake);
        mTvAirdropGift = rootView.findViewById(R.id.tv_airdrop_gift);
        mMvNotify = rootView.findViewById(R.id.mv_notify);
        mIvCloseNotify = rootView.findViewById(R.id.iv_close_notify);
        mLlNotify = rootView.findViewById(R.id.ll_notify);
        mTvMyGift = rootView.findViewById(R.id.tv_my_gift);
        mTvLife = rootView.findViewById(R.id.tv_life);
        mTvSearch = rootView.findViewById(R.id.tv_seach);
        mIvHome = rootView.findViewById(R.id.iv_home);
        mFlNotifyCount = rootView.findViewById(R.id.fl_notify_count);
        mBvNotifyCount = rootView.findViewById(R.id.bv_notify_count);
        mBvNotifyCount.hide();
        mIsHomeHeadlines = rootView.findViewById(R.id.is_home_headlines);
        mCivAvatar = rootView.findViewById(R.id.civ_avatar);
        mViewAnimEnd = rootView.findViewById(R.id.view_anim_end);
        mTvNickName = rootView.findViewById(R.id.tv_nickname);
        mIvHometown = rootView.findViewById(R.id.iv_hometown);
        mViewVoiceSearchIcon = rootView.findViewById(R.id.view_voice_search_icon);
        mIvVoiceSearchIconEnd = rootView.findViewById(R.id.iv_voice_search_icon_end);
        mLlSearch = rootView.findViewById(R.id.ll_search);
        mIvVoiceSearch = rootView.findViewById(R.id.iv_voice_search);
        mCvAd = rootView.findViewById(R.id.cv_ad);
        mIvAd = rootView.findViewById(R.id.iv_ad);
        mTvAdTitle = rootView.findViewById(R.id.tv_ad_title);
        mTvAdContent = rootView.findViewById(R.id.tv_ad_content);
        mIvAdClose = rootView.findViewById(R.id.iv_ad_close);

        mIvNewYearAction = rootView.findViewById(R.id.iv_new_year_action);
//        mIvCoupon = rootView.findViewById(R.id.iv_coupon);
        mIvshopChcek = rootView.findViewById(R.id.iv_shop_check);
        mDanmakuView = rootView.findViewById(R.id.danmaku_view);

        mLlBottomMenuLayout = rootView.findViewById(R.id.ll_bottom_menu);
        mIvClickGift = rootView.findViewById(R.id.iv_click_gift);
        mControlLayout = rootView.findViewById(R.id.control_layout);
        mTvMore = rootView.findViewById(R.id.tv_more);
        mIvSquareShopMore = rootView.findViewById(R.id.iv_square_shop_more);

        mTvShare.setOnClickListener(this);
        mIvLocation.setOnClickListener(this);
        mTvShake.setOnClickListener(this);
        mTvAirdropGift.setOnClickListener(this);
        mIvCloseNotify.setOnClickListener(this);
        mTvMyGift.setOnClickListener(this);
        mTvLife.setOnClickListener(this);
        mTvSearch.setOnClickListener(this);
        mIvHome.setOnClickListener(this);
        mFlNotifyCount.setOnClickListener(this);
        mIvHometown.setOnClickListener(this);
        mIvVoiceSearch.setOnClickListener(this);
        mCvAd.setOnClickListener(this);
        mIvAdClose.setOnClickListener(this);
        mIvNewYearAction.setOnClickListener(this);
//        mIvCoupon.setOnClickListener(this);
        mIvshopChcek.setOnClickListener(this);
        mIvClickGift.setOnClickListener(this);
        mTvMore.setOnClickListener(this);
        mIvSquareShopMore.setOnClickListener(this);
        drawer.addDrawerListener(this);
        drawer.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED);

        mSquareUserAdapter = new SquareUserAdapter(mActivity, this);
        mSquareUserAdapter.setHeaderVisible(false);
        mSquareUserAdapter.setFooterVisible(false);
        mRvNavMenu.setAdapter(mSquareUserAdapter);

//        mRvMessage.setLayoutManager(new ScrollingLinearLayoutManager(mActivity, LinearLayoutManager.VERTICAL, false, 5000));
        setUpMessageRv();

        initMap(savedInstanceState);

//        initAnim();

        /*LinearLayout giftParent = rootView.findViewById(R.id.ll_gift_parent);
        giftControl = new GiftControl(mActivity);
        giftControl.setGiftLayout(giftParent, 3)
                .setHideMode(true)
                .setCustormAnim(new CustormAnim());//这里可以自定义礼物动画*/
        GiftAnimManage.instant().initSvgaImageView(svgaView, rootView.findViewById(R.id.gift_fly_anim_bg_view),
                new GiftAnimManage.OnAnimStateListener() {
                    @Override
                    public void onAnimStart() {
                        isFlyPlaying = true;
                        //单个动画开始
                        hideAdvAndNotify();
                    }

                    @Override
                    public void onAnimStop() {
                        isFlyPlaying = false;
                        //单个动画停止
                        showAdvAndNotify();
                    }

                    @Override
                    public void onAnimBoutComplete() {
                        //一轮动画完成
                    }

                    @Override
                    public void onClick(View view, UnclaimedGiftInfo info) {

                        LogUtils.eTag("GiftAnim","点击了当前飞机动画");
                        clickPlaneFlyGiftAction(info);
                    }
                });

        registerMsgCountReceiver();

        mAvatarAnimHelper = new AvatarAnimHelper(mActivity, mCivAvatar, mViewAnimEnd, mRlMain);
        mAvatarAnimHelper.setOnAvatarChangeListener(new AvatarAnimHelper.OnAvatarChangeListener() {

            @Override
            public void OnAvatarChange(GiftRecvInfo data) {
                if (mActivity == null) return;
                if (mCivAvatar == null) return;
                if (mTvNickName == null) return;
                showGiftRevData(data);
            }
        });

        registerLogSuccessBoradcast();

        mDanmakuView.setOnDanmakuLoad(new TTDanmakuView.OnDanmakuLoad<TTDanmakuInfo>() {
            @Override
            public View onCreateView() {
                return View.inflate(TTConfig.getApplication(), R.layout.tt_danmaku_item_layout, null);
            }

            @Override
            public View onBindView(View view, TTDanmakuInfo info) {
                ImageView mIcon = view.findViewById(R.id.icon);
                TextView mText = view.findViewById(R.id.text);
                ImageView picAdorn = view.findViewById(R.id.iv_pic_adorn);
                Glide.with(view.getContext()).load(info.headUrl).override(200, 200).transform(new GlideCircleTransform(view.getContext()))
                        .placeholder(R.mipmap.tt_icon_base_user_pic).error(R.mipmap.tt_icon_base_user_pic).into(mIcon);
                Glide.with(view.getContext()).load(info.pasterUrl).override(200, 200).centerCrop().into(picAdorn);
                mText.setText(info.content);
                return view;
            }

            @Override
            public void onShowDanmakuEnd() {
                if (squarePresenter != null)
                    squarePresenter.getDanmakuList();
            }
        });
    }

    private void showAdvAndNotify() {
        int i = new Random().nextInt(2);
        LogUtils.eTag("AdvAndNotify", "显示：" + i);
        if (i == 1) {
            if (mMvNotify.getMessages().size() > 0) {
                mCvAd.setVisibility(View.GONE);
                mLlNotify.setVisibility(View.VISIBLE);
                mMvNotify.setVisibility(View.VISIBLE);
                LogUtils.eTag("AdvAndNotify", "显示公告");
//                sendAnnouncementRequest();
            } else {
                if (advList != null && advList.size() > 0) {
                    mLlNotify.setVisibility(View.GONE);
                    mMvNotify.setVisibility(View.GONE);
                    showAdvAndSetData(advList.get(0));
                    startChangeAdvTimer();
                    LogUtils.eTag("AdvAndNotify", "显示广告");
                } else {
//                    sendSquareAdRequest();
                }
            }
        } else {
            if (advList != null && advList.size() > 0) {
                mLlNotify.setVisibility(View.GONE);
                mMvNotify.setVisibility(View.GONE);
                showAdvAndSetData(advList.get(0));
                startChangeAdvTimer();
                LogUtils.eTag("AdvAndNotify", "显示广告");
            } else {
                if (mMvNotify.getMessages().size() > 0) {
                    mCvAd.setVisibility(View.GONE);
                    mLlNotify.setVisibility(View.VISIBLE);
                    mMvNotify.setVisibility(View.VISIBLE);
                    LogUtils.eTag("AdvAndNotify", "显示公告");
                }
//                sendAnnouncementRequest();
//                sendSquareAdRequest();
            }
        }
    }

    private void hideAdvAndNotify() {
        mMvNotify.setVisibility(View.GONE);
        mLlNotify.setVisibility(View.GONE);
        mCvAd.setVisibility(View.GONE);
        stopChangeAdvTimer();
    }

    private boolean isShowAdvAndNotify() {
        return mLlNotify.getVisibility() == View.VISIBLE || mCvAd.getVisibility() == View.VISIBLE;
    }

    private void showAdvAndSetData(SquareAdInfo info) {
        mCvAd.setTag(info);
        if (info != null) {
            //广场图片横幅
            if (info.seat == 4) {
                mIvAd.setVisibility(View.VISIBLE);
                mTvAdTitle.setVisibility(View.GONE);
                mTvAdContent.setVisibility(View.GONE);
                Glide.with(mActivity).load(info.picUrl).into(mIvAd);
            } else if (info.seat == 5) {//广场文本横幅
                mIvAd.setVisibility(View.GONE);
                mTvAdTitle.setVisibility(View.VISIBLE);
                mTvAdContent.setVisibility(View.VISIBLE);
                mTvAdTitle.setText(info.title);
                mTvAdContent.setText(info.content);
            }
        }
        advList.remove(info);
        mCvAd.setVisibility(View.VISIBLE);
    }


    private Timer timer;
    private TimerTask timerTask;

    private void startChangeAdvTimer() {
        if (timer != null || timerTask != null) return;
        timer = new Timer();
        timerTask = new TimerTask() {
            @Override
            public void run() {
                MainHandler.runMainThread(new Runnable() {
                    @Override
                    public void run() {
                        if (advList != null && advList.size() > 0) {
                            showAdvAndSetData(advList.get(0));
                        } else {
                            showAdvAndNotify();
                            squarePresenter.sendSquareAdRequest();
                            stopChangeAdvTimer();
                        }
                    }
                });
            }
        };
        timer.schedule(timerTask, 5 * 1000, 5 * 1000);
        LogUtils.eTag("AdvAndNotify", "开启定时");
    }


    private void stopChangeAdvTimer() {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
        if (timerTask != null) {
            timerTask.cancel();
            timerTask = null;
        }
        LogUtils.eTag("AdvAndNotify", "关闭定时");
    }


    private void showGiftRevData(GiftRecvInfo data) {
        if (data == null) return;
        mTvNickName.setText(data.name);
        Glide.with(mActivity).load(data.logo).placeholder(R.mipmap.ic_avatar_place_holder).into(mCivAvatar);
    }

    protected void needSquareMapGuide() {
        String userId = TTConfig.getUserId();
        boolean result = ConfigLocal.needShowSquareMapGuide(mActivity, userId);
        if (result) {
            ViewStub stub = rootView.findViewById(R.id.stub_square_map);
            if (stub != null) {
                FrameLayout fl = (FrameLayout) stub.inflate();
                mIvSquareMapStub = fl.findViewById(R.id.iv_square_map_stub);
                mIvSquareMapStub.setImageResource(R.mipmap.img_stub_square_map);
                FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) mIvSquareMapStub.getLayoutParams();
                mIvSquareMapStub.setLayoutParams(lp);
                initSquareMapStubListener(fl);
                ConfigLocal.updateSquareMapGuide(mActivity, userId, false);
            }
        }
    }

    private void initSquareMapStubListener(final View view) {
        if (view == null) return;
        view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                view.setVisibility(View.GONE);
            }
        });
    }

    /**
     * 点击飞机礼包处理
     *
     * @param info
     */
    private void clickPlaneFlyGiftAction(UnclaimedGiftInfo info) {
        if (isShowPerfectPersonalInfoDlg()) {
            showPerfectUserDialog(false);
            return;
        }
        try {
            if (info != null) {
                if (info.fromUserId == 0) return;
                //移动到该礼包位置
                LatLng latLng = new LatLng(Double.parseDouble(info.latitude), Double.parseDouble(info.longitude));
                moveToLocation(latLng,false);
                //弹出该礼包发送人信息
                SquareUserInfoDialog squareUserInfoDialog = new SquareUserInfoDialog();
                squareUserInfoDialog.setFragmentManager(getChildFragmentManager());
                squareUserInfoDialog.setFollowUserId(info.fromUserId);
                squareUserInfoDialog.show(getChildFragmentManager(), "SquareUserInfoDialog");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void setUpMessageRv() {
        Loger.e(TAG, "setUpMessageRv()......");
        mScrollingLinearLayoutManager = new ScrollingLinearLayoutManager(mActivity, LinearLayoutManager.VERTICAL, false);
        mRvMessage.setLayoutManager(mScrollingLinearLayoutManager);

        mSquareMessageAdapter = new SquareMessageAdapter(mActivity, null);
        mSquareMessageAdapter.setHeaderVisible(false);
        mSquareMessageAdapter.setFooterVisible(false);
        mRvMessage.setAdapter(mSquareMessageAdapter);

        mRvMessage.addOnScrollListener(mScrollListener);

    }

    RecyclerView.OnScrollListener mScrollListener = new RecyclerView.OnScrollListener() {
        @Override
        public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
            super.onScrollStateChanged(recyclerView, newState);
        }

        @Override
        public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
            super.onScrolled(recyclerView, dx, dy);
            RecyclerView.LayoutManager manager = recyclerView.getLayoutManager();
            //这里我使用的是GridLayoutManager,并且RecyclerView只有两列
            if (manager instanceof LinearLayoutManager) {
                LinearLayoutManager gridLayoutManager = (LinearLayoutManager) manager;
                int firstVisiblePos = gridLayoutManager.findFirstVisibleItemPosition();
                setViewAplha(gridLayoutManager.findViewByPosition(firstVisiblePos));
                setViewAplha(gridLayoutManager.findViewByPosition(firstVisiblePos + 1));

                int firstCompletelyVisible = gridLayoutManager.findFirstCompletelyVisibleItemPosition();
                LinearLayout view1 = (LinearLayout) gridLayoutManager.findViewByPosition(firstCompletelyVisible);
                LinearLayout view2 = (LinearLayout) gridLayoutManager.findViewByPosition(firstCompletelyVisible + 1);
                if (view1 != null) {
                    view1.setAlpha(1);
                }
                if (view2 != null) {
                    view2.setAlpha(1);
                }
            }
        }
    };

    float beginPercent = 0.2f;
    float endValue = 2;

    private void setViewAplha(View view) {
        if (view == null)
            return;
        float p = DensityUtil.px2dip(mActivity, Math.abs((int) view.getY())) * 1.0f / DensityUtil.px2dip(mActivity, view.getHeight()) * 1.0f;
        float curPercent = Float.compare(p - beginPercent, 0.0f) < 0 ? 0.0f : p - beginPercent;
        curPercent = Float.compare(1, curPercent * endValue) < 0 ? 1 : curPercent * endValue;
        view.setAlpha(1 - curPercent);
    }

    private void initMap(Bundle savedInstanceState) {
        mMvSquare.onCreate(savedInstanceState); // 此方法必须重写
        aMap = mMvSquare.getMap();
        aMap.setOnMapLoadedListener(this);// 设置amap加载成功事件监听器
        aMap.setOnMarkerClickListener(this);// 设置点击marker事件监听器
        aMap.setOnMapLongClickListener(this);
        aMap.setOnCameraChangeListener(this);// 设置自定义InfoWindow样式
        aMap.setMapType(AMap.MAP_TYPE_NORMAL);//默认模式
        aMap.setInfoWindowAdapter(new MapInfoWindowAdapter(mActivity));
        UiSettings uiSettings = aMap.getUiSettings();
        uiSettings.setZoomControlsEnabled(false);//隐藏地图缩放控件
        uiSettings.setRotateGesturesEnabled(false);//这个方法设置了地图是否允许通过手势来旋转
        uiSettings.setTiltGesturesEnabled(false);
        uiSettings.setScaleControlsEnabled(true);//打开地图比例尺开关

        mMarkerHelper = new MarkerHelper(mActivity, aMap);
        playGiftAnimation();
    }

    private void playGiftAnimation() {
        SVGAParser svgaParser = new SVGAParser(mActivity);
        svgaParser.parse("fxdx.svga", new SVGAParser.ParseCompletion() {
            @Override
            public void onComplete(SVGAVideoEntity mSVGAVideoEntity) {
                SVGADrawable drawable = new SVGADrawable(mSVGAVideoEntity);
                svgaShareView.setImageDrawable(drawable);
                svgaShareView.startAnimation();
            }

            @Override
            public void onError() {
                Loger.e(TAG, "parse svga error");
            }
        });
    }

    /**
     * 侧滑用户显示菜单开关
     */
    public void openUserDrawer() {
        Loger.e(TAG, "openUserDrawer()......");
        if (drawer == null) return;
        drawer.openDrawer(GravityCompat.END);
    }

    private void getCustomMapStyleData() {
        if (mAMapStyleHelper != null) {
            mAMapStyleHelper.sendRequest(Constant.Action.SAVE_STYLE_DATA_REQUEST);
        }
    }

    private void showMarqueeLayout() {
        for (int i = 0; i < 5; i++) {
            TextView mTvMarquee = (TextView) LayoutInflater.from(mActivity).inflate(R.layout.marquee_content_textview, null);
            mTvMarquee.setText(String.format("吴亦凡刚刚在南山区投放了%d份礼包", i + 1));
            mMlNotify.addViewInQueue(mTvMarquee);
        }
        mMlNotify.setScrollDirection(MarqueeLayout.RIGHT_TO_LEFT);
        mMlNotify.startScroll();
    }

    private void moveToLocation(LatLng moveLatLng,boolean searchInfo) {
        Loger.e(TAG,"moveToLocation()......");
        if (mActivity == null) return;
        if (aMap == null) return;


        if (moveLatLng != null) {
            aMap.animateCamera(CameraUpdateFactory.changeLatLng(moveLatLng));
            if (searchInfo){
                aMap.moveCamera(CameraUpdateFactory.zoomTo(searchLevel));
            }
            return;
        }

        if (!PermissionUtils.isGranted(Manifest.permission.ACCESS_FINE_LOCATION)) {
            getLocationPermission(OPTION_MOVE_TO_ME);
            return;
        }

        if (LocationUtils.isGpsServiceOpen(mActivity) && PermissionUtils.isGranted(Manifest.permission.ACCESS_FINE_LOCATION)) {

            AMapLocation aMapLocation = LocationUtil.getInstance().getLocation();
            if (aMapLocation != null) {
                LatLng latLng = null;
                if (aMapLocation.getLatitude() != 0.0 && aMapLocation.getLongitude() != 0.0) {
                    latLng = new LatLng(aMapLocation.getLatitude(), aMapLocation.getLongitude());
                } else {
                    if (TTConfig.getUserHomeTown() != null) {
                        latLng = new LatLng(Double.parseDouble(TTConfig.getUserHomeTown().latitude), Double.parseDouble(TTConfig.getUserHomeTown().longitude));
                    }
                }
                aMap.animateCamera(CameraUpdateFactory.changeLatLng(latLng));
                aMap.moveCamera(CameraUpdateFactory.zoomTo(locLevel));
            } else {
                LocationUtil.getInstance().getLocation(new LocationUtil.LocationListener() {
                    @Override
                    public void onLocationSuccess(AMapLocation aMapLocation, boolean isHistory) {
                        if (aMapLocation != null) {
                            LatLng latLng = null;
                            if (aMapLocation.getLatitude() != 0.0 && aMapLocation.getLongitude() != 0.0) {
                                latLng = new LatLng(aMapLocation.getLatitude(), aMapLocation.getLongitude());
                            } else {
                                if (TTConfig.getUserHomeTown() != null) {
                                    latLng = new LatLng(Double.parseDouble(TTConfig.getUserHomeTown().latitude), Double.parseDouble(TTConfig.getUserHomeTown().longitude));
                                }
                            }
                            aMap.animateCamera(CameraUpdateFactory.changeLatLng(latLng));
                            aMap.moveCamera(CameraUpdateFactory.zoomTo(locLevel));
                        }
                    }

                    @Override
                    public void onLocationDisable(boolean hasHistory) {

                    }
                });
            }
        }
    }

    /**
     * @param latLng 屏幕中心Y轴下移1/5坐标使地图中心下移，达到地图上移效果避免用户marker弹窗遮挡问题
     * @return
     */
    private LatLng getOffsetYCenterPoint (LatLng latLng,boolean searchInfo) {
//        if (latLng == null) return null;
//        Projection projection = aMap.getProjection();
//        Point mPoint = projection.toScreenLocation(latLng);
//
//        mPoint.y = mPoint.y  + mPoint.y / 5;
//        LatLng newCenterLatLng = projection.fromScreenLocation(mPoint);
//        Loger.e(TAG,"getOffsetYCenterPoint()......latLng = " + latLng.latitude + "," + latLng.longitude);
//        Loger.e(TAG,"getOffsetYCenterPoint()......newCenterLatLng = " + newCenterLatLng.latitude + "," + newCenterLatLng.longitude);
        float i = level;
        if (searchInfo) {
            i = searchLevel;
        }
        Projection projection = aMap.getProjection();
        LatLngBounds bounds = projection.getMapBounds(latLng, i);
        double a = bounds.northeast.latitude;//东北角 纬度
        double b = bounds.southwest.latitude;//西南角 纬度

        double c = latLng.latitude - (a-b)/6;

        return new LatLng(c, latLng.longitude);
    }

    private void initData() {
        Loger.e(TAG, "initData()......");
        Bundle bundle = getArguments();
        if (bundle != null) {
            if (bundle.containsKey(SEARCH_RESULT_KEY)) {
                searchUserResultInfoList = (List<SearchUserResultInfo>) bundle.getSerializable(SEARCH_RESULT_KEY);
                if (searchUserResultInfoList != null && searchUserResultInfoList.size() > 0) {
                    showFindUserInSquareData(searchUserResultInfoList);
                }
            }
            if (bundle.containsKey(SHOP_DETAIL_KEY)) {
                shopDetailData = (ShopDetailData) bundle.getSerializable(SHOP_DETAIL_KEY);
                if (shopDetailData != null) {
                    showSquareStoreInfoDlg(shopDetailData);
                }
            }
        }
        mMapMode = SharePreferencesUtil.getInt(mActivity, Constant.SQUARE_MAP_MODE_KEY,SquareMoreDialog.MAP_ALL_MODE);
        boolean newYearStyle = SharePreferencesUtil.getBoolean(getContext(), Constant.SQUARE_NEW_YEAR_STYLE_KEY, false);
        initSquareStyle(newYearStyle);
        needSquareMapGuide();
        TTConfig.getMsgCount();
        squarePresenter.sendSquareConfigRequest();
        squarePresenter.sendStickVideoInfoTop5Request();
        squarePresenter.sendSquareAdRequest();
        squarePresenter.sendAnnouncementRequest();

        squarePresenter.configData(false);

        squarePresenter.getSquareImageConfig();

        getStoragePermission();
    }


    private boolean isOpenNewStyle;

    private void initSquareStyle(boolean openNewYearStyle) {
        isOpenNewStyle = openNewYearStyle;
        if (openNewYearStyle) {
            mIvHometown.setImageResource(R.mipmap.tt_img_new_year_square_home_town);
            setTopDrawable(mTvShare, R.mipmap.tt_img_new_year_share, 0, 0);
            mTvShare.setTextColor(ContextCompat.getColor(getContext(), R.color.color_CA3A2A));

            setTopDrawable(mTvMyGift, R.mipmap.tt_img_new_year_gift, 0, 0);
            mTvMyGift.setTextColor(ContextCompat.getColor(getContext(), R.color.color_CA3A2A));

            setTopDrawable(mTvLife, R.mipmap.tt_img_new_year_life, 0, 0);
            mTvLife.setTextColor(ContextCompat.getColor(getContext(), R.color.color_CA3A2A));

            setTopDrawable(mTvMore, R.mipmap.ic_square_more_new_year, 0, 0);
            mTvMore.setTextColor(ContextCompat.getColor(getContext(), R.color.color_CA3A2A));

            mIvLocation.setImageResource(R.mipmap.tt_img_new_year_square_location);
            mLlBottomMenuLayout.setBackgroundResource(R.mipmap.tt_img_new_year_square_bottom_menu_layout);

            mIvVoiceSearch.setImageResource(R.mipmap.tt_img_new_year_voice_search);

            mTvPeopleCount.setBackgroundResource(R.mipmap.tt_img_new_year_online);

            setTopDrawable(mTvShake, R.mipmap.tt_img_new_year_shake, 0, 0);
            mTvShake.setTextColor(ContextCompat.getColor(getContext(), R.color.color_FFE0B4));
            setTopDrawable(mTvAirdropGift, R.mipmap.tt_img_new_year_send_gift, 0, 0);
            mTvAirdropGift.setTextColor(ContextCompat.getColor(getContext(), R.color.color_FFE0B4));
        } else {
            Glide.with(mActivity).load(R.mipmap.gif_square_hometown).asGif().diskCacheStrategy(DiskCacheStrategy.SOURCE).into(new SimpleTarget<GifDrawable>() {
                @Override
                public void onResourceReady(GifDrawable resource, GlideAnimation<? super GifDrawable> glideAnimation) {
                    if (isOpenNewStyle) return;
                    mIvHometown.setImageDrawable(resource);
                    resource.start();
                }
            });

            setTopDrawable(mTvShare, R.mipmap.ic_square_share, 0, 0);
            mTvShare.setTextColor(ContextCompat.getColor(getContext(), R.color.color_232323));

            setTopDrawable(mTvMyGift, R.mipmap.ic_square_right_gift, 0, 0);
            mTvMyGift.setTextColor(ContextCompat.getColor(getContext(), R.color.color_232323));

            setTopDrawable(mTvLife, R.mipmap.ic_square_right_life, 0, 0);
            mTvLife.setTextColor(ContextCompat.getColor(getContext(), R.color.color_232323));

            setTopDrawable(mTvMore, R.mipmap.ic_square_more, 0, 0);
            mTvMore.setTextColor(ContextCompat.getColor(getContext(), R.color.color_232323));

            mIvLocation.setImageResource(R.mipmap.ic_square_loc);
            mLlBottomMenuLayout.setBackgroundResource(R.mipmap.img_squre_bottom_action);
            mIvVoiceSearch.setImageResource(R.mipmap.ic_robot);

            mTvPeopleCount.setBackgroundResource(R.drawable.bg_square_people_count);

            setTopDrawable(mTvShake, R.mipmap.icon_square_shake, 0, 0);
            mTvShake.setTextColor(ContextCompat.getColor(getContext(), R.color.color_232323));
            setTopDrawable(mTvAirdropGift, R.mipmap.ic_airdrop, 0, 0);
            mTvAirdropGift.setTextColor(ContextCompat.getColor(getContext(), R.color.color_232323));
        }
    }

    private void setTopDrawable(TextView view, int res, int width, int height) {
        Drawable d = ContextCompat.getDrawable(getContext(), res);
        d.setBounds(0, 0, d.getIntrinsicWidth(), d.getIntrinsicHeight());
        view.setCompoundDrawables(null, d, null, null);
    }


    /**
     * 注册登录成功广播
     */
    protected void registerLogSuccessBoradcast() {
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(BroadcastAction.ACTION_LOGIN_SUCCESS);
        intentFilter.addAction(BroadcastAction.ACTION_COMPLETE_USER_DATA_SUCCESS);
        mBroadcastReceiver = new BaseBroadcastReceiver();
        // 注册广播
        getActivity().registerReceiver(mBroadcastReceiver, intentFilter);
    }

    private boolean isShowPerfectPersonalInfoDlg() {
        Loger.e(TAG, "isShowPerfectPersonalInfoDlg()......");
        boolean show = false;
        if (TTConfig.userAccount != null) {
            if (TTConfig.userAccount.getIsSetAddress() != 1 || TTConfig.getUserHomeTown() == null) {
                //未设置家乡地址
                show = true;
            }
            if (TextUtils.isEmpty(TTConfig.userAccount.getUserLog())) {
                //未设置头像
                show = true;
            }
            if (TextUtils.isEmpty(TTConfig.userAccount.getNickName())) {
                //未设置昵称
                show = true;
            }
        }
        Loger.e(TAG, "isShowPerfectPersonalInfoDlg-show = " + show);
        return show;
    }

    private void showPerfectUserDialog(boolean isShowAnim) {
        if (newUserGift == null) {
            showPerfectPersonalInfoDlg();
        } else {
            showGiftDialog(TTNewUserDialog.TYPE_NO_COMPLETE, isShowAnim);
        }
    }

    /**
     * 显示完善个人信息dialog
     */
    private void showPerfectPersonalInfoDlg() {
        LogUtils.eTag(TAG, "showPerfectPersonalInfoDlg()-isVisible = " + isVisible());
        if (!isVisible()) {
            reshowType = RESHOW_TYPE_PERFECT;
            return;
        }
        reshowType = RESHOW_TYPE_NULL;
        mPerfectPersonalInfoDialog.setOnPerfectPersonalDismissListener(new PerfectPersonalInfoDialog.OnPerfectPersonalDismissListener() {
            @Override
            public void OnPerfectPersonalDismiss() {
//                 voiceSearch(true, showVoiceSearchDlg, 1);
            }
        });
        mPerfectPersonalInfoDialog.show(getChildFragmentManager(), "AvatarSettingGuideDlg");
    }

    /**
     * 设置广场显示用户最大数量和礼包最大数量
     */
    private void setMaxMarkerCount() {
        try {
            if (mMarkerHelper != null) {
                SquareConfigInfo userConfigInfo = getConfig(Constant.SquareConfig.SQUARE_GIFT_USER_DISPLAY_SIZE);
                SquareConfigInfo giftConfigInfo = getConfig(Constant.SquareConfig.SQUARE_GIFT_GIFT_DISPLAY_SIZE);
                SquareConfigInfo giftUserConfigInfo = getConfig(Constant.SquareConfig.SQUARE_GIFT_SERVICE_SIZE);
                if (userConfigInfo != null) {
                    mMarkerHelper.setMaxUserMarkerCount(Integer.parseInt(userConfigInfo.keyValue));
                }
                if (giftConfigInfo != null) {
                    mMarkerHelper.setMaxGiftMarkerCount(Integer.parseInt(giftConfigInfo.keyValue));
                }
                if (giftUserConfigInfo != null) {
                    String value = giftUserConfigInfo.keyValue;
                    if (!TextUtils.isEmpty(value)) {
                        if (value.contains(",")) {
                            String[] values = value.split(",");
                            mMarkerHelper.setMaxRabbitMarkerCount(Integer.parseInt(values[1]));
                        }
                    }
                }
            }
        } catch (NumberFormatException e) {
            e.printStackTrace();
        }

    }


    private void showGiftRecvListData(GiftRecvListReq data, String msg) {
        Loger.e(TAG, "showGiftRecvListData()......");
        if (data == null) {
            mFlMessage.setVisibility(View.GONE);
            return;
        }
        if (data.result == null || data.result.size() == 0) {
            mFlMessage.setVisibility(View.GONE);
            return;
        }

        showGiftRevData(data.result.get(0));

        mAvatarAnimHelper.startAnim(data.result);

       /* mSquareMessageAdapter.add(data.result);
        mSquareMessageAdapter.notifyDataSetChanged();
        mFlMessage.setVisibility(View.VISIBLE);

        mRvMessage.smoothScrollToPosition(mSquareMessageAdapter.getItemCount());

        MainHandler.get().sendEmptyMessageDelayed(HIDE_GIFT_RECY_RV,4000);*/

        MainHandler.get().removeMessages(HIDE_GIFT_RECY_RV);

        sendDelayedRequst(getConfig(Constant.SquareConfig.SQUARE_GIFT_RECV_RECORD_QUERY_INTERVAL), REQUEST_GIFT_RECV_LIST);
        /*if (giftControl != null) {
            giftControl.loadGift(data.result);
        }*/

    }


    @Override
    public void showAnnouncementData(final AnnouncementReq data, String msg) {
        Loger.e(TAG, "showAnnouncementData()......");
        if (mActivity == null) return;
        List<CharSequence> list = new ArrayList<>();

        if (data == null) {
            mLlNotify.setVisibility(View.GONE);
            mMvNotify.startWithList(list);
            return;
        }
        if (data.result == null) {
            mLlNotify.setVisibility(View.GONE);
            mMvNotify.startWithList(list);
            return;
        }
        if (data.result.size() == 0) {
            mLlNotify.setVisibility(View.GONE);
            mMvNotify.startWithList(list);
            return;
        }

        for (AnnouncementData info : data.result) {
            list.add(info.name);
        }
        mMvNotify.startWithList(list);
        mMvNotify.setOnItemClickListener(new MarqueeView.OnItemClickListener() {
            @Override
            public void onItemClick(int position, TextView textView) {
                if (data.result != null && position < data.result.size() && !TextUtils.isEmpty(data.result.get(position).content)) {
                    TTNoticeActivity.start(getActivity(), data.result.get(position));
                }
            }
        });
        if (isFlyPlaying || isShowAdvAndNotify()) return;
        showAdvAndNotify();
    }


    @Override
    public void showStickVideoInfoTop5Data(final StickVideoInfoTop5Req data, String msg) {
        if (data == null) return;
        if (data.result == null) return;
        if (data.result.data == null) return;
        if (data.result.data.size() == 0) return;
//        mIsHomeHeadlines.setDatas(data.result.data);
//        mIsHomeHeadlines.resumePlay();

        mIsHomeHeadlines.startWithList(data.result.data);
        mIsHomeHeadlines.setOnItemClickListener(new SquareHeadlineMarqueeView.OnItemClickListener() {
            @Override
            public void onItemClick(int position, RoundRectImageView imageView) {
                if (data.result == null || data.result.data == null) return;
                position = position - 1;
                if (position < 0) position = data.result.data.size() - 1;
                if (position < data.result.data.size()) {
                    TTPlayVideoActivity.start(mActivity, TTPlayVideoActivity.TYPE_OTHER,
                            1, WebConfig.PERSONAL_VIDEO_PAGE_SIZE, mIsHomeHeadlines.getMessages(), position);

                    getContext().sendBroadcast(new Intent(BroadcastAction.ACTION_SWITCH_TT_MAIN));
                }
            }
        });
    }

    /**
     * 滚动到底部
     */
    private void smoothScrollMessageRvToBottom() {
        if (!isAdded()) return;
        if (mRvMessage == null) return;
        if (mSquareMessageAdapter == null) return;
        if (mSquareMessageAdapter.getItemCount() == 0) return;

        mRvMessage.smoothScrollToPosition(mSquareMessageAdapter.getItemCount());
    }

    @Override
    public void addRequestVideoSquareCount() {
        requestVideoSquareCount++;
    }

    private void retrySendVideoSquareRequest() {
        Loger.e(TAG, "retrySendVideoSquareRequest()-requestVideoSquareCount = " + requestVideoSquareCount);
        if (requestVideoSquareCount >= 3) {
            showSquareLoadDataFailedDlg();
        } else {
            MainHandler.get().removeMessages(REFRESH_VIDEO_SQUARE);
            MainHandler.get().sendEmptyMessageDelayed(REFRESH_VIDEO_SQUARE, 2000);
        }
    }


    @Override
    public void showVideoSquareData(VideoSquareReq data, String msg) {
        if (mActivity == null) return;
        Loger.e(TAG, "showVideoSquareData()......");
        if (data == null) {
            LogUtils.eTag("DialogProcess", "为获取到广场数据，重新获取");
            retrySendVideoSquareRequest();
            return;
        }
        if (data.result == null) {
            LogUtils.eTag("DialogProcess", "为获取到广场数据，重新获取");
            retrySendVideoSquareRequest();
            return;
        }

        requestVideoSquareCount = 0;

        List<IClusterItem> clusterItems = new ArrayList<>();
        //添加用户marker数据
        if (data.result.userList != null && data.result.userList.size() > 0) {
            for (int i = 0; i < data.result.userList.size(); i++) {
                double latitude = data.result.userList.get(i).latude;
                double longitude = data.result.userList.get(i).lotude;
                LatLng latLng = new LatLng(latitude, longitude);
                if (Math.abs(latitude) == 0 && Math.abs(longitude) == 0) {
                    latLng = new LatLng(data.result.userList.get(i).latitude, data.result.userList.get(i).longitude);
                }
                MarkerInfo info = new MarkerInfo();
                info.markerType = Constant.MarkerType.USER;
                info.videoSquareInfo = data.result.userList.get(i);
                clusterItems.add(new Cluster(latLng, MarkerViewUtil.getIconRes(info), info));
            }
        }
        //添加礼品marker数据
        if (data.result.giftList != null && data.result.giftList.size() > 0) {
            for (GiftInfo item : data.result.giftList) {
                LatLng latLng = new LatLng(item.latitude, item.longitude);
                MarkerInfo info = new MarkerInfo();
                info.markerType = Constant.MarkerType.GIFT;
                info.giftInfo = item;
                clusterItems.add(new Cluster(latLng, MarkerViewUtil.getIconRes(info), info));
            }
        }

        //添加新开门店marker数据
        if (data.result.openNewShopList != null && data.result.openNewShopList.size() > 0) {
            for (ShopNewInfo item : data.result.openNewShopList) {
                LatLng latLng = new LatLng(item.latitude, item.longitude);
                MarkerInfo info = new MarkerInfo();
                info.markerType = Constant.MarkerType.SHOP_NEW;
                info.shopNewInfo = item;
                clusterItems.add(new Cluster(latLng, MarkerViewUtil.getIconRes(info), info));
            }
        }

        int userGiftCount = mMarkerHelper.getUserMarkerCount();
        userGiftCount += mMarkerHelper.getGiftMarkerCount();
        if (data.result.userList != null && data.result.userList.size() > 0) {
            userGiftCount += data.result.userList.size();
        }
        if (data.result.giftList != null && data.result.giftList.size() > 0) {
            userGiftCount += data.result.giftList.size();
        }
        Loger.e(TAG, "showVideoSquareData()......userGiftCount = " + userGiftCount);

        SquareConfigInfo giftUserConfigInfo = getConfig(Constant.SquareConfig.SQUARE_GIFT_SERVICE_SIZE);
        if (giftUserConfigInfo != null) {
            String value = giftUserConfigInfo.keyValue;
            if (!TextUtils.isEmpty(value)) {
                if (value.contains(",")) {
                    String[] values = value.split(",");
                    userGiftMarkerCount = Integer.parseInt(values[0]);
                }
            }
        }
        Loger.e(TAG, "showVideoSquareData()......userGiftMarkerCount = " + userGiftMarkerCount);
        if (userGiftCount < userGiftMarkerCount) {
            //添加兔子marker数据
            if (data.result.rabbitList != null && data.result.rabbitList.size() > 0) {
                Loger.e(TAG, "showVideoSquareData()......rabbitList.size() = " + data.result.rabbitList.size());
                for (RabbitInfo item : data.result.rabbitList) {
                    MarkerInfo info = new MarkerInfo();
                    info.markerType = Constant.MarkerType.RABBIT;
                    info.rabbitInfo = item;
                    clusterItems.add(new Cluster(getRabbitLatLng(), MarkerViewUtil.getIconRes(info), info));
                }
            }
        }

        mMarkerHelper.sendRequestWithParms(MarkerHelper.ADD_MARKER, clusterItems);

        SquareConfigInfo lessPersonConfigInfo = getConfig(Constant.SquareConfig.SQUARE_LESS_PERSON_SIZE);
        if (lessPersonConfigInfo != null) {
            int lessPersionCount = Integer.parseInt(lessPersonConfigInfo.keyValue);
            mMarkerHelper.setLessPersonCount(lessPersionCount);
            Loger.e(TAG, "showVideoSquareData()......lessPersionCount = " + lessPersionCount);
        }
    }

    @Override
    public void showSquareShopData(SquareShopReq data, String msg) {
        Loger.e(TAG, "showSquareShopData()......");
        if (data == null) {
            return;
        }
        if (data.result == null) {
            return;
        }

        List<IClusterItem> clusterItems = new ArrayList<>();

        //添加县marker数据
        if (data.result.countyList != null && data.result.countyList.size() > 0) {
            for (CountyInfo item : data.result.countyList) {
                LatLng latLng = new LatLng(item.latitude, item.longitude);
                MarkerInfo info = new MarkerInfo();
                info.markerType = Constant.MarkerType.COUNTY;
                info.countyInfo = item;
                clusterItems.add(new Cluster(latLng, MarkerViewUtil.getIconRes(info), info));
            }
        }

        //添加镇marker数据
        if (data.result.townsList != null && data.result.townsList.size() > 0) {
            for (TownInfo item : data.result.townsList) {
                LatLng latLng = new LatLng(item.latitude, item.longitude);
                MarkerInfo info = new MarkerInfo();
                info.markerType = Constant.MarkerType.TOWN;
                info.townInfo = item;
                clusterItems.add(new Cluster(latLng, MarkerViewUtil.getIconRes(info), info));
            }
        }

        //添加村marker数据
        if (data.result.villageList != null && data.result.villageList.size() > 0) {
            for (VillageInfo item : data.result.villageList) {
                LatLng latLng = new LatLng(item.latitude, item.longitude);
                MarkerInfo info = new MarkerInfo();
                info.markerType = Constant.MarkerType.VILLAGE;
                info.villageInfo = item;
                clusterItems.add(new Cluster(latLng, MarkerViewUtil.getIconRes(info), info));
            }
        }

        if (mMapMode == SquareMoreDialog.MAP_SHOP_MODE || mMapMode == SquareMoreDialog.MAP_ALL_MODE) {
            //添加门店marker数据
            if (data.result.shopList != null && data.result.shopList.size() > 0) {
                for (ShopInfo item : data.result.shopList) {
                    LatLng latLng = new LatLng(item.latitude, item.longitude);
                    MarkerInfo info = new MarkerInfo();
                    info.markerType = Constant.MarkerType.SHOP;
                    info.shopInfo = item;
                    clusterItems.add(new Cluster(latLng, MarkerViewUtil.getIconRes(info), info));
                }
            }
            //添加分销网点marker数据
            if (data.result.distributionPointList != null && data.result.distributionPointList.size() > 0) {
                for (DistributionPointInfo item : data.result.distributionPointList) {
                    if (item.isDense == 1) {
                        showShareShopMoreDlg = true;
                    }
                    LatLng latLng = new LatLng(item.latitude, item.longitude);

                    //自己的分销网点单独处理方便后面独立刷新
                    if (item.userId == TTConfig.getUserIdInt()) {
                        MarkerInfo info = new MarkerInfo();
                        info.markerType = Constant.MarkerType.MINE_DISTRIBUTION_POINT;
                        info.mineDistributionPointInfo = item;

                        clusterItems.add(new Cluster(latLng, MarkerViewUtil.getIconRes(info), info));
                    } else {
                        MarkerInfo info = new MarkerInfo();
                        info.markerType = Constant.MarkerType.DISTRIBUTION_POINT;
                        info.distributionPointInfo = item;
                        clusterItems.add(new Cluster(latLng, MarkerViewUtil.getIconRes(info), info));
                    }
                }
            }
        }

        mIvSquareShopMore.setVisibility(showShareShopMoreDlg? View.VISIBLE : View.GONE);

        mMarkerHelper.sendRequestWithParms(MarkerHelper.ADD_MARKER, clusterItems);
    }


    @Override
    public void showLoadingDialog() {
        if (mLoadingDialog != null)
            mLoadingDialog.show();
    }

    @Override
    public void hideLoadingDialog() {
        if (mLoadingDialog != null)
            mLoadingDialog.dismiss();
    }


    private void showSquareAdData(SquareAdReq data, String msg) {
        if (mActivity == null) return;
        if (data == null) return;
        advList = data.result;
        if (isFlyPlaying || isShowAdvAndNotify()) return;
        showAdvAndNotify();
    }


    public void showFindUserInSquareData(List<SearchUserResultInfo> datas) {
        Loger.e(TAG, "showFindUserInSquareData()......");
        if (mMarkerHelper == null) {
            Loger.e(TAG, "showFindUserInSquareData()......mMarkerHelper == null");
            return;
        }
        //添加新开门店marker数据
        List<IClusterItem> clusterItems = new ArrayList<>();
        if (datas != null && datas.size() > 0) {
            for (SearchUserResultInfo item : datas) {
                final LatLng latLng = new LatLng(Double.parseDouble(item.latitude), Double.parseDouble(item.longitude));
                aMap.moveCamera(CameraUpdateFactory.zoomTo(searchLevel));
                moveToLocation(getOffsetYCenterPoint(latLng,true),true);
                VideoSquareInfo info = new VideoSquareInfo();
                info.searchUserToSquareInfo(item);
                info.Zindex = 14f;
                if (info.latitude!=0 && info.longitude!=0){
                    MarkerInfo marker = new MarkerInfo();
                    marker.markerType = Constant.MarkerType.USER;
                    marker.videoSquareInfo = info;
                    Loger.e(TAG,"showFindUserInSquareData()......添加搜索用户");
                    clusterItems.add(new Cluster(latLng, MarkerViewUtil.getIconRes(marker), marker));
                }
            }
            mMarkerHelper.sendRequestWithParmsDelayed(MarkerHelper.ADD_MARKER, clusterItems);

            if (datas.get(0).setPrivacy == 1) {
                ToastUtils.show(mActivity, getString(R.string.user_turned_on_privacy_settings));
                return;
            }
            if (!"0".equals(datas.get(0).userId)) {
                try {
                    SquareUserInfoDialog squareUserInfoDialog = new SquareUserInfoDialog();
                    squareUserInfoDialog.setFragmentManager(getChildFragmentManager());
                    squareUserInfoDialog.setFollowUserId(Integer.parseInt(datas.get(0).userId));
                    squareUserInfoDialog.show(getChildFragmentManager(), "SquareUserInfoDialog");
                } catch (NumberFormatException e) {
                    e.printStackTrace();
                }
            }
        }
    }


    private void showSquareLoadDataFailedDlg() {
        //如果已经有显示marker就不显示加载失败dialog
        /*if (mMarkerHelper != null) {
            if (mMarkerHelper.getShowClusterCount() > 0) {
                return;
            }
        }

        MainHandler.get().removeMessages(SHOW_LOAD_DATA_FAILED_DLG);
        MainHandler.get().sendEmptyMessageDelayed(SHOW_LOAD_DATA_FAILED_DLG,5 * 1000);*/

        if (isAdded()) {
            requestVideoSquareCount = 0;

            if (mSquareLoadDataFailedDialog != null && isVisible()) {
                if (!mSquareLoadDataFailedDialog.isAdded()) {
                    mSquareLoadDataFailedDialog.show(getChildFragmentManager(), "SquareLoadDataFailedDialog");
                }
            }
        }
    }

    private double formatParm(double input) {
        double formatValue;
        BigDecimal b = new BigDecimal(input);
        return b.setScale(6, BigDecimal.ROUND_HALF_UP).doubleValue();
    }

    private void screenShotAction() {
        String pepepleCountTxt = "";
        SquareConfigInfo info = getConfig(Constant.SquareConfig.SQUARE_GIFT_TOTAL_ONLINE_SWITCH);
        if (info != null) {
            if ("1".equals(info.keyValue)) {
                pepepleCountTxt = mTvPeopleCount.getText().toString();
            }
        }

        SquareShareDialog squareShareDialog = new SquareShareDialog(mActivity, this);
        squareShareDialog.setPepoleCount(pepepleCountTxt);
        squareShareDialog.show();
    }

    public void shotView() {
        LogUtils.eTag(getClass().getSimpleName(), "shotView()......");
        if (mLoadingDialog != null) {
            mLoadingDialog.show();
        }
        if (aMap != null) {
            aMap.getMapScreenShot(this);
        }
    }

    @Override
    public void onClick(View v) {
        if (isShowVoiceAnim) return;
        int id = v.getId();
        if (id == R.id.tv_shake) {
            shakeAction(0);
        } else if (id == R.id.tv_airdrop_gift) {
            if (!TTConfig.hasLogin()) {
                TTConfig.noUserLoginDo(getContext());
                return;
            }

            if (isShowPerfectPersonalInfoDlg()) {
                showPerfectUserDialog(false);
                return;
            }

            TTConfig.isBindPhone(getContext(), new TTBindPhoneStatusListener() {
                @Override
                public void onResult(boolean isBind) {
                    if (isBind) {
                        goAirdropGift();
                    }
                }
            });

        } else if (id == R.id.iv_location) {
            moveToLocation(null,false);
        } else if (id == R.id.tv_share) {
            //广场点击分享按钮埋点
            PSquareActionDataBean<String> bean = new PSquareActionDataBean<>(1, null);
            SensorsUtils.track(bean);
//            shotView();
            screenShotAction();
        } else if (id == R.id.iv_close_notify) {
            mLlNotify.setVisibility(View.GONE);
            mMvNotify.setVisibility(View.GONE);
        } else if (id == R.id.tv_my_gift) {
            if (!TTConfig.hasLogin()) {
                TTConfig.noUserLoginDo(getContext());
                return;
            }
            if (isShowPerfectPersonalInfoDlg()) {
                showPerfectUserDialog(false);
                return;
            }
            MyGiftPackageActivity.start(mActivity, 0);
        } else if (id == R.id.tv_seach) {
            if (isShowPerfectPersonalInfoDlg()) {
                showPerfectUserDialog(false);
                return;
            }
            if (!TTConfig.hasLogin()) {
                TTConfig.noUserLoginDo(getActivity());
                return;
            }
//            ShopCheckInPeopleAct.start(getActivity(),"","","");
//            ShopCheckInRecordingAct.start(getActivity());
            SearchActivity2.startAct(mActivity, SearchActivity2.SEARCH_TYPE_SQUARE);
        } else if (id == R.id.fl_notify_count) {
            if (!TTConfig.hasLogin()) {
                TTConfig.noUserLoginDo(getContext());
                return;
            }
            TTConfig.intentImListAct(mActivity);
        } else if (id == R.id.iv_home) {
            //返回商城主页
            getContext().sendBroadcast(new Intent("switch.main.action"));
            try {
                Class mainActivity = Class.forName("cn.tfb.msshop.ui.main.MainActivity");
                ActivityManager.getActivityManager().finishAllActivityExceptOne(mainActivity);
            } catch (ClassNotFoundException e) {
                e.printStackTrace();
                TTVideoActUtils.exitAll();
            }
        } else if (id == R.id.tv_life) {
//            initSquareStyle(!isOpenNewStyle);
            if (isShowPerfectPersonalInfoDlg()) {
                showPerfectUserDialog(false);
                return;
            }
            openLife(true);
        } else if (id == R.id.iv_hometown) {
            if (isShowPerfectPersonalInfoDlg()) {
                showPerfectUserDialog(false);
                return;
            }
            if (!TTConfig.hasLogin()) {
                TTConfig.noUserLoginDo(getContext());
                return;
            }

            if (TTConfig.userAccount == null){
                squarePresenter.sendCheckBlackRequest(5);
                return;
            }

            if (TTConfig.userAccount.getHeadlineHomeAddress() != null && TTConfig.userAccount.getIsSetAddress() == 1) {
                TTHomeCircleActivity.start(getContext());
            } else {
                showSetTownDialog();
            }
        } else if (id == R.id.iv_voice_search) {

            if (isShowPerfectPersonalInfoDlg()) {
                showPerfectUserDialog(false);
                return;
            }
            LogUtils.eTag("DialogProcess", "点击语言弹窗");
            getVoicePermissionDelayed();
//            voiceSearch(false, true, 2);
        } else if (id == R.id.cv_ad) {
            SquareAdInfo squareAdInfo = (SquareAdInfo) mCvAd.getTag();
            if (squareAdInfo != null) {
                TTConfig.openWebView(mActivity, squareAdInfo.activityUrl, "广告详情");
            }
        } else if (id == R.id.iv_ad_close) {
            mCvAd.setVisibility(View.GONE);
            stopChangeAdvTimer();
        } else if (id == R.id.iv_new_year_action) {
            if (!TTConfig.hasLogin()) {
                TTConfig.noUserLoginDo(getContext());
                return;
            }

            if (TTConfig.userAccount == null){
                squarePresenter.sendCheckBlackRequest(6);
                return;
            }
            showNewYearActionDialog();
        }
//        else if (id == R.id.iv_coupon) {
//            if (!TTConfig.hasLogin()) {
//                TTConfig.noUserLoginDo(getContext());
//                return;
//            }
//            TTConfig.openGetCoupon(getContext());
//        }
        else if (id == R.id.iv_shop_check) {
            if (!TTConfig.hasLogin()) {
                TTConfig.noUserLoginDo(getContext());
                return;
            }
            if (TTConfig.userAccount == null){
                squarePresenter.sendCheckBlackRequest(7);
                return;
            }
            checkShop();

        } else if (id == R.id.iv_click_gift) {
            if (!TTConfig.hasLogin()) {
                TTConfig.noUserLoginDo(getContext());
            }
        } else if (id == R.id.tv_more) {
           showSquareMoreDlg();
        } else if (id == R.id.iv_square_shop_more) {
            if (showShareShopMoreDlg) {
                SquareShopBottomSheetDialog squareShopBottomSheetDialog = new SquareShopBottomSheetDialog(mActivity);
                squareShopBottomSheetDialog.setOnShopItemClickListener(new SquareShopBottomSheetDialog.OnShopItemClickListener() {
                    @Override
                    public void OnShopItemClick(ShopDetailData data) {
                        showSquareStoreInfoDlg(data);
                    }
                });
                squareShopBottomSheetDialog.setAMap(aMap);
                squareShopBottomSheetDialog.show();
            }
        }
    }

    private void showSquareMoreDlg () {
        SquareMoreDialog squareMoreDialog = new SquareMoreDialog(mActivity);
        squareMoreDialog.setOnMapModeListener(new SquareMoreDialog.OnMapModeListener() {
            @Override
            public void OnOnMapMode(int mapMode) {
                mMarkerHelper.sendRequest(MarkerHelper.UPDATE_MINE_MARKER);
                mMapMode = mapMode;
                if (mapMode == SquareMoreDialog.MAP_ALL_MODE) {
                    Loger.e(TAG,"showSquareMoreDlg()....MAP_ALL_MODE");
                    squarePresenter.sendVideoSquareRequest(2);
                    squarePresenter.sendSquareShopRequest(level);
                } else  if (mapMode == SquareMoreDialog.MAP_USER_MODE) {
                    Loger.e(TAG,"showSquareMoreDlg()....MAP_USER_MODE");
                    mMarkerHelper.sendRequest(MarkerHelper.REMOVE_SHOP_MARKER);
                    squarePresenter.sendVideoSquareRequest(2);
                } else  if (mapMode == SquareMoreDialog.MAP_SHOP_MODE) {
                    Loger.e(TAG,"showSquareMoreDlg()....MAP_SHOP_MODE");
                    mMarkerHelper.sendRequest(MarkerHelper.REMOVE_USER_MARKER);
                    squarePresenter.sendSquareShopRequest(level);
                }
            }
        });
        squareMoreDialog.show();
    }

    private void checkShop(){
        if (TTConfig.userAccount.getOffLinePointshopId() > 0){
            String url = TTConfig.netType.getType() == TTConstant.NetType.RELEASE.getType() ? TTConstant.TT_CHANNEL_SHOP_UPDATE_RELEASE : TTConstant.TT_CHANNEL_SHOP_UPDATE_DEBUG;
            String encodeUrl = TTConfig.encryptUserInfoIntoURL(getContext(), url);
            TTConfig.openWebView(getContext(), encodeUrl);
        }else {
            if (squareStyleConfigEntity == null || squareStyleConfigEntity.iconConfig == null)
                return;
            String url = null;
            for (SquareIconConfigBean bean : squareStyleConfigEntity.iconConfig) {
                if (bean.name.contains("渠道店")) {
                    url = bean.jumpUrl;
                    break;
                }
            }
            if (TextUtils.isEmpty(url)) return;
            TTConfig.openWebView(getContext(), TTConfig.encryptUserInfoIntoURL(getContext(), url));
        }
    }

    private void goAirdropGift() {
        //广场点击空投送礼按钮
        PSquareActionDataBean<String> bean = new PSquareActionDataBean<>(5, null);
        SensorsUtils.track(bean);

        AirdropGiftActivity.intentStart(mActivity);
    }


    TTNewYearActionDialog mActionDialog;

    private void showNewYearActionDialog() {
        if (isShowPerfectPersonalInfoDlg()) {
            showPerfectUserDialog(false);
            return;
        }
        mActionDialog = new TTNewYearActionDialog();
        mActionDialog.setOnSendDanmakuListener(new TTNewYearActionDialog.OnSendDanmakuListener() {
            @Override
            public void onSendDanmaku(TTDanmakuInfo info) {
                if (mDanmakuView != null) {
                    mDanmakuView.addDanmuka(info);
                }
            }
        });
        mActionDialog.show(getChildFragmentManager(), "TTNewYearActionDialog");
    }

    TTMsgDialog msgDialog;

    private void showSetTownDialog() {
        msgDialog = new TTMsgDialog();
        msgDialog.setConfirmClick("立即去设置", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                TTHomeTownSettingActivity.start(getContext());
                msgDialog.dismiss();
            }
        });
        msgDialog.setMsg("您需要设置家乡地址才能进入家乡圈哦~");
        msgDialog.show(getFragmentManager(), "TTMsgDialog");
    }


    @Override
    public void OnShake() {
        Loger.e(TAG, "OnShake()......");
        shakeAction(1);
    }

    @Override
    public void OnSaveStyleData() {
        stylePath = Environment.getExternalStoragePublicDirectory("custom_config").getPath() + "/style.data";
        setMapCustomStyle();
    }


    @Override
    public void onResume() {
        super.onResume();
        fragmentPuase = false;
        shakeEnable = true;
        Loger.e(TAG, "onResume()......");
        mMvSquare.onResume();
        mMarkerHelper.sendRequest(MarkerHelper.UPDATE_MINE_MARKER);
        if (isVisible()) {
            GiftAnimManage.instant().resume();
        }
        if (reshowType == RESHOW_TYPE_VOICE_PAUSE) {
            LogUtils.eTag("DialogProcess", "onResume");
            getVoicePermissionDelayed();
//            voiceSearch(false, true, 1);
            reshowNewType = RESHOW_TYPE_NULL;
        }


        if (mDanmakuView != null && isVisible())
            mDanmakuView.resume();
        if (isCreate) {
            squarePresenter.sendAnnouncementRequest();
            squarePresenter.sendSquareAdRequest();
            if (isVisible()) {
                boolean isShow = TTConfig.userAccount == null || (TTConfig.userAccount.getSetNewyearBlessing() == 1);
                if (showDanmakuView) {
                    if (!isShow) {
                        showDanmakuView = isShow;
                        if (mDanmakuView != null) {
                            mDanmakuView.stop();
                            mDanmakuView.setVisibility(View.GONE);
                        }
                    } else {
                        if (mDanmakuView != null) {
                            mDanmakuView.resume();
                        }
                    }
                } else {
                    if (isShow) {
                        showDanmakuView = isShow;
                        if (squarePresenter != null)
                            squarePresenter.getDanmakuList();
                        if (mDanmakuView != null) {
                            mDanmakuView.setVisibility(View.VISIBLE);
                        }
                    }
                }
            }
            if (squareStyleConfigEntity == null){
                squarePresenter.getSquareImageConfig();
            }
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        Loger.e(TAG, "onPause()......");
        fragmentPuase = true;
        shakeEnable = false;
        if (mPlayer != null) {
            mPlayer.pause();
        }

        if (showDanmakuView && mDanmakuView != null)
            mDanmakuView.pause();
        mMvSquare.onPause();

        if (mVoiceSearchDialog != null && mVoiceSearchDialog.getDialog() != null && mVoiceSearchDialog.getDialog().isShowing()) {
            reshowType = RESHOW_TYPE_VOICE_PAUSE;
        }
        GiftAnimManage.instant().pause();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        Loger.e(TAG, "onDestroyView()......");
        MainHandler.get().unregister(this);
        LocationUtils.getInstance(mActivity).removeLocationUpdatesListener();
        ShakeManager.with(mActivity).cancel();
        GiftAnimManage.instant().clear();
        stopChangeAdvTimer();
        if (mMarkerHelper != null) {
            mMarkerHelper.onDestroy();
        }
        if (mAMapStyleHelper != null) {
            mAMapStyleHelper.onDestroy();
            mAMapStyleHelper = null;
        }
        if (mPlayer != null) {
            mPlayer.stop();
            mPlayer = null;
        }


        if (mLoadingDialog != null) {
            mLoadingDialog.dismiss();
            mLoadingDialog = null;
        }

        if (messageCountBroadcastReceiver != null && mActivity != null) {
            mActivity.unregisterReceiver(messageCountBroadcastReceiver);
        }
        if (aMap != null) {
            aMap.clear();
        }
        mMvSquare.onDestroy();
        if (mAvatarAnimHelper != null) {
            mAvatarAnimHelper.onDestory();
            mAvatarAnimHelper = null;
        }

        //销毁监听
        if (mBroadcastReceiver != null) {
            getActivity().unregisterReceiver(mBroadcastReceiver);
        }
        if (squarePresenter != null)
            squarePresenter.destory();
    }

    /**
     * 触发获取广场头像数据
     *
     * @param shakeType
     */
    private void shakeAction(int shakeType) {
        if (!shakeEnable) return;
        getLocationPermission(shakeType + 1);

        Loger.e(TAG, "shakeAction-sendSquareShopRequest()......shakeType = " + shakeType);

        squarePresenter.sendSquareShopRequest(level);
    }


    @Override
    public void onCameraChange(CameraPosition cameraPosition) {
    }

    @Override
    public void onCameraChangeFinish(CameraPosition cameraPosition) {
        Loger.e(TAG, "onCameraChangeFinish()......");
        mMarkerHelper.onCameraChangeFinish(cameraPosition);
        level = cameraPosition.zoom;
        getVisiblePoint();
        LogUtils.eTag("DialogProcess", "地图移动结束");
        /*float levelTemp = cameraPosition.zoom;
        if (levelTemp == level) {//地图有缩放（地图缩放不请求新数据）
            Loger.e(TAG,"onCameraChangeFinish()......levelTemp = " + levelTemp);
        }
        level = levelTemp;*/
        if (isInit) {
            LogUtils.eTag("DialogProcess", "获取广场数据");
            shakeAction(2);
        }

    }

    @Override
    public void onMapLoaded() {
        Loger.e(TAG, "onMapLoaded()......");
        //中国地图中心坐标
        LatLng centerMarker = new LatLng(defaultLatitude, defaultLongitude);
        //设置中心点和缩放比例
        aMap.moveCamera(CameraUpdateFactory.changeLatLng(centerMarker));
        aMap.moveCamera(CameraUpdateFactory.zoomTo(defaultLevel));

        setMapCustomStyle();
        mMarkerHelper.sendRequest(MarkerHelper.UPDATE_MINE_MARKER);
    }

    @Override
    public boolean onMarkerClick(Marker marker) {
        return onMarkerClickAction(marker);
    }

    private void showMoreUser(List<Cluster> clusterList) {
        mSquareUserAdapter.clear();
        mSquareUserAdapter.notifyDataSetChanged();

        userClusterList.clear();
        if (clusterList != null && clusterList.size() > 0) {
            userClusterList.addAll(clusterList);
        }

        /*if (mRvNavMenu != null) {
            mRvNavMenu.stopScroll();
        }
        Loger.e(TAG, "showMoreUser-clusterList.size() = " + clusterList.size());
        if (clusterList == null && clusterList.size() == 0) {
            mSquareUserAdapter.clear();
            mSquareUserAdapter.notifyDataSetChanged();
            return;
        }
        mSquareUserAdapter.clear();
        mSquareUserAdapter.add(clusterList);
        mSquareUserAdapter.notifyDataSetChanged();*/
        openUserDrawer();
    }

    /**
     * 获取屏幕四个角的经纬度坐标(同getVisiblePoint方法获取结果一致)
     *
     * @return
     */
    public LatLng getMapPoint(final int type) {
        int left = mMvSquare.getLeft();
        int top = mMvSquare.getTop();
        int right = mMvSquare.getRight();
        int bottom = mMvSquare.getBottom();
        int x = 0;
        int y = 0;
        // 获得屏幕左上角位置
        if (type == 0) {//左上角
            x = (int) (mMvSquare.getX());
            y = (int) (mMvSquare.getY());

        } else if (type == 1) {//右上角
            x = (int) (mMvSquare.getX() + (right - left));
            y = (int) (mMvSquare.getY());
        } else if (type == 2) {//左下角
            x = (int) (mMvSquare.getX());
            y = (int) (mMvSquare.getY() + (bottom - top));
        } else if (type == 3) {//右下角
            x = (int) (mMvSquare.getX() + (right - left));
            y = (int) (mMvSquare.getY() + (bottom - top));
        }

        Projection projection = aMap.getProjection();
        LatLng pt = projection.fromScreenLocation(new Point(x, y));
        Loger.e(TAG, type + "-getMapPoint()-latitude = " + pt.latitude);
        Loger.e(TAG, type + "-getMapPoint()-longitude = " + pt.longitude);

        return pt;
    }

    /**
     * 获取高德 地图可视区域四角经纬度
     *
     * @return
     */
    @Override
    public VisibleRegion getVisiblePoint() {
        if (aMap == null) return null;
        VisibleRegion visibleRegion = aMap.getProjection().getVisibleRegion();
        if (visibleRegion == null) return null;

        farLeft = visibleRegion.farLeft; //可视区域的左上角。
        farRight = visibleRegion.farRight; //可视区域的右上角。
        nearLeft = visibleRegion.nearLeft; //可视区域的左下角。
        nearRight = visibleRegion.nearRight; //可视区域的右下角。
        return visibleRegion;
    }

    /**
     * by moos on 2017/09/05
     * 获取屏幕中心的经纬度坐标
     * offsetY y轴偏移距离
     * @return
     */
    public LatLng getMapCenterPoint() {
        int left = mMvSquare.getLeft();
        int top = mMvSquare.getTop();
        int right = mMvSquare.getRight();
        int bottom = mMvSquare.getBottom();
        // 获得屏幕点击的位置
        int x = (int) (mMvSquare.getX() + (right - left) / 2);
        int y = (int) (mMvSquare.getY() + (bottom - top) / 2);
        Projection projection = aMap.getProjection();
        LatLng pt = projection.fromScreenLocation(new Point(x, y));
        Loger.e(TAG, "getMapCenterPoint()-pt.latitude = " + pt.latitude);
        Loger.e(TAG, "getMapCenterPoint()-pt.longitude = " + pt.longitude);
        return pt;
    }

    /**
     * 设置自定义地图样式
     */
    private void setMapCustomStyle() {
        if (TextUtils.isEmpty(stylePath)) {
            Loger.e(TAG, "setMapCustomStyle-stylePath is empty!");
            return;
        }
        File file = new File(stylePath);
        if (file.exists()) {
            Loger.e(TAG, "setMapCustomStyle-stylePath = " + stylePath);
            if (aMap != null) {
                CustomMapStyleOptions options = new CustomMapStyleOptions();
                options.setEnable(true);
                options.setStyleDataPath(stylePath);
                aMap.setCustomMapStyle(options);
            } else {
                Loger.e(TAG, "setMapCustomStyle-aMap == null");
            }
        } else {
            Loger.e(TAG, "setMapCustomStyle-style.data not in sdcard");
        }
    }

    @Override
    public void playTipVoice(String fileName) {
        if (mActivity == null) return;
        try {
            AssetFileDescriptor fd = mActivity.getAssets().openFd(fileName);
            mPlayer.playUrl(fd, false);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void clearMarker() {
        if (mMarkerHelper != null)
            mMarkerHelper.clearMarker();
    }

    @Override
    public void onDanmakuListResult(List<TTDanmakuInfo> list) {
        if (list != null) {
            mDanmakuView.setDanmukaList(list);
            mDanmakuView.start();
        }
    }

    @Override
    public void onSquareStyleConfigResult(SquareConfigEntity entity) {
        this.squareStyleConfigEntity = entity;
        if (entity.iconConfig != null) {
            for (SquareIconConfigBean bean : entity.iconConfig) {
                if (bean.name.contains("孔明灯")) {
                    showDanmakuView = TTConfig.userAccount == null || (TTConfig.userAccount.getSetNewyearBlessing() == 1);
                    if ("1".equals(bean.isShow)) {
                        TTConfig.danmakuFunctionOpen = true;
                        mDanmakuView.setVisibility(showDanmakuView ? View.VISIBLE : View.GONE);
                        mIvNewYearAction.setVisibility(View.VISIBLE);
                        Glide.with(getContext()).load(bean.imgUrl).diskCacheStrategy(DiskCacheStrategy.ALL).into(mIvNewYearAction);
                        if (showDanmakuView)
                            squarePresenter.getDanmakuList();
                    } else {
                        TTConfig.danmakuFunctionOpen = false;
                        mDanmakuView.setVisibility(View.GONE);
                        mIvNewYearAction.setVisibility(View.GONE);
                    }
                } else if (bean.name.contains("渠道店入驻")) {
                    mIvshopChcek.setVisibility("1".equals(bean.isShow) ? View.VISIBLE : View.GONE);
                    if ("1".equals(bean.isShow)) {
                        Glide.with(getContext()).load(bean.imgUrl).diskCacheStrategy(DiskCacheStrategy.ALL).into(mIvshopChcek);
                    }
                }
                /*else if (bean.name.contains("优惠券")) {
                    mIvCoupon.setVisibility("1".equals(bean.isShow) ? View.VISIBLE : View.GONE);
                    if ("1".equals(bean.isShow)) {
                        Glide.with(getContext()).load(bean.imgUrl).diskCacheStrategy(DiskCacheStrategy.ALL).into(mIvCoupon);
                    }
                }*/
            }
        }

        if (entity.styleConfig != null) {
            for (SquareStyleConfigBean squareStyleConfigBean : entity.styleConfig) {
                if ("square_style".equals(squareStyleConfigBean.sign)) {
                    boolean newYearStyle = SharePreferencesUtil.getBoolean(getContext(), Constant.SQUARE_NEW_YEAR_STYLE_KEY, false);
                    boolean open = "2".equals(squareStyleConfigBean.value);
                    if (newYearStyle != open) {
                        initSquareStyle(open);
                        SharePreferencesUtil.putBoolean(getContext(), Constant.SQUARE_NEW_YEAR_STYLE_KEY, open);
                    }
                } else if ("square_fly".equals(squareStyleConfigBean.sign)) {
                    //飞机样式
                    boolean newYearStyle = SharePreferencesUtil.getBoolean(getContext(), Constant.SQUARE_FLY_NEW_YEAR_STYLE_KEY, false);
                    boolean open = "2".equals(squareStyleConfigBean.value);
                    if (newYearStyle != open) {
                        SharePreferencesUtil.putBoolean(getContext(), Constant.SQUARE_FLY_NEW_YEAR_STYLE_KEY, open);
                        GiftAnimManage.instant().changeFlyStyle();
                    }
                }
            }
        }
    }

    @Override
    public void onMapScreenShot(Bitmap bitmap) {

    }

    @Override
    public void onMapScreenShot(Bitmap bitmap, int i) {
//        Bitmap bm = ShotUtil.getMapAndViewScreenShot(bitmap, (ViewGroup) rootView,mMvSquare,mViewTop,mIvShare,mTvPeopleCount);
        Bitmap bm = ShotUtil.getMapAndViewScreenShot(bitmap, (ViewGroup) rootView, mMvSquare, mControlLayout);
        if (mLoadingDialog != null) {
            mLoadingDialog.dismiss();
        }

        if (mOnSquareScreenShotListener != null) {
            mOnSquareScreenShotListener.OnSquareScreenShot(bm);
        }

    }

    @Override
    public void OnGiftRecvList(GiftRecvListReq data, String msg) {
        if (mActivity == null) return;

        showGiftRecvListData(data, msg);
    }

    @Override
    public void onMapLongClick(LatLng latLng) {
        if (isShowPerfectPersonalInfoDlg()) {
            showPerfectUserDialog(false);
            return;
        }
        AirdropGiftActivity.intentStart(mActivity, latLng.longitude, latLng.latitude, level);
    }

    @Override
    public void OnSquareConfig(SquareConfigReq data, String msg) {
        if (data == null) {
            if (requestSquareConfigCount < 3) {
                MainHandler.get().removeMessages(REQUEST_SQUARE_CONFIG);
                MainHandler.get().sendEmptyMessageDelayed(REQUEST_SQUARE_CONFIG, 3000);
                requestSquareConfigCount++;
            }
            return;
        }
        if (data.result == null || data.result.size() == 0) {
            if (requestSquareConfigCount < 3) {
                MainHandler.get().removeMessages(REQUEST_SQUARE_CONFIG);
                MainHandler.get().sendEmptyMessageDelayed(REQUEST_SQUARE_CONFIG, 3000);
                requestSquareConfigCount++;
            }
            return;
        }
        for (SquareConfigInfo info : data.result) {
            configMap.put(info.keyName, info);
        }
        setMaxMarkerCount();
//        shakeAction(2);
        squarePresenter.sendGiftRecvListRequest();
        SquareConfigInfo info = getConfig(Constant.SquareConfig.SQUARE_GIFT_TOTAL_ONLINE_SWITCH);
        if ("1".equals(info.keyValue)) {
            mTvPeopleCount.setVisibility(View.VISIBLE);
            squarePresenter.sendSquareOnlineCountRequest();
        } else {
            mTvPeopleCount.setVisibility(View.GONE);
        }
        GiftAnimManage.instant().initSetting(configMap);
        GiftAnimManage.instant().start();
    }

    @Override
    public void OnSquareOnlineCount(SquareOnlineCountReq data, String msg) {
        if (mActivity == null) return;
        if (data == null) {
            return;
        }
        if (data.result == null) {
            return;
        }
        mTvPeopleCount.setText(data.result.maidanOnlineCount);
        sendDelayedRequst(getConfig(Constant.SquareConfig.SQUARE_GIFT_TOTAL_ONLINE_QUERY_INTERVAL), REQUEST_ONLINE_COUNT);
    }

    /**
     * @param key squareGiftPlainSwitch 广场礼包飞机开关:1 开：0:关闭
     *            squareGiftRecvRecordSwitch 广场礼包领取记录开关:1 开：0:关闭
     *            squareGiftTotalOnlineSwitch 广场礼包在线人数开关:1 开：0:关闭
     *            squareGiiftPlainPlayInterval 广场飞机动画间的间隔（秒）
     *            squareGiiftPlainQueryInterval 广场飞机两次请求间的最小间隔时间（秒）
     *            squareGiiftRecvRecordQueryInterval 广场跑马灯两次请求间的最小隔时间（秒）
     *            squareGiiftTotalOnlineQueryInterval 广场总人数两次请求间的最小隔时间（秒）
     * @return
     */
    public SquareConfigInfo getConfig(String key) {
        LogUtils.eTag(TAG, "OnSquareConfig-key = " + key);
        SquareConfigInfo config = configMap.get(key);
        if (config != null) {
            Loger.e(TAG, "OnSquareConfig-keyName = " + config.keyName);
            Loger.e(TAG, "OnSquareConfig-keyValue = " + config.keyValue);
            Loger.e(TAG, "OnSquareConfig-returnFront = " + config.returnFront);
            Loger.e(TAG, "OnSquareConfig-rmk = " + config.rmk);
            Loger.e(TAG, "OnSquareConfig-groupName = " + config.groupName);
        }
        return config;
    }

    private void sendDelayedRequst(SquareConfigInfo info, int msg) {
        MainHandler.get().removeMessages(msg);
        if (info != null) {
            int delayTime = Integer.parseInt(info.keyValue) * 1000;
            MainHandler.get().sendEmptyMessageDelayed(msg, delayTime);
        }
    }

    @Override
    public void handleMainMessage(Message message) {
        if (mActivity == null) return;
        switch (message.what) {
            case REQUEST_GIFT_RECV_LIST:
                squarePresenter.sendGiftRecvListRequest();
                break;
            case REQUEST_SQUARE_CONFIG:
                squarePresenter.sendSquareConfigRequest();
                break;
            case HIDE_GIFT_RECY_RV:
                if (mFlMessage != null) {
                    mFlMessage.setVisibility(View.GONE);
                }
                break;
            case REQUEST_ONLINE_COUNT:
                squarePresenter.sendSquareOnlineCountRequest();
                break;
            case SHOW_LOAD_DATA_FAILED_DLG:
                if (isAdded() && isVisible()) {
                    SquareLoadDataFailedDialog squareLoadDataFailedDialog = new SquareLoadDataFailedDialog();
                    squareLoadDataFailedDialog.setOnRetryLoadListener(this);
                    squareLoadDataFailedDialog.show(getChildFragmentManager(), "SquareLoadDataFailedDialog");
                }
                break;
            case REFRESH_DRAWER_DATA:
                if (userClusterList == null && userClusterList.size() == 0) {
                    mSquareUserAdapter.clear();
                    mSquareUserAdapter.notifyDataSetChanged();
                    return;
                }
                mSquareUserAdapter.clear();
                mSquareUserAdapter.add(userClusterList);
                mSquareUserAdapter.notifyDataSetChanged();
                break;
            case REFRESH_VIDEO_SQUARE:
                LogUtils.eTag("DialogProcess", "刷新广场数据");
                shakeAction(2);
                break;
        }
    }

    @Override
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        Cluster cluster = mSquareUserAdapter.getItem(position);
        if (cluster != null) {
            if (cluster.getMarkerInfo() != null) {
                if (cluster.getMarkerInfo().videoSquareInfo != null) {

                    //广场点击用户头像埋点
                    Map map = new HashMap();
                    map.put("SquareMan", new PSquareClickUserActionBean(cluster.getMarkerInfo().videoSquareInfo));
                    PSquareActionDataBean<Map> bean = new PSquareActionDataBean<>(2, map);
                    SensorsUtils.track(bean);

                    if (cluster.getMarkerInfo().videoSquareInfo.userId == TTConfig.getUserIdInt()) {
                        MyPageActivity.intentStart(mActivity);
                    } else {
                        OtherPageActivity.intentStart(mActivity, cluster.getMarkerInfo().videoSquareInfo.userId, true);
                    }

                }
            }
        }
    }

    @Override
    public void OnGiftDetail(GiftDetailReq data, String msg) {
        if (mActivity == null) return;
        if (mLoadingDialog != null) {
            mLoadingDialog.dismiss();
        }
        if (data == null) {
            ToastUtils.show(mActivity, msg);
            return;
        }
        if (data.result == null) {
            ToastUtils.show(mActivity, msg);
            return;
        }

        if (data.result.giftType == 1 || data.result.giftType == 2) {
            if (!data.result.isInGiftArea()) {
                ReceiveGiftsFailedDialog receiveGiftsFailedDialog = new ReceiveGiftsFailedDialog();
//                receiveGiftsFailedDialog.setTitle(getString(R.string.not_in_gift_area_title));
//                receiveGiftsFailedDialog.setMessage(getString(R.string.not_in_gift_area_tip));
                receiveGiftsFailedDialog.setTitle("不在礼包领取区域内");
                receiveGiftsFailedDialog.setGiftInfo(data.result);
                receiveGiftsFailedDialog.show(getFragmentManager(), "ReceiveGiftsFailedDialog");
                return;
            }
        }
        GiftInfo info = data.result;
        info.isSquareVideo = true;
        ReceiveGiftsDialog receiveGiftsDialog = new ReceiveGiftsDialog();
        receiveGiftsDialog.setGiftInfo(info);
        receiveGiftsDialog.show(getFragmentManager(), "ReceiveGiftsDialog");
    }

    @Override
    public void OnRetryLoad() {
        initData();
    }

    @Override
    public void onDrawerSlide(View drawerView, float slideOffset) {
        Loger.e(TAG, "onDrawerSlide()......");
    }

    @Override
    public void onDrawerOpened(View drawerView) {
        Loger.e(TAG, "onDrawerOpened()......");
        MainHandler.get().removeMessages(REFRESH_DRAWER_DATA);
        MainHandler.get().sendEmptyMessage(REFRESH_DRAWER_DATA);
    }

    @Override
    public void onDrawerClosed(View drawerView) {
        Loger.e(TAG, "onDrawerClosed()......");
    }

    @Override
    public void onDrawerStateChanged(int newState) {
        Loger.e(TAG, "onDrawerStateChanged()......");
    }

    /**
     * 注册消息数获取广播
     */
    private void registerMsgCountReceiver() {
        if (mActivity == null) return;
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(BroadcastAction.ACTION_MSG_COUNT_ACTION);
        messageCountBroadcastReceiver = new MessageCountBroadcastReceiver();
        mActivity.registerReceiver(messageCountBroadcastReceiver, intentFilter);
    }


    @Override
    public void OnFindUserInSquare(FindUserInSquareReq data, String msg) {
//        showFindUserInSquareData(data,msg);
    }

    @Override
    public void OnSquareAd(SquareAdReq data, String msg) {
        showSquareAdData(data, msg);
    }

    @Override
    public void OnCheckBlack(CheckBlackReq data, String msg, int type) {
        Loger.e(TAG, "OnCheckBlack()......");
        if (mActivity == null) return;
        if (data == null) {
            if (type == 0) {
                getLocationPermission(OPTION_CREATE);
            } else if (type == 2) {
                showDialogProcess();
            }
            ToastUtils.show(mActivity, msg);
            return;
        }
        if (data.result == null) {
            if (type == 0) {
                getLocationPermission(OPTION_CREATE);
            } else if (type == 2) {
                showDialogProcess();
            }
            ToastUtils.show(mActivity, msg);
            return;
        }

        TTConfig.userAccount = data.result;
        TTConfig.setUserHomeTown(data.result.getHeadlineHomeAddress());
        mActivity.sendBroadcast(new Intent(TTConstant.USER_ACCOUNT_CHANGE));

//        showPerfectPersonalInfoDlg(true);
        if (type == 0) {
            getLocationPermission(OPTION_CREATE);
        } else if (type == 2) {
            showDialogProcess();
        }else if (type == 6){
            showNewYearActionDialog();
        }else if (type == 5){
            if (TTConfig.userAccount.getHeadlineHomeAddress() != null && TTConfig.userAccount.getIsSetAddress() == 1) {
                TTHomeCircleActivity.start(getContext());
            } else {
                showSetTownDialog();
            }
        }else if (type == 7){
            checkShop();
        }
        mMarkerHelper.sendRequest(MarkerHelper.UPDATE_MINE_MARKER);
    }

    /**
     * 未读消息数量接受广播
     */
    public class MessageCountBroadcastReceiver extends BroadcastReceiver {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (mActivity == null) return;
            if (mBvNotifyCount == null) return;

            if (null != intent) {
                int data = intent.getIntExtra("data", 0);
                mBvNotifyCount.setText(data + "");
                if (data > 0) {
                    mBvNotifyCount.show();
                } else {
                    mBvNotifyCount.hide();
                }
            }
        }
    }

    @Override
    public void update(Observable observable, Object data) {
        super.update(observable, data);
        /*if (data instanceof Bundle) {
            grantGiftSuccess((Bundle)data);
        }*/
    }

    /**
     * @param marker
     * @return 这里返回 true 地图的infoWindow 会不弹出
     */
    private boolean onMarkerClickAction(final Marker marker) {
        Loger.e(TAG, "onMarkerClickAction()......");
        if (isShowPerfectPersonalInfoDlg()) {
            showPerfectUserDialog(false);
            return false;
        }
        if (marker.getObject() == null) return true;
        Cluster cluster = (Cluster) marker.getObject();
        if (cluster == null) return true;
        if (cluster.getMarkerInfo() == null) return true;

        int markerType = cluster.getMarkerInfo().markerType;
        switch (markerType) {
            case Constant.MarkerType.USER:
            case Constant.MarkerType.ME:
            case Constant.MarkerType.SEACH_USER:
                //如果当前marker有子marker则弹出抽屉显示更多用户marker
                if (cluster.getClusterCount() > 1) {
                    showMoreUser(cluster.getClusterItems());
                    return true;
                }

                //广场点击用户头像埋点
                if (cluster.getMarkerInfo().videoSquareInfo.userId != 0) {
                    Map map = new HashMap();
                    map.put("SquareMan", new PSquareClickUserActionBean(cluster.getMarkerInfo().videoSquareInfo));
                    PSquareActionDataBean<Map> bean = new PSquareActionDataBean<>(2, map);
                    SensorsUtils.track(bean);
                }
                if ("1".equals(cluster.getMarkerInfo().videoSquareInfo.setPrivacy)) {
                    ToastUtils.show(mActivity, getString(R.string.user_turned_on_privacy_settings));
                    return true;
                }
                if (cluster.getMarkerInfo().videoSquareInfo.userId != 0) {
                    SquareUserInfoDialog squareUserInfoDialog = new SquareUserInfoDialog();
                    squareUserInfoDialog.setFragmentManager(getChildFragmentManager());
                    squareUserInfoDialog.setFollowUserVideoSquareInfo(cluster.getMarkerInfo().videoSquareInfo);
                    squareUserInfoDialog.show(getChildFragmentManager(), "SquareUserInfoDialog");
                    moveToLocation(getOffsetYCenterPoint(cluster.getPosition(),false),false);
                    return false;
                }
                break;
            case Constant.MarkerType.GIFT:
                if (!TTConfig.hasLogin()) {
                    TTConfig.noUserLoginDo(getContext());
                    return true;
                }
                if (!PermissionUtils.isGranted(Manifest.permission.ACCESS_FINE_LOCATION)) {
                    getLocationPermission(OPTION_OTHER);
                    return true;
                }

                GiftInfo giftInfo = cluster.getMarkerInfo().giftInfo;

                //广场点击礼包埋点
                Map giftMap = new HashMap();
                giftMap.put("GiftBag", new PGiftInfo(giftInfo));
                PSquareActionDataBean<Map> giftDataBean = new PSquareActionDataBean<>(3, giftMap);
                SensorsUtils.track(giftDataBean);

                squarePresenter.sendGiftDetailRequest(cluster.getMarkerInfo().giftInfo);
                break;
            case Constant.MarkerType.SHOP:

//                SquareStoreInfoDialog squareStoreInfoDialog = new SquareStoreInfoDialog();
                if (cluster.getMarkerInfo().shopInfo != null) {
                    SquareStoreDetailDialog detailDialog = new SquareStoreDetailDialog();
                    detailDialog.setShopId(2,cluster.getMarkerInfo().shopInfo.shopId);
                    detailDialog.show(getChildFragmentManager(),"SquareStoreDetailDialog");
//                    squareStoreInfoDialog.setShopId(cluster.getMarkerInfo().shopInfo.shopId);
                }else{
                    PromptHelper.showToast(getContext(),"店铺不存在");
                }
//                squareStoreInfoDialog.show(getChildFragmentManager(), "SquareStoreInfoDialog");
                break;
            case Constant.MarkerType.SHOP_NEW:
//                SquareStoreInfoDialog squareStoreNewInfoDialog = new SquareStoreInfoDialog();
//                if (cluster.getMarkerInfo().shopNewInfo != null) {
//                    squareStoreNewInfoDialog.setShopId(cluster.getMarkerInfo().shopNewInfo.shopId);
//                }
//                squareStoreNewInfoDialog.show(getChildFragmentManager(), "SquareStoreInfoDialog");
                if (cluster.getMarkerInfo().shopNewInfo != null) {
                    SquareStoreDetailDialog detailDialog = new SquareStoreDetailDialog();
                    detailDialog.setShopId(2,cluster.getMarkerInfo().shopNewInfo.shopId);
                    detailDialog.show(getChildFragmentManager(),"SquareStoreDetailDialog");
                }else{
                    PromptHelper.showToast(getContext(),"店铺不存在");
                }
                break;
            case Constant.MarkerType.TOWN:
            case Constant.MarkerType.COUNTY:
            case Constant.MarkerType.VILLAGE:
                /*TTVideoInfo info = new TTVideoInfo();
                if (cluster.getMarkerInfo().townInfo != null) {
                    info.setLatitude(cluster.getMarkerInfo().townInfo.latitude);
                    info.setLongitude(cluster.getMarkerInfo().townInfo.longitude);
                    info.setProvince(cluster.getMarkerInfo().townInfo.levelName1);
                    info.setCity(cluster.getMarkerInfo().townInfo.levelName2);
                    info.setTown(cluster.getMarkerInfo().townInfo.areaName);
                    info.setCounty(cluster.getMarkerInfo().townInfo.levelName3);
                    try {
                        info.setStreetId(Integer.parseInt(cluster.getMarkerInfo().townInfo.areaCode));
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    MapVideoActivity.start(mActivity, info);
                }*/

                TTTownDataDialog ttTownDataDialog = new TTTownDataDialog();
                if (cluster.getMarkerInfo().townInfo != null) {
                    ttTownDataDialog.show(getChildFragmentManager(), Long.parseLong(cluster.getMarkerInfo().townInfo.areaCode));
                } else if (cluster.getMarkerInfo().countyInfo != null) {
                    ttTownDataDialog.show(getChildFragmentManager(), Long.parseLong(cluster.getMarkerInfo().countyInfo.areaCode));
                } else if (cluster.getMarkerInfo().villageInfo != null) {
                    ttTownDataDialog.show(getChildFragmentManager(), Long.parseLong(cluster.getMarkerInfo().villageInfo.areaCode));
                }
                break;
            case Constant.MarkerType.DISTRIBUTION_POINT:
                DistributionPointInfo info = cluster.getMarkerInfo().distributionPointInfo;
                if (info != null) {
                    return distributionPointMarkerClickAction(marker,info);
                }
              /*  if (info.isDense == 1) {//如果分销网点稠密
                    mMarkerHelper.refreshMarkerIcon(cluster.getMarker());

                    SquareShopBottomSheetDialog squareShopBottomSheetDialog = new SquareShopBottomSheetDialog(mActivity);
                    squareShopBottomSheetDialog.setOnShopItemClickListener(new SquareShopBottomSheetDialog.OnShopItemClickListener() {
                        @Override
                        public void OnShopItemClick(ShopDetailData data) {
                            showSquareStoreInfoDlg(data);
                        }
                    });
                    squareShopBottomSheetDialog.setAMap(aMap);
                    squareShopBottomSheetDialog.show();
                    return false;//返回false 显示infoWindow
                }*/

                break;
            case Constant.MarkerType.MINE_DISTRIBUTION_POINT:
                DistributionPointInfo mineInfo = cluster.getMarkerInfo().mineDistributionPointInfo;
                if (mineInfo != null) {
                    return distributionPointMarkerClickAction(marker,mineInfo);
                }
                break;
            case Constant.MarkerType.INVITE_RABBIT:
                TTInviteFriendsActivity.gotoInviteFriendsAct(mActivity, 0);
                break;
            case Constant.MarkerType.RABBIT:
                if (!TTConfig.hasLogin()) {
                    TTConfig.noUserLoginDo(getContext());
                    return true;
                }
                if (cluster.getMarkerInfo().rabbitInfo != null) {
                    Loger.e(TAG, "onMarkerClickAction()......rabbitInfo.initUrl =" + cluster.getMarkerInfo().rabbitInfo.initUrl);
                    if (!TextUtils.isEmpty(cluster.getMarkerInfo().rabbitInfo.initUrl)) {
                        if (cluster.getMarkerInfo().rabbitInfo.initType == 1) {
                            TTConfig.openProductDetailPage(mActivity, Integer.parseInt(cluster.getMarkerInfo().rabbitInfo.initUrl), 0, null);
                        } else if (cluster.getMarkerInfo().rabbitInfo.initType == 2) {
                            TTConfig.openProductTable(getContext(), cluster.getMarkerInfo().rabbitInfo.initUrl);
                        }
                    } else {
                        Loger.e(TAG, "onMarkerClickAction()......rabbitInfo.jumpUrl =" + cluster.getMarkerInfo().rabbitInfo.jumpUrl);
                        if (cluster.getMarkerInfo().rabbitInfo.source == 2) {
                            TTConfig.openWebView(mActivity, TTConfig.encryptUserInfoIntoURL(mActivity, cluster.getMarkerInfo().rabbitInfo.jumpUrl));
                        } else {
                            TTConfig.openWebView(mActivity, TTNetWork.urlAddUserLoginInfo(cluster.getMarkerInfo().rabbitInfo.jumpUrl));
                        }
                    }
                }
                break;
        }
        return false;
    }

    private boolean distributionPointMarkerClickAction (Marker marker,DistributionPointInfo info) {
        if (info == null) return false;
        if (TTConfig.hasLogin() && info.userId == TTConfig.getUserIdInt()) {
            if (!info.infocompleted){
                //未完善资料
                showChannelNoLightDialog(1);
                return true;
            }else if (info.squareLightFlg == 0){
                //未点亮
                showChannelNoLightDialog(0);
                return true;
            }
        }

        boolean isLight = info.squareLightFlg == 1 && info.infocompleted;

        String promotionText = "";
        if (info.cutdownType == 1) {
            promotionText = String.format("%s折",new DecimalFormat("0.#").format(info.discountValue));
        } else if (info.cutdownType == 2) {
            promotionText = String.format("减%s元",new DecimalFormat("0.##").format(info.cutdownAmt));
        }

        if (isLight && info.hasDiscount == 1 && !TextUtils.isEmpty(promotionText)) {
            mMarkerHelper.refreshMarkerIcon(marker);
            return false;
        }
            SquareStoreDetailDialog detailDialog = new SquareStoreDetailDialog();
            detailDialog.setShopId(1,info.shopId);
            detailDialog.show(getChildFragmentManager(),"SquareStoreDetailDialog");
        return false;
    }

    private void showChannelNoLightDialog(final int type) {
        final TTMsgDialog dialog = new TTMsgDialog();
        String msg = (type == 1) ? "您需要补充完整门店资料后才可点亮您的店铺。" : "您的店铺关闭中，需要手动开启后才可点亮。";
        String confirmText = (type == 1) ? "去补充" : "去开启";
        dialog.setMsg(msg);
        dialog.setConfirmClick(confirmText, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (type == 1) {
                    String url = TTConfig.netType.getType() == TTConstant.NetType.RELEASE.getType() ? TTConstant.TT_CHANNEL_SHOP_UPDATE_RELEASE : TTConstant.TT_CHANNEL_SHOP_UPDATE_DEBUG;
                    String encodeUrl = TTConfig.encryptUserInfoIntoURL(getContext(), url);
                    TTConfig.openWebView(getContext(), encodeUrl);
                } else {
                    MyPageActivity.intentStart(getContext(),true);
                }
                dialog.dismiss();
            }
        });
        dialog.show(getChildFragmentManager(), "TTMsgDialog");
    }

    /**
     * @param bundle 礼包发送成功回调
     */
    public void grantGiftSuccess(Bundle bundle) {
        if (bundle == null) {
            Loger.e(TAG, "grantGiftSuccess-bundle == null");
            return;
        }
        if (mActivity == null) {
            Loger.e(TAG, "grantGiftSuccess-mActivity == null");
            return;
        }
        if (bundle.containsKey(Constant.INTENT_ACTION_KEY)) {
            int action = bundle.getInt(Constant.INTENT_ACTION_KEY);
            if (action == Constant.Action.AIRDROP_GIFT_SUCCESS) {
                String giftType = "";
                String giftId = "";
                String giftUrl = "";
                UnclaimedGiftInfo unclaimedGiftInfo;
                if (bundle.containsKey(Constant.GIFT_TYPE_KEY)) {
                    giftType = bundle.getString(Constant.GIFT_TYPE_KEY);
                }
                if (bundle.containsKey(Constant.GIFT_ID_KEY)) {
                    giftId = bundle.getString(Constant.GIFT_ID_KEY);
                }

                if (bundle.containsKey(Constant.GIFT_URL_KEY)) {
                    giftUrl = bundle.getString(Constant.GIFT_URL_KEY);
                }
                if (bundle.containsKey(Constant.AIRDROP_GIFT_DATA_KEY)) {
                    unclaimedGiftInfo = (UnclaimedGiftInfo) bundle.getSerializable(Constant.AIRDROP_GIFT_DATA_KEY);
                    Loger.e(TAG, "grantGiftSuccess-unclaimedGiftInfo = " + unclaimedGiftInfo);
                    if (unclaimedGiftInfo != null) {
                        GiftAnimManage.instant().insertGiftInfo(unclaimedGiftInfo);
                    }
                }

                final String finalGiftId = giftId;
                final String finalGiftUrl = giftUrl;
                final String finalGiftType = giftType;
                MainHandler.runMainThread(new Runnable() {
                    @Override
                    public void run() {
                        GiftGivingSuccessDialog giftGivingSuccessDialog = new GiftGivingSuccessDialog();
                        giftGivingSuccessDialog.setGiftType(finalGiftType);
                        giftGivingSuccessDialog.setGiftId(finalGiftId);
                        giftGivingSuccessDialog.setGiftUrl(finalGiftUrl);
                        giftGivingSuccessDialog.show(mActivity.getSupportFragmentManager(), "GiftGivingSuccessDialog");
                    }
                });
            }
        }
    }


    @Override
    public void openLife(boolean refresh) {
        if (!TTConfig.hasLogin()) {
            TTConfig.noUserLoginDo(getContext());
        } else {
            if (TTConfig.switchConvenienceService && !TextUtils.isEmpty(TTConfig.convenienceUrl) && TTConfig.convenienceUrl.startsWith("http")) {
                Uri.Builder builder = Uri.parse(TTConfig.convenienceUrl).buildUpon();
                builder.appendQueryParameter("userId", TTConfig.getUserId());
                builder.appendQueryParameter("loginToken", TTConfig.getUserLoginToken());
                Uri uri = builder.build();
                if (uri != null) {
                    TTConfig.openWebView(getContext(), uri.toString());
                }
            } else {
                if (refresh)
                    squarePresenter.configData(true);
            }
        }
    }

    /**
     * ---------------------------------- 弹窗流程 ----------------------
     */

    private static final int RESHOW_TYPE_NULL = 0;
    private static final int RESHOW_TYPE_NEW = 1;
    private static final int RESHOW_TYPE_PERFECT = 3;
    private static final int RESHOW_TYPE_VOICE_HIDE = 2;
    private static final int RESHOW_TYPE_VOICE_PAUSE = 4;

    private int reshowType = RESHOW_TYPE_NULL;
    private int reshowNewType = 0;


    //获取定位权限来源
    private static final int OPTION_SNAKE_CLICK = 1;
    private static final int OPTION_SNAKE_ACTION = 2;
    private static final int OPTION_SNAKE_SCROLL = 3;
    private static final int OPTION_CREATE = 4;
    private static final int OPTION_SDCARD = 5;
    private static final int OPTION_MOVE_TO_ME = 6;
    private static final int OPTION_OTHER = 7;
    private static final int OPTION_LOGIN = 8;

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        LogUtils.eTag("DialogProcess", "onActivityResult option:" + requestCode);
        if (requestCode > 0 && requestCode <= 20) {
            if (requestCode < 4 && PermissionUtils.isGranted(PermissionConstants.LOCATION)) {
                hasOpenGps(requestCode, true);
            } else if (requestCode == OPTION_CREATE) {
                hasOpenGps(requestCode, true);
            } else if (requestCode == OPTION_SDCARD) {
                if (PermissionUtils.isGranted(PermissionConstants.STORAGE)) {
                    getCustomMapStyleData();
                    if (!TTConfig.hasLogin()) {
//            voiceSearch(true, true, 1);
                    } else {
                        squarePresenter.sendCheckBlackRequest(0);
                    }
                }
            }
        } else if (requestCode <= 40) {
            int option = requestCode - 20;
            hasOpenGps(option, false);
        } else {
            if (requestCode == ACCESS_RECORD_AUDIO_CODE) {
                LogUtils.eTag("DialogProcess", "录音权限返回");
                if (PermissionUtils.isGranted(PermissionConstants.MICROPHONE)) {
                    LogUtils.eTag("DialogProcess", "已授权");
                    voiceSearch(false, true, 1);
                }
            }
        }
    }

    /**
     * 获取SD卡读写权限
     */
    private void getStoragePermission() {
        LogUtils.eTag("DialogProcess", "获取存储卡权限");
        PermissionUtils.permission(PermissionConstants.STORAGE)
                .rationale(new PermissionUtils.OnRationaleListener() {
                    @Override
                    public void rationale(ShouldRequest shouldRequest) {
                        shouldRequest.again(true);
                    }
                })
                .callback(new PermissionUtils.FullCallback() {
                    @Override
                    public void onGranted(List<String> permissionsGranted) {
                        if (permissionsGranted.contains(Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
                            LogUtils.eTag("DialogProcess", "存储卡权限已授予");
                            getCustomMapStyleData();
                            if (!TTConfig.hasLogin()) {
                                getLocationPermission(OPTION_CREATE);
                            } else {
                                squarePresenter.sendCheckBlackRequest(0);
                            }
                        }
                    }

                    @Override
                    public void onDenied(List<String> permissionsDeniedForever, List<String> permissionsDenied) {
                        if (permissionsDeniedForever.contains(Manifest.permission.ACCESS_FINE_LOCATION)) {//不再提醒
                            LogUtils.eTag("DialogProcess", "拒绝存储卡，不再提醒");
                            //弹窗提示打开读写SD卡权限
                            showPermissionNeverShowDialog(OPTION_SDCARD, 2);
                        } else if (permissionsDenied.contains(Manifest.permission.ACCESS_FINE_LOCATION)) {//拒绝给予读写SD卡权限
                            LogUtils.eTag("DialogProcess", "拒绝存储卡");
                            PromptHelper.showToast(getContext(), "拒绝授予读写存储卡权限");
                            if (!TTConfig.hasLogin()) {
                                getLocationPermission(OPTION_CREATE);
                            } else {
                                squarePresenter.sendCheckBlackRequest(0);
                            }
                        }
                    }
                })
                .request();
    }


    /**
     * 获取定位权限
     */
    private void getLocationPermission(final int option) {
        if (option == OPTION_CREATE) {
            isInit = true;
        }
        LogUtils.eTag("DialogProcess", "获取定位权限");
        PermissionUtils.permission(PermissionConstants.LOCATION)
                .rationale(new PermissionUtils.OnRationaleListener() {
                    @Override
                    public void rationale(ShouldRequest shouldRequest) {
                        shouldRequest.again(true);
                    }
                }).callback(new PermissionUtils.FullCallback() {
            @Override
            public void onGranted(List<String> permissionsGranted) {
                if (permissionsGranted.contains(Manifest.permission.ACCESS_FINE_LOCATION)) {
                    LogUtils.eTag("DialogProcess", "定位权限已授予");
                    hasOpenGps(option, true);
                }
            }

            @Override
            public void onDenied(List<String> permissionsDeniedForever, List<String> permissionsDenied) {
                if (permissionsDeniedForever.contains(Manifest.permission.ACCESS_FINE_LOCATION)) {//不在提醒
                    LogUtils.eTag("DialogProcess", "拒绝定位，不再提醒");
                    //弹窗提示打开定位权限
                    showPermissionNeverShowDialog(option, 1);
                } else if (permissionsDenied.contains(Manifest.permission.ACCESS_FINE_LOCATION)) {//拒绝给予定位权限
                    LogUtils.eTag("DialogProcess", "拒绝定位");
                    if (option == OPTION_CREATE) {
                        showDialogProcess();
                    }
                }
            }
        }).request();
    }

    private void getVoicePermission() {
        LogUtils.eTag("DialogProcess", "获取录音权限");
        PermissionUtils.permission(PermissionConstants.MICROPHONE)
                .rationale(new PermissionUtils.OnRationaleListener() {
                    @Override
                    public void rationale(ShouldRequest shouldRequest) {
                        shouldRequest.again(true);
                    }
                }).callback(new PermissionUtils.FullCallback() {
            @Override
            public void onGranted(List<String> permissionsGranted) {
                if (permissionsGranted.contains(Manifest.permission.RECORD_AUDIO)) {
                    LogUtils.eTag("DialogProcess", "录音权限已授予");
                    voiceSearch(false, true, 1);
                }
            }

            @Override
            public void onDenied(List<String> permissionsDeniedForever, List<String> permissionsDenied) {
                if (permissionsDeniedForever.contains(Manifest.permission.RECORD_AUDIO)) {//不在提醒
                    LogUtils.eTag("DialogProcess", "拒绝录音，不再提醒");
                    //弹窗提示打开录音权限
                    showPermissionNeverShowDialog(0, 0);
                } else if (permissionsDenied.contains(Manifest.permission.RECORD_AUDIO)) {//拒绝给予录音权限
                    LogUtils.eTag("DialogProcess", "拒绝录音");
                    PromptHelper.showToast(getContext(),"智能语音搜索功能需要使用麦克风使用权限，请授予相应权限");
//                    voiceSearch(false, true, 1);
                }
            }
        }).request();
    }

    /**
     * 是否开启GPS
     */
    private void hasOpenGps(int option, boolean show) {
        LogUtils.eTag("DialogProcess", "判断是否开启GPS");
        if (!LocationUtil.isOPen(getContext())) {
            LogUtils.eTag("DialogProcess", "未开启GPS，提示开启：" + show);
            if (show) {
                //提示开启GPS
                showGPSNoOpenDialog(option);
            } else {
                if (option == OPTION_CREATE) {
                    showDialogProcess();
                }
            }
        } else {
            LogUtils.eTag("DialogProcess", "已开启GPS:" + option);
            if (option < 4 && option > 0) {//获取广场数据
                squarePresenter.sendVideoSquareRequest(option - 1);
            } else if (option == OPTION_CREATE) {
                showDialogProcess();
                squarePresenter.sendVideoSquareRequest(2);
            } else if (option == OPTION_MOVE_TO_ME) {
                moveToLocation(null,false);
            } else if (option == OPTION_OTHER) {

            }
        }
    }

    /**
     * 申请开启 GPS Dialog
     */
    TTMsgDialog openGPSDialog;

    private void showGPSNoOpenDialog(final int option) {
        LogUtils.eTag("DialogProcess", "提示开启GPS Dialog:" + option);
        if (!isVisible()) {
            if (option == 4) {
                showDialogProcess();
            }
            return;
        }
        openGPSDialog = new TTMsgDialog();
        openGPSDialog.setMsg("获取GPS失败，请检查手机设置，并允许点购商城使用定位服务。");
        openGPSDialog.setConfirmClick("开启", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                LogUtils.eTag("DialogProcess", "前往开启GPS");
                Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                startActivityForResult(intent, option);
                openGPSDialog.dismiss(false);
            }
        });
        openGPSDialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface dialog) {
                LogUtils.eTag("DialogProcess", "取消前往开启GPS");
                if (option == 4) {
                    showDialogProcess();
                }
            }
        });
        openGPSDialog.show(getChildFragmentManager(), "openGPSDialog");
    }


    TTMsgDialog voicePermissionDialog;

    /**
     * 显示前往开启权限弹窗
     *
     * @param type 类型  0:录音  1：定位 2读写SD卡
     */
    private void showPermissionNeverShowDialog(final int option, final int type) {
        LogUtils.eTag("DialogProcess", "显示前往开启权限弹窗：" + type + " option" + option);
        if (!isVisible()) return;
        if (voicePermissionDialog != null && voicePermissionDialog.getDialog() != null && voicePermissionDialog.getDialog().isShowing()) {
            LogUtils.eTag("DialogProcess", "已有弹窗展示：" + type + " option" + option);
            return;
        }

        String msg = "录音权限未授予，使用智能语音搜索功需要录音权限，请前往授予";
        if (type == 1) {
            msg = "定位权限未授予，广场需要定位权限，请前往授予";
        } else if (type == 2) {
            msg = "读写存储卡权限未授予，广场地图需要存储卡权限，请前往授予";
        }
        voicePermissionDialog = new TTMsgDialog();
        voicePermissionDialog.setMsg(msg);
        voicePermissionDialog.setConfirmClick("前往", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                LogUtils.eTag("DialogProcess", "前往开启权限");
                int requestCode = ACCESS_RECORD_AUDIO_CODE;
                if (type == 1) {
                    requestCode = option;
                } else if (type == 2) {
                    requestCode = option;
                }
                PermissionUtils.launchAppDetailsSettings(SquareFragment.this, requestCode);
                voicePermissionDialog.dismiss(false);
            }
        });
        voicePermissionDialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface dialog) {
                LogUtils.eTag("DialogProcess", "取消前往开启权限:");
                if (type == 0) {
//                    voiceSearch(false, true, 1);
                } else {
                    if (option == OPTION_CREATE) {
                        showDialogProcess();
                    } else if (option == OPTION_SDCARD) {
                        if (!TTConfig.hasLogin()) {
//            voiceSearch(true, true, 1);
                        } else {
                            squarePresenter.sendCheckBlackRequest(0);
                        }
                    }
                }
            }
        });
        voicePermissionDialog.show(getChildFragmentManager(), "permissionDialog");
    }

    /**
     * 进入弹窗流程
     */
    private void showDialogProcess() {
        LogUtils.eTag("DialogProcess", "进如弹窗流程");
        if (TTConfig.hasLogin() && !isShowPerfectPersonalInfoDlg()) {//已登录已完善资料
            if (SharePreferencesUtil.getBoolean(getContext(), Constant.SHOW_NEW_USER_GIFT_COMPLETE_KEY, true)) {//未弹出过弹窗
                LogUtils.eTag("DialogProcess", "已登录已完善资料未弹出过窗");
                squarePresenter.getNewUserGiftInfo();
            } else {
                LogUtils.eTag("DialogProcess", "已登录已完善资料弹出过窗");
                getVoicePermissionDelayed();
//                voiceSearch(false, true, 1);
            }
        } else if (!TTConfig.hasLogin()) {//用户未登录
            if (SharePreferencesUtil.getBoolean(getContext(), Constant.SHOW_NEW_USER_GIFT_NO_LOGIN_KEY, true)) {//未弹出过弹窗
                LogUtils.eTag("DialogProcess", "未登录未弹出过窗");
                squarePresenter.getNewUserGiftInfo();
            } else {
                squarePresenter.getNewUserGiftInfo();
                LogUtils.eTag("DialogProcess", "未登录已弹出过窗");
//                getVoicePermissionDelayed();

//                voiceSearch(false, true, 1);
            }
        } else {//用户已登录未完善资料
            LogUtils.eTag("DialogProcess", "已登录未完善资料");
            squarePresenter.getNewUserGiftInfo();
        }
    }

    private void getVoicePermissionDelayed() {
        MainHandler.get().postDelayed(new Runnable() {
            @Override
            public void run() {
                getVoicePermission();
            }
        }, 200);
    }


    /**
     * 获取礼包信息成功
     *
     * @param info
     */
    @Override
    public void setNewUserGiftInfo(ProductInfo info) {
        LogUtils.eTag("DialogProcess", "新用户礼包数据返回");
//        if (info == null) info = new ProductInfo();
        newUserGift = info;
        if (newUserGift != null) {//如果有完善资料礼包，展示弹窗
            LogUtils.eTag("DialogProcess", "有完善资料礼包");
            if (!TTConfig.hasLogin()) {
                //有礼包未登录
                if (SharePreferencesUtil.getBoolean(getContext(), Constant.SHOW_NEW_USER_GIFT_NO_LOGIN_KEY, true)) {
                    LogUtils.eTag("DialogProcess", "有礼包未登录未弹出过窗");
                    showGiftDialog(TTNewUserDialog.TYPE_NO_LOGIN, true);
                } else {
                    LogUtils.eTag("DialogProcess", "有礼包未登录已弹出过窗，显示点我领取礼包图标");
                    mIvClickGift.setVisibility(View.VISIBLE);
                    getVoicePermissionDelayed();
                }
            } else if (TTConfig.hasLogin() && isShowPerfectPersonalInfoDlg()) {
                //有礼包未完善资料
                LogUtils.eTag("DialogProcess", "有礼包未完善资料");
                showGiftDialog(TTNewUserDialog.TYPE_NO_COMPLETE, true);
            } else if (TTConfig.hasLogin() && !isShowPerfectPersonalInfoDlg() && SharePreferencesUtil.getBoolean(getContext(), Constant.SHOW_NEW_USER_GIFT_COMPLETE_KEY, true)) {
                //有礼包已登录已完善资料
                LogUtils.eTag("DialogProcess", "有礼包已登录已完善资料");
                showGiftDialog(TTNewUserDialog.TYPE_COMPLETE, true);
            } else {
//                voiceSearch(false, true, 1);
                LogUtils.eTag("DialogProcess", "有礼包已完善资料，准备获取录音权限");
                getVoicePermissionDelayed();
            }
        } else {//无完善资料礼包弹窗
            LogUtils.eTag("DialogProcess", "无礼包");
            if (TTConfig.hasLogin() && isShowPerfectPersonalInfoDlg()) {
                //无礼包已登录未完善资料
//                new TTNewUserDialog().setType(TTNewUserDialog.TYPE_NO_COMPLETE).show(getChildFragmentManager(), "TTNewUserDialog");
                LogUtils.eTag("DialogProcess", "无礼包未完善资料");
                showPerfectPersonalInfoDlg();
            } else {
                // 无礼包 未登录 或 已登录已完善资料 弹语音弹窗
//                voiceSearch(false, true, 1);
                LogUtils.eTag("DialogProcess", "无礼包未登录或已完善资料，准备获取录音权限");
                getVoicePermissionDelayed();
//                getVoicePermission();
            }
        }
    }

    /**
     * 展示有礼包时弹窗样式
     *
     * @param type
     */
    private TTNewUserDialog mTTNewUserDialog;

    private void showGiftDialog(final int type, boolean isShowAnim) {
        if (!isVisible()) {
            if (!isShowAnim) return;
            reshowType = RESHOW_TYPE_NEW;
            reshowNewType = type;
            return;
        }
        reshowType = RESHOW_TYPE_NULL;
        mTTNewUserDialog = new TTNewUserDialog().setType(type).setShowAnim(isShowAnim).setNewGiftInfo(newUserGift);
        mTTNewUserDialog.setOnReceiveNewUserGiftListener(new TTNewUserDialog.OnReceiveNewUserGiftListener() {
            @Override
            public void onReceiveGiftStatus(TTPerfectUserResultBean bean) {
                if (bean.recveiveSuccess) {
                    showReceiveNewUserGiftSuccessDialog();
                }
            }
        });
        mTTNewUserDialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface dialog) {
                if (type == TTNewUserDialog.TYPE_NO_LOGIN) {
                    mIvClickGift.setVisibility(View.VISIBLE);
                }
            }
        });
        mTTNewUserDialog.show(getChildFragmentManager(), "TTNewUserDialog");
    }

    private void showReceiveNewUserGiftSuccessDialog() {
        final TTMsgDialog dialog = new TTMsgDialog();
        dialog.setMsg("恭喜你\n礼包领取成功");
        dialog.setCancelClick("邀请好友领礼", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                TTInviteFriendsActivity.gotoInviteFriendsAct(getActivity(), 0);
            }
        });
        dialog.setConfirmClick("马上提取", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                TTConfig.goGiftLibrary(getActivity(), 2, 0, "", 0);
            }
        });
        dialog.show(getFragmentManager(), "giftDialog");
    }

    private void showVoiceSearchIcon(final int voiceType) {
        LogUtils.eTag("DialogProcess", "启动语音弹窗动画");
        if (mActivity == null) {
            isShowVoiceAnim = false;
            return;
        }
        if (!isAdded()) {
            isShowVoiceAnim = false;
            return;
        }
        final VoiceSearchBezierView bezierView = new VoiceSearchBezierView(mActivity);

        int position[] = new int[2];
        mIvVoiceSearchIconEnd.getLocationInWindow(position);
        bezierView.setStartPosition(new Point(position[0], position[1]));

        int endPosition[] = new int[2];
        mViewVoiceSearchIcon.getLocationInWindow(endPosition);
        bezierView.setEndPosition(new Point(endPosition[0], endPosition[1]));// y 为0 到顶部，x为随机生成

//        ViewGroup rootView = (ViewGroup) mActivity.getWindow().getDecorView();
        ViewGroup rootView = (ViewGroup) mRlMain;
        rootView.addView(bezierView, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        bezierView.setAnimListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                super.onAnimationEnd(animation);
                LogUtils.eTag("DialogProcess", "动画完成");
                mRlMain.removeView(bezierView);
                bezierView.setAnimListener(null);
                mIvVoiceSearch.setEnabled(true);
                showVoiceSearchDlg(voiceType);
                isShowVoiceAnim = false;
            }
        });
        bezierView.startBeizerAnimation();
    }

    private void hideVoiceSearchIcon() {
        if (mActivity == null) return;
        if (!isAdded()) return;
        final VoiceSearchBezierView bezierView = new VoiceSearchBezierView(mActivity);

        int position[] = new int[2];
        mViewVoiceSearchIcon.getLocationInWindow(position);
        bezierView.setStartPosition(new Point(position[0], position[1]));

        int endPosition[] = new int[2];
        mIvVoiceSearchIconEnd.getLocationInWindow(endPosition);
        bezierView.setEndPosition(new Point(endPosition[0], endPosition[1]));// y 为0 到顶部，x为随机生成

//        ViewGroup rootView = (ViewGroup) mActivity.getWindow().getDecorView();
        ViewGroup rootView = (ViewGroup) mRlMain;

        rootView.addView(bezierView, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        bezierView.setAnimListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                super.onAnimationEnd(animation);
                mRlMain.removeView(bezierView);
                mIvVoiceSearch.setEnabled(true);
                GiftAnimManage.instant().resume();
                bezierView.setAnimListener(null);
            }
        });
        bezierView.startBeizerAnimation();
    }


    public interface OnSquareBackClickListener {
        void OnSquareBackClick();
    }

    public void setOnSquareBackClickListener(OnSquareBackClickListener listener) {
        mOnSquareBackClickListener = listener;
    }

    private boolean autoShowVoiceDlg = false;

    public void showVoiceSearchDlg(int voiceType) {
        Loger.e(TAG, "showVoiceSearchDlg");
        LogUtils.eTag("DialogProcess", "准备显示语音弹窗");
        if (mActivity == null) return;
        if (voiceType == 1 && hasShowVoiceDialog) {
            reshowType = RESHOW_TYPE_NULL;
            LogUtils.eTag("DialogProcess", "已自动弹出过语音弹窗，结束");
            return;
        }
        if (!isVisible() || fragmentPuase) {
            LogUtils.eTag("DialogProcess", "语音弹窗不展示 isVisible：" + isVisible() + "  pause:" + fragmentPuase + " voiceType:" + voiceType);
            if (voiceType == 1) {
                if (!isVisible()) {
                    reshowType = RESHOW_TYPE_VOICE_HIDE;
                } else if (fragmentPuase) {
                    reshowType = RESHOW_TYPE_VOICE_PAUSE;
                }
            } else {
                reshowType = RESHOW_TYPE_NULL;
            }
            return;
        }

        if (mVoiceSearchDialog != null) {
            LogUtils.eTag("DialogProcess", "语音弹窗已展示，结束");
            if (mVoiceSearchDialog.isAdded()) {
                return;
            }
        }

        reshowType = RESHOW_TYPE_NULL;
        LogUtils.eTag("DialogProcess", "显示语音弹窗");
        mVoiceSearchDialog = new VoiceSearchDialog();
        mVoiceSearchDialog.setVoiceType(voiceType);
        mVoiceSearchDialog.setOnVoiceCompleteListener(new VoiceSearchDialog.OnVoiceCompleteListener() {
            @Override
            public void OnVoiceComplete(String voiceText) {
                if (TextUtils.isEmpty(voiceText)) return;
                SharePreferenceManager.getInstance().saveSearchHistory(voiceText);
                SearchResultActivity.startActForResult(mActivity, voiceText, TTSearchPresenterImpl2.voiceType, SearchActivity2.SEARCH_TYPE_SQUARE);
            }
        });
        mVoiceSearchDialog.setOnVoiceSearchDismissListener(new VoiceSearchDialog.OnVoiceSearchDismissListener() {
            @Override
            public void OnVoiceSearchDismiss() {
                Loger.e(TAG, "OnVoiceSearchDismiss-isVisible = " + isVisible());
                if (isVisible()) {
                    playTipVoice("square_voice_close_tip.mp3");
                    hideVoiceSearchIcon();
                    ShakeManager.with(mActivity).startShakeListener(SquareFragment.this);
                }
            }
        });
        mVoiceSearchDialog.setOnShowAnimEndListener(new VoiceSearchDialog.OnShowAnimEndListener() {
            @Override
            public void onShowAnimEnd() {
                hasShowVoiceDialog = true;
            }
        });
        mVoiceSearchDialog.show(getChildFragmentManager(), "VoiceSearchDialog");
        GiftAnimManage.instant().pause();
    }


    public void showSquareStoreInfoDlg(ShopDetailData shopDetailData) {
        if (mActivity == null) {
            Loger.e(TAG, "mActivity == null");
            return;
        }
        if (shopDetailData == null) return;
        aMap.moveCamera(CameraUpdateFactory.zoomTo(locLevel));
        moveToLocation(new LatLng(shopDetailData.latitude, shopDetailData.longitude),false);
        if (shopDetailData.dataType == 2) {
            SquareStoreDetailDialog detailDialog = new SquareStoreDetailDialog();
            detailDialog.setShopId(2,shopDetailData.shopId+"");
            detailDialog.show(getChildFragmentManager(),"SquareStoreDetailDialog");
        } else if (shopDetailData.dataType == 1) {
            if (shopDetailData.userId == TTConfig.getUserIdInt() && shopDetailData.squareLightFlg == 0) {
                if (TextUtils.isEmpty(shopDetailData.shopPhoto) || TextUtils.isEmpty(shopDetailData.licensePhoto)) {
                    //未完善资料
                    showChannelNoLightDialog(1);
                } else {
                    //未点亮
                    showChannelNoLightDialog(0);
                }
                return;
            }
            SquareStoreDetailDialog detailDialog = new SquareStoreDetailDialog();
            detailDialog.setShopId(1,shopDetailData.shopId+"");
            detailDialog.show(getChildFragmentManager(),"SquareStoreDetailDialog");
        }
    }

    /**
     * 获取兔子随机经纬度
     */
    private LatLng getRabbitLatLng() {
        LatLng latLng = null;
        if (nearLeft == null) return null;
        if (farLeft == null) return null;
        if (farRight == null) return null;
        double latitude = RandomUtil.getDoubleRandom(nearLeft.latitude, farLeft.latitude, 1);
        double longitude = RandomUtil.getDoubleRandom(farLeft.longitude, farRight.longitude, 1);
        latLng = new LatLng(latitude, longitude);

        return latLng;
    }


    /**
     * 定义一个数据更新广播接收类
     */
    private BroadcastReceiver mBroadcastReceiver;

    class BaseBroadcastReceiver extends BroadcastReceiver {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (BroadcastAction.ACTION_LOGIN_SUCCESS.equals(intent.getAction())) {
                if (TTConfig.hasLogin()) {
                    mIvClickGift.setVisibility(View.GONE);
                    squarePresenter.sendCheckBlackRequest(2);
                }
            } else if (BroadcastAction.ACTION_COMPLETE_USER_DATA_SUCCESS.equals(intent.getAction())) {
                if (TTConfig.hasLogin()) {
                    squarePresenter.sendCheckBlackRequest(1);
                }
            }
        }
    }


    private void voiceSearch(boolean isInit, final boolean show, final int voiceType) {
        LogUtils.eTag(TAG, "voiceSearch()......show = " + show);
        LogUtils.eTag("DialogProcess", "准备启动语音弹窗");
        isShowVoiceAnim = true;
        if (mPlayer != null) {
            mPlayer.pause();
        }
        if (voiceType == 1 && hasShowVoiceDialog) {
            reshowType = RESHOW_TYPE_NULL;
            isShowVoiceAnim = false;
            LogUtils.eTag("DialogProcess", "语音弹窗已自动弹出，不再自动弹窗");
            return;
        }
        /*if (!TTConfig.hasLogin() || TTConfig.userAccount == null){
            LogUtils.eTag(TAG,"voiceSearch()......TTConfig.userAccount = " + TTConfig.userAccount);
            if (!isInit) {
                TTConfig.noUserLoginDo(getContext());
            }
        }*/
        LogUtils.eTag(TAG, "voiceSearch()......show = " + show);
        if (!show) {
            isShowVoiceAnim = false;
            return;
        }
        GiftAnimManage.instant().pause();
        mIvVoiceSearch.setEnabled(false);
        ShakeManager.with(mActivity).cancel();
        showVoiceSearchIcon(voiceType);
    }


    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        Loger.e(TAG, "onHiddenChanged()......hidden = " + hidden);
        if (hidden) {
            if (mPlayer != null) {
                mPlayer.pause();
            }
            GiftAnimManage.instant().pause();
            ShakeManager.with(mActivity).cancel();
            if (mPerfectPersonalInfoDialog != null && mPerfectPersonalInfoDialog.getDialog() != null && mPerfectPersonalInfoDialog.getDialog().isShowing()) {
                reshowType = RESHOW_TYPE_PERFECT;
                mPerfectPersonalInfoDialog.dismiss();
            }
            if (mVoiceSearchDialog != null && mVoiceSearchDialog.getDialog() != null && mVoiceSearchDialog.getDialog().isShowing()) {
                if (mVoiceSearchDialog.getVoiceType() == 1) {
                    reshowType = RESHOW_TYPE_VOICE_HIDE;
                }
                mVoiceSearchDialog.dismiss();
            }
            if (openGPSDialog != null && openGPSDialog.getDialog() != null && openGPSDialog.getDialog().isShowing()) {
                openGPSDialog.dismiss();
            }

            if (voicePermissionDialog != null && voicePermissionDialog.getDialog() != null && voicePermissionDialog.getDialog().isShowing()) {
                voicePermissionDialog.dismiss();
            }
            if (mTTNewUserDialog != null && mTTNewUserDialog.getDialog() != null && mTTNewUserDialog.getDialog().isShowing()) {
                if (!mTTNewUserDialog.getComplete()) {
                    reshowType = RESHOW_TYPE_NEW;
                    reshowNewType = mTTNewUserDialog.getType();
                }
                mTTNewUserDialog.dismiss();
            }

            if (showDanmakuView && mDanmakuView != null) {
                mDanmakuView.pause();
            }

        } else {
            GiftAnimManage.instant().resume();
            ShakeManager.with(mActivity).startShakeListener(this);
            needSquareMapGuide();
            if (reshowType == RESHOW_TYPE_NEW) {
                showGiftDialog(reshowNewType, true);
            } else if (reshowType == RESHOW_TYPE_VOICE_HIDE) {
                LogUtils.eTag("DialogProcess", "onHiddenChanged:"+hidden);
                getVoicePermissionDelayed();
                reshowType = RESHOW_TYPE_NULL;
//                voiceSearch(false, true, 1);
            } else if (reshowType == RESHOW_TYPE_PERFECT) {
                showPerfectPersonalInfoDlg();
            }
            squarePresenter.sendAnnouncementRequest();
            squarePresenter.sendSquareAdRequest();

            boolean isShow = TTConfig.userAccount == null || (TTConfig.userAccount.getSetNewyearBlessing() == 1);
            if (showDanmakuView) {
                if (!isShow) {
                    showDanmakuView = isShow;
                    if (mDanmakuView != null) {
                        mDanmakuView.stop();
                        mDanmakuView.setVisibility(View.GONE);
                    }
                } else {
                    mDanmakuView.resume();
                }
            } else {
                if (isShow) {
                    showDanmakuView = isShow;
                    if (squarePresenter != null)
                        squarePresenter.getDanmakuList();
                    if (mDanmakuView != null) {
                        mDanmakuView.setVisibility(View.VISIBLE);
                    }
                }
            }

            if (squareStyleConfigEntity == null){
                squarePresenter.getSquareImageConfig();
            }
        }
    }

    public interface OnSquareScreenShotListener {
        void OnSquareScreenShot(Bitmap bitmap);
    }

    public void setOnSquareScreenShotListener(OnSquareScreenShotListener listener) {
        mOnSquareScreenShotListener = listener;
    }

}
