package cn.tfb.msshop.ttlibrary.ui;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.location.Location;
import android.os.Build;
import android.os.Bundle;
import android.os.Message;
import android.support.annotation.NonNull;
import android.support.design.widget.AppBarLayout;
import android.support.design.widget.NavigationView;
import android.support.v4.app.ActivityCompat;
import android.support.v4.app.Fragment;
import android.support.v4.content.ContextCompat;
import android.support.v4.view.GravityCompat;
import android.support.v4.view.ViewPager;
import android.support.v4.widget.DrawerLayout;
import android.support.v7.widget.GridLayoutManager;
import android.support.v7.widget.Toolbar;
import android.text.TextUtils;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewStub;
import android.widget.AdapterView;
import android.widget.CompoundButton;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Switch;
import android.widget.TextView;

import com.alibaba.fastjson.JSON;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.animation.GlideAnimation;
import com.bumptech.glide.request.target.SimpleTarget;
import com.mvp.base.activity.ActivityManager;
import com.mvp.base.presenter.BasePresenter;
import com.mvp.base.util.DataConversionUtil;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Observable;
import java.util.Observer;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTBindPhoneStatusListener;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.TTConstant;
import cn.tfb.msshop.ttlibrary.adapter.CustomPagerAdapter;
import cn.tfb.msshop.ttlibrary.adapter.LeaderBoardAdapter;
import cn.tfb.msshop.ttlibrary.adapter.MyPageVideoAdapter;
import cn.tfb.msshop.ttlibrary.base.TTBaseActivity;
import cn.tfb.msshop.ttlibrary.constants.BroadcastAction;
import cn.tfb.msshop.ttlibrary.entity.AddVoiceParm;
import cn.tfb.msshop.ttlibrary.entity.AddressInfo;
import cn.tfb.msshop.ttlibrary.entity.BaseReq;
import cn.tfb.msshop.ttlibrary.entity.CheckBlackParm;
import cn.tfb.msshop.ttlibrary.entity.CheckBlackReq;
import cn.tfb.msshop.ttlibrary.entity.MyPageConfigureReq;
import cn.tfb.msshop.ttlibrary.entity.MyVideoParm;
import cn.tfb.msshop.ttlibrary.entity.MyVideoReq;
import cn.tfb.msshop.ttlibrary.entity.SetPrivacyParm;
import cn.tfb.msshop.ttlibrary.entity.TTUserAccount;
import cn.tfb.msshop.ttlibrary.entity.UpdateBackgroundParm;
import cn.tfb.msshop.ttlibrary.entity.UpdateVoiceParm;
import cn.tfb.msshop.ttlibrary.entity.WebmasterApplyParm;
import cn.tfb.msshop.ttlibrary.fragment.MyFavFragment;
import cn.tfb.msshop.ttlibrary.fragment.MyImagesFragment;
import cn.tfb.msshop.ttlibrary.fragment.MyVideoFragment;
import cn.tfb.msshop.ttlibrary.presenter.impl.AddVoicePresenterImpl;
import cn.tfb.msshop.ttlibrary.presenter.impl.CheckBlackPresenterImpl;
import cn.tfb.msshop.ttlibrary.presenter.impl.MyPageConfigruePresenterImpl;
import cn.tfb.msshop.ttlibrary.presenter.impl.MyVideoPresenterImpl;
import cn.tfb.msshop.ttlibrary.presenter.impl.SetPrivacyPresenterImpl;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTMyPagePresenterImpl;
import cn.tfb.msshop.ttlibrary.presenter.impl.UpdateBackgroundPresenterImpl;
import cn.tfb.msshop.ttlibrary.presenter.impl.UpdateVoicePresenterImpl;
import cn.tfb.msshop.ttlibrary.presenter.impl.WebmasterApplyPresenterImpl;
import cn.tfb.msshop.ttlibrary.ucg.TTPlayVideoActivity;
import cn.tfb.msshop.ttlibrary.ui.dialog.HomeToneRecordDialog;
import cn.tfb.msshop.ttlibrary.ui.dialog.SetHomeToneDialog;
import cn.tfb.msshop.ttlibrary.ui.dialog.SetMyPageBackgroundDialog;
import cn.tfb.msshop.ttlibrary.ui.dialog.WebmasterApplyConfirmDialog;
import cn.tfb.msshop.ttlibrary.util.AndroidBug54971Workaround;
import cn.tfb.msshop.ttlibrary.util.ConfigLocal;
import cn.tfb.msshop.ttlibrary.util.Constant;
import cn.tfb.msshop.ttlibrary.util.DataObservable;
import cn.tfb.msshop.ttlibrary.util.LocationUtils;
import cn.tfb.msshop.ttlibrary.util.Loger;
import cn.tfb.msshop.ttlibrary.util.MainHandler;
import cn.tfb.msshop.ttlibrary.util.Player;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.SharePreferencesUtil;
import cn.tfb.msshop.ttlibrary.util.StatusBarUtil;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.util.TTVideoRecodeManage;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.util.WebConfig;
import cn.tfb.msshop.ttlibrary.util.cos.COSManager;
import cn.tfb.msshop.ttlibrary.util.event.PlayVideoEvent;
import cn.tfb.msshop.ttlibrary.util.points.PointConstant;
import cn.tfb.msshop.ttlibrary.util.points.PointPathListManage;
import cn.tfb.msshop.ttlibrary.view.AddVoiceView;
import cn.tfb.msshop.ttlibrary.view.CheckBlackView;
import cn.tfb.msshop.ttlibrary.view.ITTMypageView;
import cn.tfb.msshop.ttlibrary.view.MyPageConfigureView;
import cn.tfb.msshop.ttlibrary.view.MyVideoView;
import cn.tfb.msshop.ttlibrary.view.SetPrivacyView;
import cn.tfb.msshop.ttlibrary.view.UpdateBackgroundView;
import cn.tfb.msshop.ttlibrary.view.UpdateVoiceView;
import cn.tfb.msshop.ttlibrary.view.WebmasterApplyView;
import cn.tfb.msshop.ttlibrary.widget.AnimatorImageView;
import cn.tfb.msshop.ttlibrary.widget.AppBarStateChangeListener;
import cn.tfb.msshop.ttlibrary.widget.CircleBorderImageView;
import cn.tfb.msshop.ttlibrary.widget.Indicator;
import cn.tfb.msshop.ttlibrary.widget.LMRecyclerView;
import cn.tfb.msshop.ttlibrary.widget.LoadingDialog;
import cn.tfb.msshop.ttlibrary.widget.NoTownDialog;
import cn.tfb.msshop.ttlibrary.widget.TTMsgDialog;
import cn.tfb.msshop.ttlibrary.widget.TTPromptDialog;
import cn.tfb.msshop.ttlibrary.widget.TTUserCardInfoDialog;
import cn.tfb.msshop.ttlibrary.widget.tabIndicator.TabIndicator;
import cn.tfb.msshop.ttlibrary.widget.tabIndicator.impl.CommonNavigator;

public class MyPageActivity extends TTBaseActivity<TTMyPagePresenterImpl> implements
        AdapterView.OnItemClickListener, MyVideoView<MyVideoReq>,
        WebmasterApplyView<BaseReq>, CheckBlackView<CheckBlackReq>, Observer,
        CompoundButton.OnCheckedChangeListener,
        AddVoiceView<BaseReq>, UpdateBackgroundView<BaseReq>, MainHandler.OnMainHandlerImpl,
        UpdateVoiceView<BaseReq>, HomeToneRecordDialog.OnHomeToneRecordListener, MyPageConfigureView<MyPageConfigureReq>,ITTMypageView {
    private String TAG = "MyPageActivity";
    private static final String KEY_SHOW_RIGHT_MENU_LAYOUT = "KEY_SHOW_RIGHT_MENU_LAYOUT";
    private static final int REQUEST_CODE_HOME_TOWN_NUM = 0x88;
    private static final int SELECT_PIC_RESULT_CODE = 0x89;
    private static final int ACCESS_VOICE_PERMISSION_CODE = 0x102;
    private static final int ACCESS_BACKGROUND_PERMISSION_CODE = 0x103;

    private AppBarLayout mAppBarLayout;
    private ImageView mIvHomeToneNotify;
    private ImageView mIvGiftGivingNotify;
    private ImageView mIvGiftGivingSpeakNotify;
    private ImageView mIvBack, mIvMenu;
    private TextView mTvTitle;
    private CircleBorderImageView mCivAvatar;
    private TextView mTvGrabHometownNum;
    //    private SmartRefreshLayout mSrlRefresh;
    private LMRecyclerView mRvVideo;
    private LinearLayout mLlNoVideoTip;
    private LinearLayout mLlMyTurnupHometown, mLlMyFollow, mLlMyFans;
    private TextView mTvPublic;
    private TextView mTvHometown;
    //    private TextView mTvHometownSetting;
    private TextView mTvHomeAddressSetting;
    //    private TextView mTvRole;
    private ImageView mIvRole, mIvRoleGeneralUser;
    private TextView mTvNickName;
    private TextView mTvAllHometown;
    private TextView mTvTurnUpHometown;
    private TextView mTvMyFollow;
    private TextView mTvMyFans;
    private TextView mTvMyVideoCount;
    private ImageView mIvGiftGiving;
    private DrawerLayout drawer;
    private NavigationView navigationView;
    private TextView mTvAuth;
    private Switch mTogglePrivacySetting;
    private Switch mToggleSquareAirPlaneAnimSetting;
    private Switch mToggleSquareAirPlaneAnimSoundSetting;
    private Switch mToggleSquareCardSetting;
    private Switch mToggleSquareChannelShopSetting;
    private Switch mToggleSquareDanmakuSetting;
    private LinearLayout mLlSquareChannelShopSetting;
    private LinearLayout mLlSquareDanmakuSetting;
    private TextView mTvCloseMenu;
    private View mLineHeader;
    private TextView mTvHomeTone;
    private TextView mTvHomeToneLable;
    private LinearLayout mLlHomeToneLable;
    private RelativeLayout mRlIndicator;
    private FrameLayout mFlHomeToneLable;
    private Indicator mIndicatorVoice;
    private ImageView mIvHomeToneStatus;
    private TextView mTvSetBackground;
    private ImageView mIvHeader;
    private TextView mTvPrivacySetting;
    private TextView mTvSquareAirPlaneAnimSetting;
    private TextView mTvSquareAirPlaneAnimSoundSetting;
    private TextView mTvMakeCard;
    private ImageView mIvGiftGivingSpeak;
//    private TextView mTvSpecialtyStore;
    private TextView mTvStoreManagerSetting;
    private ImageView mIvGoodsReceipt;
    private Toolbar mToolbar;
    private TabIndicator tabIndicator;
    private ViewPager viewPager;
    private ImageView mIvInStore;
    private ImageView mIvDirectory;
    private ImageView mIvSmartCard;

    private ImageView mIvPicRole;
    private AnimatorImageView mAivPrimaryAgent;


    private MyPageVideoAdapter myPageVideoAdapter;
    private GridLayoutManager gridLayoutManager;

    private MyVideoPresenterImpl myVideoPresenter;
    private WebmasterApplyPresenterImpl webmasterApplyPresenter;
    private CheckBlackPresenterImpl checkBlackPresenter;
    private AddVoicePresenterImpl addVoicePresenter;
    private UpdateVoicePresenterImpl updateVoicePresenter;
    private UpdateBackgroundPresenterImpl updateBackgroundPresenter;
    private MyPageConfigruePresenterImpl myPageConfigruePresenter;
    private int currentPage = 1;
    private String homeToneVoiceUrl;
    private boolean delHomeTone;
    private Player mPlayer;
    private LoadingDialog mLoadingDialog;
    private HomeToneRecordDialog mHomeToneRecordDialog;

    private CustomPagerAdapter mPagerAdapter;

    private int configure2;
    private int configure3;

    private int videoCount,imageCount;

    private MyImagesFragment myImagesFragment;
    private int currentFragmentIndex;

    private boolean isCreate;

    @Override
    protected int getLayoutId() {
        return R.layout.activity_my_page;
    }

    @Override
    public String getPAGE() {
        return PointConstant.MeInfoPage.PAGE;
    }

    public static void intentStart(Activity act) {
        if (act == null) return;
        Intent intent = new Intent(act, MyPageActivity.class);
        act.startActivity(intent);
        act.overridePendingTransition(R.anim.push_up_in, R.anim.push_up_out);
    }
    public static void intentStart(Context context) {
        if (context == null) return;
        Intent intent = new Intent(context, MyPageActivity.class);
        context.startActivity(intent);
    }

    public static void intentStart(Context context,boolean showRightMenuLayout) {
        if (context == null) return;
        Intent intent = new Intent(context, MyPageActivity.class);
        intent.putExtra(KEY_SHOW_RIGHT_MENU_LAYOUT,showRightMenuLayout);
        context.startActivity(intent);
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        initialize();

    }

    @Override
    protected void onResume() {
        super.onResume();
        boolean isShow = false;
        if (!isCreate){
            isShow = getIntent().getBooleanExtra(KEY_SHOW_RIGHT_MENU_LAYOUT,false);
            isCreate = true;
        }
        initDatas(isShow);
    }

    private void initialize() {
        MainHandler.get().register(this);
        DataObservable.getInstance().addObserver(this);
        TTVideoActUtils.addTTActivity(this);
        StatusBarUtil.translucentStatusBar(this, true, false);
        //重新计算view留出虚拟按键显示区域
        AndroidBug54971Workaround.assistActivity(findViewById(android.R.id.content));

        mPlayer = new Player(MainHandler.get());//初始化播放器

        mLoadingDialog = new LoadingDialog(this);
        mHomeToneRecordDialog = new HomeToneRecordDialog(this);
        mHomeToneRecordDialog.setOnHomeToneRecordListener(this);

        myVideoPresenter = new MyVideoPresenterImpl(this);
        webmasterApplyPresenter = new WebmasterApplyPresenterImpl(this);
        checkBlackPresenter = new CheckBlackPresenterImpl(this);
        addVoicePresenter = new AddVoicePresenterImpl(this);
        updateVoicePresenter = new UpdateVoicePresenterImpl(this);
        updateBackgroundPresenter = new UpdateBackgroundPresenterImpl(this);
        myPageConfigruePresenter = new MyPageConfigruePresenterImpl(this);

        mAppBarLayout = findViewById(R.id.appbar_layout);
        mIvBack = findViewById(R.id.iv_my_page_back);
        mIvMenu = findViewById(R.id.iv_my_page_menu);
        mTvTitle = findViewById(R.id.tv_title);
        mCivAvatar = findViewById(R.id.civ_avatar);
        mTvGrabHometownNum = findViewById(R.id.tv_grab_hometown_num);
//        mSrlRefresh = findViewById(R.id.srl_refresh);
        mLlMyTurnupHometown = findViewById(R.id.ll_turnup_hometown);
        mLlMyFollow = findViewById(R.id.ll_my_follow);
        mLlMyFans = findViewById(R.id.ll_my_fans);
        mTvHometown = findViewById(R.id.tv_hometown);
        mTvPublic = findViewById(R.id.tv_public);
        mTvHomeAddressSetting = findViewById(R.id.tv_home_address_setting);
//        mTvRole = findViewById(R.id.tv_role);
        mIvRole = findViewById(R.id.iv_role);
        mIvRoleGeneralUser = findViewById(R.id.iv_role_general_user);
        mTvNickName = findViewById(R.id.tv_nickname);
        mTvAllHometown = findViewById(R.id.tv_all_hometown);
        mTvTurnUpHometown = findViewById(R.id.tv_turnup_hometown);
        mTvMyFollow = findViewById(R.id.tv_my_follow);
        mTvMyFans = findViewById(R.id.tv_my_fans);
        mTvMyVideoCount = findViewById(R.id.tv_my_video_count);
        mIvGiftGiving = findViewById(R.id.iv_gift_giving);
        mIvSmartCard = findViewById(R.id.iv_smart_business_card);

        mIvPicRole = findViewById(R.id.iv_pic_role);
        mAivPrimaryAgent = findViewById(R.id.iv_primary_agent);



        mRvVideo = findViewById(R.id.rv_my_page_video);
        //解决NestedScrollView 中 RecyclerView 滑动冲突
//        mRvVideo.setNestedScrollingEnabled(false);//会导致recyclerview加载更多失效
        mLlNoVideoTip = findViewById(R.id.ll_no_vodeo_tip);
        drawer = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        mTvAuth = findViewById(R.id.tv_auth);
        mTvPrivacySetting = findViewById(R.id.tv_privacy_setting);
        mTvSquareAirPlaneAnimSetting = findViewById(R.id.tv_square_airplane_anim_setting);
        mTvSquareAirPlaneAnimSoundSetting = findViewById(R.id.tv_square_airplane_anim_sound_setting);
        mTogglePrivacySetting = findViewById(R.id.toggle_privacy_setting);
        mToggleSquareAirPlaneAnimSetting = findViewById(R.id.toggle_square_airplane_anim_setting);
        mToggleSquareAirPlaneAnimSoundSetting = findViewById(R.id.toggle_square_airplane_anim_sound_setting);
        mToggleSquareCardSetting = findViewById(R.id.toggle_square_card_setting);
        mToggleSquareChannelShopSetting = findViewById(R.id.toggle_square_light_channel_shop_setting);
        mLlSquareChannelShopSetting = findViewById(R.id.ll_square_channel_shop_setting);
        mToggleSquareDanmakuSetting = findViewById(R.id.toggle_square_danmaku_setting);
        mLlSquareDanmakuSetting = findViewById(R.id.ll_square_danmaku_setting);
        mTvCloseMenu = findViewById(R.id.tv_close_menu);
        mLineHeader = findViewById(R.id.line_header);
        mTvHomeTone = findViewById(R.id.tv_set_home_tone);
        mLlHomeToneLable = findViewById(R.id.ll_home_tone_lable);
        mRlIndicator = findViewById(R.id.rl_indicator);
        mTvHomeToneLable = findViewById(R.id.tv_home_tone_lable);
        mFlHomeToneLable = findViewById(R.id.fl_home_tone_lable);
        mIndicatorVoice = findViewById(R.id.indicator_voice);
        mIvHomeToneStatus = findViewById(R.id.iv_home_tone_status);
        mTvSetBackground = findViewById(R.id.tv_set_background);
        mIvHeader = findViewById(R.id.iv_header);
        mTvMakeCard = findViewById(R.id.tv_make_card);
        mIvGiftGivingSpeak = findViewById(R.id.iv_gift_giving_speak);
//        mTvSpecialtyStore = findViewById(R.id.tv_specialty_store);
        mTvStoreManagerSetting = findViewById(R.id.tv_store_manager_setting);
        mIvGoodsReceipt = findViewById(R.id.iv_goods_receipt);
        tabIndicator = findViewById(R.id.tab_indicator);
        viewPager = findViewById(R.id.view_pager);
        mIvInStore = findViewById(R.id.iv_in_store);
        mIvDirectory = findViewById(R.id.iv_directory);
        mToolbar = findViewById(R.id.toolbar);
        setSupportActionBar(mToolbar);

        gridLayoutManager = new GridLayoutManager(this, 3);//这里用线性宫格显示 类似于grid view
        //设置头部及底部View占据整行空间
        gridLayoutManager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                return (myPageVideoAdapter.isHeaderView(position) || myPageVideoAdapter.isBottomView(position)) ? gridLayoutManager.getSpanCount() : 1;
            }
        });
        mRvVideo.setLayoutManager(gridLayoutManager);

        myPageVideoAdapter = new MyPageVideoAdapter(this, this);
        myPageVideoAdapter.setHeaderVisible(false);
        myPageVideoAdapter.setFooterVisible(false);
        myPageVideoAdapter.setEndTextColor(R.color.color_BDBDBD);

        mRvVideo.setAdapter(myPageVideoAdapter);

        mAppBarLayout.addOnOffsetChangedListener(new AppBarStateChangeListener() {
            @Override
            public void onStateChanged(AppBarLayout appBarLayout, State state) {
//                if (mSrlRefresh == null) return;
                if (state == State.COLLAPSED) {
                    //折叠状态
//                    mSrlRefresh.setEnabled(false);
                    mIvBack.setImageResource(R.mipmap.ic_back_black);
                    mIvMenu.setImageResource(R.mipmap.ic_menu_black);
                    mTvTitle.setVisibility(View.VISIBLE);
                    StatusBarUtil.translucentStatusBar(MyPageActivity.this, true, true);
                } else if (state == State.EXPANDED) {
//                    mSrlRefresh.setEnabled(true);
                    mIvBack.setImageResource(R.mipmap.tt_icon_back_white);
                    mIvMenu.setImageResource(R.mipmap.ic_menu);
                    mTvTitle.setVisibility(View.GONE);
                    StatusBarUtil.translucentStatusBar(MyPageActivity.this, true, false);
                } else if (state == State.IDLE) {
//                    mSrlRefresh.setEnabled(false);
                }
            }
        });

        mRvVideo.setLoadMoreListener(new LMRecyclerView.OnLoadMoreListener() {
            @Override
            public void OnLoadMore() {
                currentPage++;
                sendMyVideoRequest(false);
            }
        });

       /* mSrlRefresh.setOnMultiPurposeListener(new SimpleMultiPurposeListener() {
            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                refreshLayout.finishRefresh();
                currentPage = 1;
                mRvVideo.setHasMore(true);
                myPageVideoAdapter.setLoadState(LeaderBoardAdapter.LOADING);
                sendMyVideoRequest(false);
                sendCheckBlackRequest();
            }
        });*/

        mIvBack.setOnClickListener(this);
        mIvMenu.setOnClickListener(this);
        mIvHeader.setOnClickListener(this);
        mIvRole.setOnClickListener(this);
        mIvRoleGeneralUser.setOnClickListener(this);
        mTvGrabHometownNum.setOnClickListener(this);
        mLlMyTurnupHometown.setOnClickListener(this);
        mLlMyFollow.setOnClickListener(this);
        mLlMyFans.setOnClickListener(this);
        mTvHomeAddressSetting.setOnClickListener(this);
        mTvHometown.setOnClickListener(this);
        mTvPublic.setOnClickListener(this);
        mTvAuth.setOnClickListener(this);
        mTvCloseMenu.setOnClickListener(this);
        mTvHomeTone.setOnClickListener(this);
        mLlHomeToneLable.setOnClickListener(this);
        mTvSetBackground.setOnClickListener(this);
        mTogglePrivacySetting.setOnCheckedChangeListener(this);
        mToggleSquareAirPlaneAnimSetting.setOnCheckedChangeListener(this);
        mToggleSquareCardSetting.setOnCheckedChangeListener(this);
        mToggleSquareChannelShopSetting.setOnCheckedChangeListener(this);
        mToggleSquareDanmakuSetting.setOnCheckedChangeListener(this);
        mTvMakeCard.setOnClickListener(this);
        mIvGiftGiving.setOnClickListener(this);
        mIvGiftGivingSpeak.setOnClickListener(this);
        mCivAvatar.setOnClickListener(this);
//        mTvSpecialtyStore.setOnClickListener(this);
        mTvStoreManagerSetting.setOnClickListener(this);
        mIvGoodsReceipt.setOnClickListener(this);
        mIvInStore.setOnClickListener(this);
        mIvDirectory.setOnClickListener(this);
        mIvSmartCard.setOnClickListener(this);
        initTabPager();
    }

    private void initTabPager () {
        List<Fragment> fragmentList = new ArrayList<>();
        fragmentList.add(MyVideoFragment.newInstance());
        fragmentList.add(myImagesFragment = MyImagesFragment.newInstance());
        fragmentList.add(MyFavFragment.newInstance());
        List<CharSequence> titleList = new ArrayList<>();
        titleList.add("视频(0)");
        titleList.add("图文(0)");
        titleList.add("收藏(0)");
        final CustomPagerAdapter mPagerAdapter = new CustomPagerAdapter(getSupportFragmentManager(), fragmentList, titleList);
        viewPager.setAdapter(mPagerAdapter);
        viewPager.setOffscreenPageLimit(fragmentList.size());
        viewPager.setOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {

            }

            @Override
            public void onPageSelected(int position) {
                currentFragmentIndex = position;
                setBottomIconVisible();
            }

            @Override
            public void onPageScrollStateChanged(int state) {

            }
        });
        tabIndicator.setupWithViewPager(viewPager);

    }

    private void initDatas(boolean isShowRightMenuLayout) {
        Log.e(TAG, "initDatas()......");
        mLlSquareDanmakuSetting.setVisibility(TTConfig.danmakuFunctionOpen?View.VISIBLE:View.GONE);
        refreshBlackData();
        sendCheckBlackRequest(isShowRightMenuLayout?1:0);
        sendMyVideoRequest(true);
        sendMyPageConfigrueRequest();
    }

    private void refreshBlackData () {

        if (TTConfig.userAccount != null) {
            boolean open = TTConfig.userAccount.getSetAircraftAnimation() == 1;
            setSwitchCheckedNoCallListener(mToggleSquareAirPlaneAnimSetting, open);

            boolean openSound = TTConfig.userAccount.getSetAircraftMusic() == 1;
            setSwitchCheckedNoCallListener(mToggleSquareAirPlaneAnimSoundSetting, open && openSound);
            mTvSquareAirPlaneAnimSoundSetting.setClickable(open);
            mToggleSquareAirPlaneAnimSoundSetting.setEnabled(open);

            boolean openDanmaku = TTConfig.userAccount.getSetNewyearBlessing() == 1;
            setSwitchCheckedNoCallListener(mToggleSquareDanmakuSetting, openDanmaku);
        }


        AddressInfo info = TTConfig.getUserHomeTown();
        if (info != null) {
//            mIvSmartCard.setVisibility(info.setCardSwith == 0 ? View.GONE : View.VISIBLE);
            if (!TextUtils.isEmpty(info.address)) {
                mIvDirectory.setVisibility(TTConfig.userAccount.isDfml()? View.VISIBLE : View.GONE);
            } else {
                mIvDirectory.setVisibility(View.GONE);
            }
            String addr = info.province + info.city + info.area + info.town;
            if (!TextUtils.isEmpty(addr)) {
                mTvHometown.setVisibility(View.VISIBLE);
                mTvHometown.setText(addr);
            } else {
                mTvHometown.setVisibility(View.GONE);
                mIvDirectory.setVisibility(View.GONE);
            }
        } else {
            mTvHometown.setVisibility(View.GONE);
            mIvDirectory.setVisibility(View.GONE);
        }

        refreshStatus();

        String homeNumber = TTConfig.getHomeNumber();
        if (!TextUtils.isEmpty(homeNumber)) {
            mTvGrabHometownNum.setTextColor(getResources().getColor(R.color.color_333333));
            mTvGrabHometownNum.setText(homeNumber);
            mTvGrabHometownNum.setEnabled(false);
        } else {
            mTvGrabHometownNum.setTextColor(getResources().getColor(R.color.color_FE7D02));
            mTvGrabHometownNum.setText(R.string.robbery_hometown_no);
            mTvGrabHometownNum.setEnabled(true);
        }
        if (TTConfig.userAccount != null) {
            mIvGoodsReceipt.setVisibility(TTConfig.userAccount.getHasPriVideoRelProduct() == 1 ? View.VISIBLE : View.GONE);
            String userName = TTConfig.userAccount.getUsername();
            if (!TextUtils.isEmpty(userName)) {
                userName = userName.replaceAll("(\\d{3})\\d{4}(\\d{4})", "$1****$2");
                if (userName.length() > 11) {
                    mTvNickName.setTextSize(getResources().getDimension(R.dimen.dp_10));
                }
            }
            mTvNickName.setText(userName);

            Glide.with(mContext).load(TTConfig.userAccount.getUserLog()).placeholder(R.mipmap.ic_avatar_place_holder).override(400,400).centerCrop().into(mCivAvatar);
            String shopId = TTConfig.userAccount.getShopId();
            if (!TextUtils.isEmpty(shopId)) {
                if (!shopId.equalsIgnoreCase("null")) {
//                    mTvSpecialtyStore.setVisibility(View.VISIBLE);
                    mIvInStore.setVisibility(View.VISIBLE);
                } else {
//                    mTvSpecialtyStore.setVisibility(View.GONE);
                    mIvInStore.setVisibility(View.GONE);
                }
            } else {
//                mTvSpecialtyStore.setVisibility(View.GONE);
                mIvInStore.setVisibility(View.GONE);
            }
        }

        refreshRole();
    }

    public void toggleMenuDrawer(boolean open) {
        if (drawer == null) return;
        if (open) {
            drawer.closeDrawer(GravityCompat.END);
        } else {
            drawer.openDrawer(GravityCompat.END);
        }
    }

    private void refreshRole() {
        TTUserAccount userAccount = TTConfig.userAccount;
        if (userAccount != null) {
            int mRole = userAccount.getRole();
            setSwitchCheckedNoCallListener(mTogglePrivacySetting,userAccount.getSetPrivacy() == 1);
            setSwitchCheckedNoCallListener(mToggleSquareCardSetting,userAccount.getSetCardSwith() == 1);
            setSwitchCheckedNoCallListener(mToggleSquareChannelShopSetting,userAccount.getOffLinePointSquareLightFlg() == 1);
            mLlSquareChannelShopSetting.setVisibility(userAccount.getOffLinePointshopId()>0?View.VISIBLE:View.GONE);
            mTvStoreManagerSetting.setVisibility(userAccount.getOffLineshopId() != 0 ? View.VISIBLE : View.GONE);
           /* if (mRole == 0) {//普通用户
                mLineHeader.setVisibility(View.VISIBLE);
                mTvAuth.setVisibility(View.VISIBLE);
                mTvAuth.setText(R.string.application_webmaster);
            } else if (mRole == 1) {//站长
                mLineHeader.setVisibility(View.VISIBLE);
                mTvAuth.setVisibility(View.VISIBLE);
                mTvAuth.setText(R.string.auth_recorder);
            } else if (mRole == 2|| mRole == 3 || mRole == 4){//记录员，店长，预备站长
                mLineHeader.setVisibility(View.GONE);
                mTvAuth.setVisibility(View.GONE);
            }*/

            if (userAccount.getHeadPicType() == 1) {//普通用户
                mIvPicRole.setVisibility(View.INVISIBLE);
                mAivPrimaryAgent.setVisibility(View.GONE);
            } else if (userAccount.getHeadPicType() == 2) {//村文建代表
                mIvPicRole.setVisibility(View.VISIBLE);
                mAivPrimaryAgent.setVisibility(View.GONE);
                mIvPicRole.setImageResource(R.mipmap.ic_square_user_marker_village_representative);
            } else if (userAccount.getHeadPicType() == 3) {//站长
                mIvPicRole.setVisibility(View.VISIBLE);
                mAivPrimaryAgent.setVisibility(View.GONE);
                mIvPicRole.setImageResource(R.mipmap.ic_square_user_marker_webmaster);
            } else if (userAccount.getHeadPicType() == 4) {//一级代理商
                mIvPicRole.setVisibility(View.INVISIBLE);
                mAivPrimaryAgent.setVisibility(View.VISIBLE);
            } else if (userAccount.getHeadPicType() == 5) {//店长
                mIvPicRole.setVisibility(View.VISIBLE);
                mAivPrimaryAgent.setVisibility(View.GONE);
                mIvPicRole.setImageResource(R.mipmap.ic_square_user_marker_store_manager);
            }
        }
    }

    private void setSwitchCheckedNoCallListener(Switch switchBtn,boolean isChecked){
        switchBtn.setOnCheckedChangeListener(null);
        switchBtn.setChecked(isChecked);
        switchBtn.setOnCheckedChangeListener(this);
    }

    private void refreshStatus() {
        TTUserAccount userAccount = TTConfig.userAccount;
        if (userAccount != null) {
            if (userAccount.getRole() == -1) {//普通用户
//                mTvRole.setVisibility(View.GONE);
                mIvRole.setImageResource(R.mipmap.ic_general_user);
                mIvRoleGeneralUser.setVisibility(View.VISIBLE);
                mIvRole.setVisibility(View.GONE);
//                mTvHomeAddressSetting.setVisibility(View.VISIBLE);
//                mLineSetAddr.setVisibility(View.VISIBLE);
            } else if (userAccount.getRole() == 0) {//初始化用户(预备村代表未完成任务)
//                mTvRole.setVisibility(View.GONE);
                mIvRole.setImageResource(R.mipmap.ic_pre_village_representative_init);
                mIvRoleGeneralUser.setVisibility(View.GONE);
                mIvRole.setVisibility(View.VISIBLE);
//                mTvHomeAddressSetting.setVisibility(View.VISIBLE);
//                mLineSetAddr.setVisibility(View.VISIBLE);
            } else if (userAccount.getRole() == 1) {//站长
//                mTvRole.setVisibility(View.VISIBLE);
//                mTvRole.setText("我是站长");
                mIvRole.setImageResource(R.mipmap.ic_webmaster);
                mIvRoleGeneralUser.setVisibility(View.GONE);
                mIvRole.setVisibility(View.VISIBLE);
//                mTvHomeAddressSetting.setVisibility(View.GONE);
//                mLineSetAddr.setVisibility(View.GONE);
            } else if (userAccount.getRole() == 2) {//村文建代表
//                mTvRole.setVisibility(View.VISIBLE);
//                mTvRole.setText("我是记录员");
                mIvRole.setImageResource(R.mipmap.ic_village_representative);
                mIvRoleGeneralUser.setVisibility(View.GONE);
                mIvRole.setVisibility(View.VISIBLE);
//                mTvHomeAddressSetting.setVisibility(View.VISIBLE);
//                mLineSetAddr.setVisibility(View.VISIBLE);
            } else if (userAccount.getRole() == 3) {//预备村文建代表
//                mTvRole.setVisibility(View.VISIBLE);
//                mTvRole.setText("我是店长");
                mIvRole.setImageResource(R.mipmap.ic_pre_village_representative);
                mIvRoleGeneralUser.setVisibility(View.GONE);
                mIvRole.setVisibility(View.VISIBLE);
//                mTvHomeAddressSetting.setVisibility(View.VISIBLE);
//                mLineSetAddr.setVisibility(View.VISIBLE);
            } else if (userAccount.getRole() == 4) {//预备站长
//                mTvRole.setVisibility(View.VISIBLE);
//                mTvRole.setText("我是预备站长");
                /*mIvRole.setImageResource(R.mipmap.ic_preliminary_stationmaster);
                mIvRoleGeneralUser.setVisibility(View.GONE);
                mIvRole.setVisibility(View.VISIBLE);
                mTvHomeAddressSetting.setVisibility(View.VISIBLE);
                mLineSetAddr.setVisibility(View.VISIBLE);*/
            }
        } else {
            Log.e(TAG, "refreshStatus()-userAccount == null");
        }
    }

    protected void needShowHomeToneNotify() {
        String userId = TTConfig.getUserId();
        boolean result = ConfigLocal.needHomeToneGuide(this, userId);
        if (result) {
            ViewStub stub = (ViewStub) findViewById(R.id.stub_home_tone_notify);
            if (stub != null) {
                FrameLayout fl = (FrameLayout) stub.inflate();
                mIvHomeToneNotify = fl.findViewById(R.id.iv_home_tone_stub);
                mIvHomeToneNotify.setImageResource(R.mipmap.img_stub_home_tone);
                FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) mIvHomeToneNotify.getLayoutParams();
                mIvHomeToneNotify.setLayoutParams(lp);
                initHomeTomeImageNotifyListener(fl);
                ConfigLocal.updateHomeToneGuide(this, userId, false);
            }
        } else {
            needShowGiftGivingNotify();//送礼引导页
        }
    }

    protected void needShowGiftGivingNotify() {
        String userId = TTConfig.getUserId();
        boolean result = ConfigLocal.needGiftGivingGuide(this, userId);
        if (result) {
            if (configure2 == 1) {
                ViewStub stub = (ViewStub) findViewById(R.id.stub_gift_giving_notify);
                if (stub != null) {
                    FrameLayout fl = (FrameLayout) stub.inflate();
                    mIvGiftGivingNotify = fl.findViewById(R.id.iv_gift_giving_stub);
                    mIvGiftGivingNotify.setImageResource(R.mipmap.img_stub_gift_giving);
                    FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) mIvGiftGivingNotify.getLayoutParams();
                    mIvGiftGivingNotify.setLayoutParams(lp);
                    initGiftGivingImageNotifyListener(fl);
                    ConfigLocal.updateGiftGivingGuide(this, userId, false);
                }
            } else {
                needShowGiftGivingSpeakNotify();//送礼说引导页
            }
        } else {
            needShowGiftGivingSpeakNotify();//送礼说引导页
        }
    }

    protected void needShowGiftGivingSpeakNotify() {
        String userId = TTConfig.getUserId();
        boolean result = ConfigLocal.needGiftGivingSpeakGuide(this, userId);
        if (result) {
            if (configure3 == 1) {
                ViewStub stub = (ViewStub) findViewById(R.id.stub_gift_giving_speak_notify);
                if (stub != null) {
                    FrameLayout fl = (FrameLayout) stub.inflate();
                    mIvGiftGivingSpeakNotify = fl.findViewById(R.id.iv_gift_giving_speak_stub);
                    mIvGiftGivingSpeakNotify.setImageResource(R.mipmap.img_stub_gift_giving_speak);
                    FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) mIvGiftGivingSpeakNotify.getLayoutParams();
//                lp.leftMargin = ResUtils.getDimenPixRes(isPlay ? R.dimen.px_36 : R.dimen.px_26);
                    mIvGiftGivingSpeakNotify.setLayoutParams(lp);
                    initGiftGivingSpeakImageNotifyListener(fl);
                    ConfigLocal.updateGiftGivingSpeakGuide(this, userId, false);
                }
            }
        }
    }

    private void initHomeTomeImageNotifyListener(final View view) {
        if (view == null) return;
        view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                view.setVisibility(View.GONE);
//                homeToneVoiceRecord();
                needShowGiftGivingNotify();//送礼引导页
            }
        });
    }

    private void initGiftGivingImageNotifyListener(final View view) {
        if (view == null) return;
        view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                view.setVisibility(View.GONE);
                needShowGiftGivingSpeakNotify();//送礼说引导页
            }
        });
    }

    private void initGiftGivingSpeakImageNotifyListener(final View view) {
        if (view == null) return;
        view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                view.setVisibility(View.GONE);
            }
        });
    }

    private void sendMyVideoRequest(boolean showLoading) {
        if (myVideoPresenter == null) return;
        MyVideoParm parm = new MyVideoParm();
        parm.type = 1;
        parm.pageNo = currentPage;
        parm.pageSize = WebConfig.PERSONAL_VIDEO_PAGE_SIZE;
        parm.userId = DataConversionUtil.valueOfString(TTConfig.getUserId());
        myVideoPresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.MY_VIDEO_URL),
                WebConfig.getHttpHeaderParm(this), JSON.toJSONString(parm));
        if (showLoading) {
//            PromptHelper.showLoadingDialog(this, getString(R.string.loading));
            mLoadingDialog.setMessage(getString(R.string.loading));
            mLoadingDialog.show();
        }
    }

    private void sendWebmasterApplyRequest() {
        if (TTConfig.userAccount == null) {
            ToastUtils.show(this, R.string.log_first);
            return;
        }
        if (TTConfig.userAccount.getIsSetAddress() != 1 || TTConfig.getUserHomeTown() == null) {
            showNoSetTownDialog();
            return;
        }
        if (webmasterApplyPresenter == null) return;
        WebmasterApplyParm parm = new WebmasterApplyParm();
        parm.userId = DataConversionUtil.valueOfString(TTConfig.getUserId());
        parm.mbphn = TTConfig.getUserName();
        parm.parentUserId = 0;

        webmasterApplyPresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.WEBMAST_APPLY_URL),
                WebConfig.getHttpHeaderParm(this), JSON.toJSONString(parm));

//        PromptHelper.showLoadingDialog(this, getString(R.string.loading));
        mLoadingDialog.setMessage(getString(R.string.loading));
        mLoadingDialog.show();
    }

    private void sendCheckBlackRequest(int type) {
        if (checkBlackPresenter == null) return;
        CheckBlackParm parm = new CheckBlackParm();
        parm.userId = TTConfig.getUserId();
        parm.mbphn = TTConfig.getUserName();
        Location location = LocationUtils.getInstance(this).getLocation();
        if (location != null) {
            parm.latitude = location.getLatitude();
            parm.longitude = location.getLongitude();
        }
        AddressInfo info = TTConfig.getUserHomeTown();
        if (info != null) {
            parm.city = info.city;
        }
        checkBlackPresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.CHECK_BLACK_URL),
                WebConfig.getHttpHeaderParm(this), JSON.toJSONString(parm),type);
    }

    private void sendAddVoiceRequest(String voiceUrl, int voiceLength) {
        //如果已经设置家乡音则调用修改接口更新家乡音
        if (!TextUtils.isEmpty(homeToneVoiceUrl)) {
            sendUpdateVoiceRequest(voiceUrl, voiceLength, false);
            return;
        }
        if (addVoicePresenter == null) return;
        AddVoiceParm parm = new AddVoiceParm();
        parm.userId = TTConfig.getUserId();
        parm.voiceUrl = voiceUrl;
        parm.voiceLength = voiceLength;
        parm.videoType = 1;

        addVoicePresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.ADD_VOICE_URL),
                WebConfig.getHttpHeaderParm(this), JSON.toJSONString(parm));
    }

    private void sendUpdateVoiceRequest(String homeToneVoiceUrl, int voiceLength, boolean delHomeTone) {
        this.delHomeTone = delHomeTone;
        if (updateVoicePresenter == null) return;
        if (TextUtils.isEmpty(homeToneVoiceUrl)) {
            ToastUtils.show(this, R.string.not_set_hometown_voice_tip);
            return;
        }
        UpdateVoiceParm parm = new UpdateVoiceParm();
        parm.userId = TTConfig.getUserId();
        parm.voiceUrl = homeToneVoiceUrl;
        parm.voiceLength = voiceLength;
        parm.isDel = delHomeTone ? 1 : 0;

        updateVoicePresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.UPDATE_VOICE_URL),
                WebConfig.getHttpHeaderParm(this), JSON.toJSONString(parm));
    }

    private void sendUpdateBackgroundRequest(String picUrl) {
        if (updateBackgroundPresenter == null) return;
        UpdateBackgroundParm parm = new UpdateBackgroundParm();
        parm.userId = TTConfig.getUserId();
        parm.backgroundPic = picUrl;

        updateBackgroundPresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.UPDATE_BACKGROUND_URL),
                WebConfig.getHttpHeaderParm(this), JSON.toJSONString(parm));
    }

    private void sendMyPageConfigrueRequest() {
        if (myPageConfigruePresenter == null) return;
        myPageConfigruePresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.MYPAGE_CONFIGURE_INFO_URL),
                WebConfig.getHttpHeaderParm(this), null);

    }

    private void showMyVideoData(MyVideoReq data, String msg) {
        Log.e(TAG, "showMyVideoData().....");
        if (data == null) {
            mLlNoVideoTip.setVisibility(View.VISIBLE);
            mRvVideo.setVisibility(View.INVISIBLE);
            ToastUtils.show(mContext, msg);
            return;
        }
        if (data.result == null) {
            mLlNoVideoTip.setVisibility(View.VISIBLE);
            mRvVideo.setVisibility(View.INVISIBLE);
            ToastUtils.show(mContext, msg);
            return;
        }
        mTvAllHometown.setText(data.result.homePeopleCount + "");
        mTvTurnUpHometown.setText(data.result.headlineCount + "");
        mTvMyFollow.setText(data.result.followCount + "");
        mTvMyFans.setText(data.result.fansCount + "");
        mTvMyVideoCount.setText("(" + data.result.videoNum + ")");
        homeToneVoiceUrl = data.result.voiceUrl;
        if (!TextUtils.isEmpty(data.result.backgroundPic)) {
//            Glide.with(this).load(data.result.backgroundPic).dontAnimate().into(mIvHeader);
            Glide.with(mContext).load(data.result.backgroundPic).asBitmap().into(new SimpleTarget<Bitmap>() {
                @Override
                public void onResourceReady(Bitmap resource, GlideAnimation<? super Bitmap> glideAnimation) {
                    mIvHeader.setImageBitmap(resource);
                }
            });
        } else {
            Glide.with(this).load(R.mipmap.img_my_page_header).into(mIvHeader);
        }
        if (!TextUtils.isEmpty(homeToneVoiceUrl)) {
            mTvHomeToneLable.setText(R.string.my_hometown_voice);
            mIvHomeToneStatus.setImageResource(R.mipmap.ic_home_tone_play);
        } else {
            mTvHomeToneLable.setText(R.string.record_my_hometown_voice);
            mIvHomeToneStatus.setImageResource(R.mipmap.ic_unrecord);
        }

        if (data.result.data == null) {
            if (currentPage == 1) {
                mLlNoVideoTip.setVisibility(View.VISIBLE);
                mRvVideo.setVisibility(View.INVISIBLE);
                myPageVideoAdapter.clear();
                myPageVideoAdapter.notifyDataSetChanged();
            } else {
                mRvVideo.setHasMore(false);
                myPageVideoAdapter.setLoadState(LeaderBoardAdapter.LOADING_END);
            }
            return;
        }
        if (currentPage == 1) {
            myPageVideoAdapter.clear();
            mLlNoVideoTip.setVisibility(data.result.data.size() == 0 ? View.VISIBLE : View.GONE);
            mRvVideo.setVisibility(data.result.data.size() == 0 ? View.INVISIBLE : View.VISIBLE);
        } else {
            mRvVideo.setVisibility(View.VISIBLE);
        }

        myPageVideoAdapter.setFooterVisible(true);
        myPageVideoAdapter.add(data.result.data);
        if (data.result.data.size() < WebConfig.PERSONAL_VIDEO_PAGE_SIZE) {
            mRvVideo.setHasMore(false);
            myPageVideoAdapter.setLoadState(LeaderBoardAdapter.LOADING_END);
        } else {
            mRvVideo.setHasMore(true);
            myPageVideoAdapter.setLoadState(LeaderBoardAdapter.LOADING);
        }
        myPageVideoAdapter.notifyDataSetChanged();

    }

    @Override
    protected TTMyPagePresenterImpl createPresenter() {
        return new TTMyPagePresenterImpl(this);
    }

    @Override
    protected void initView() {

    }

    @Override
    protected void initToolBar() {

    }

    @Override
    protected void initData() {

    }

    @Override
    protected void registerListener() {
        mTvNickName.setOnClickListener(this);
    }

    @Override
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        PointPathListManage.setClickName(PointConstant.MeInfoPage.CLICK_VIDEO);
        TTPlayVideoActivity.start(MyPageActivity.this, TTPlayVideoActivity.TYPE_MY_VIDEO,
                currentPage, WebConfig.PERSONAL_VIDEO_PAGE_SIZE, myPageVideoAdapter.getDatas(), position);
    }

    @Override
    public void onClick(View v) {
        super.onClick(v);
        int id = v.getId();
        if (id == R.id.iv_my_page_back) {
            finish();
        } else if (id == R.id.iv_my_page_menu) {
            toggleMenuDrawer(false);
            /*PrivacySettingDialog privacySettingDialog = new PrivacySettingDialog(this);
            privacySettingDialog.setOnPrivacySetListener(new PrivacySettingDialog.OnPrivacySetListener(){

                @Override
                public void OnApplyAuth(int role) {
                    if (role == 0) {//申请站长
                        WebmasterApplyConfirmDialog webmasterApplyConfirmDialog = new WebmasterApplyConfirmDialog(MyPageActivity.this);
                        webmasterApplyConfirmDialog.setOnWebmasterApplyConfirmListener(new WebmasterApplyConfirmDialog.OnWebmasterApplyConfirmListener() {
                            @Override
                            public void OnWebmasterApplyConfirm() {
                                sendWebmasterApplyRequest();
                            }
                        });
                        webmasterApplyConfirmDialog.show();
                    } else if (role == 1) {//授权记录员
                        TTScorerActivity.start(MyPageActivity.this);
                    }
                }

                @Override
                public void OnPrivacySet(int isSet) {
                    sendSetPrivacyRequest(isSet);
                }
            });
            privacySettingDialog.show();*/

        } else if (id == R.id.iv_header) {
            showSetBackgroundDlg(true);
        } else if (id == R.id.iv_role_general_user) {
            TTUserAccount userAccount = TTConfig.userAccount;
            if (userAccount == null) {
                ToastUtils.show(this, R.string.log_first);
                return;
            }
            TTConfig.isBindPhone(getContext(), new TTBindPhoneStatusListener() {
                @Override
                public void onResult(boolean isBind) {
                    if (isBind){
                        MyPromotionCodeActivity.intentStart(MyPageActivity.this);
                    }
                }
            });
        } else if (id == R.id.iv_role) {
            TTUserAccount userAccount = TTConfig.userAccount;
            if (userAccount == null) {
                ToastUtils.show(this, R.string.log_first);
                return;
            }
            MyLevelActivity.intentStart(this);
        } else if (id == R.id.tv_grab_hometown_num) {
            if (TTConfig.userAccount == null) {
                ToastUtils.show(this, R.string.log_first);
                return;
            }
            if (TTConfig.userAccount.getIsSetAddress() != 1 || TTConfig.getUserHomeTown() == null) {
                ToastUtils.show(this, R.string.set_home_address_first);
                return;
            }
            GrabHometownNumberActivity.intentStart(this, REQUEST_CODE_HOME_TOWN_NUM);
        } else if (id == R.id.ll_turnup_hometown) {
            PointPathListManage.setClickName(PointConstant.MeInfoPage.CLICK_HOEM_USER_NUM);
            if (TTConfig.userAccount == null) {
                ToastUtils.show(this, R.string.log_first);
                return;
            }
            if (TTConfig.userAccount.getIsSetAddress() != 1 || TTConfig.getUserHomeTown() == null) {
                ToastUtils.show(this, R.string.set_home_address_first);
                return;
            }
//            TTHometownCircleActivity.intentStart(this);
            TTHomeCircleActivity.start(this);
        } else if (id == R.id.ll_my_follow) {
            PointPathListManage.setClickName(PointConstant.MeInfoPage.CLICK_MY_FOLLOW);
            MyFollowActivity.intentStart(this);
        } else if (id == R.id.ll_my_fans) {
            PointPathListManage.setClickName(PointConstant.MeInfoPage.CLICK_MY_FANS);
            MyFansActivity.intentStart(this);
        } else if (id == R.id.tv_home_address_setting) {
            setHomeAddr();
        } else if (id == R.id.tv_hometown) {
            setHomeAddr();
        } else if (id == R.id.tv_public) {
            TTVideoRecodeManage.getInstance().startRecordVideoPage(this,getSupportFragmentManager());
        } else if (id == R.id.tv_auth) {
            TTUserAccount userAccount = TTConfig.userAccount;
            if (userAccount == null) {
                ToastUtils.show(this, R.string.log_first);
                return;
            }
            int role = userAccount.getRole();
            if (role == 0) {//申请站长
                WebmasterApplyConfirmDialog webmasterApplyConfirmDialog = new WebmasterApplyConfirmDialog(MyPageActivity.this);
                webmasterApplyConfirmDialog.setOnWebmasterApplyConfirmListener(new WebmasterApplyConfirmDialog.OnWebmasterApplyConfirmListener() {
                    @Override
                    public void OnWebmasterApplyConfirm() {
                        sendWebmasterApplyRequest();
                    }
                });
                webmasterApplyConfirmDialog.show();
            } else if (role == 1) {//授权记录员
                TTScorerActivity.start(MyPageActivity.this);
            }
        } else if (id == R.id.tv_close_menu) {
            toggleMenuDrawer(true);
        } else if (id == R.id.tv_set_home_tone) {
            homeToneVoiceRecord();
        } else if (id == R.id.ll_home_tone_lable) {
//            Drawable drawable= mContext.getResources().getDrawable(R.mipmap.ic_home_tone_playing);///这一步必须要做,否则不会显示.
//            drawable.setBounds(0,0,drawable.getMinimumWidth(),drawable.getMinimumHeight());
//            mTvHomeToneLable.setCompoundDrawables(null,null,drawable,null);

            playHomeTone();

        } else if (id == R.id.tv_set_background) {
            showSetBackgroundDlg(false);
        } else if (id == R.id.tv_make_card) {
            String homeNumber = TTConfig.getHomeNumber();
            if (TextUtils.isEmpty(homeNumber)) {
                ToastUtils.show(this, R.string.make_card_no_hometown_num_tip);
                return;
            }
            MyCardActivity.intentStart(this);
        } else if (id == R.id.iv_gift_giving) {
            if (viewPager.getCurrentItem() == 0) {
                TTUserAccount userAccount = TTConfig.userAccount;
                if (userAccount == null) {
                    ToastUtils.show(this, R.string.log_first);
                    return;
                }
                if (myPageVideoAdapter != null) {
                    if (myPageVideoAdapter.getItemCount() == 0) {
                        ToastUtils.show(this, R.string.gift_giving_no_video);
                        return;
                    }
                }
                MyPageSelectVideoActivity.intentStart(this);
            } else if (viewPager.getCurrentItem() == 1) {
                TTVideoRecodeManage.getInstance().startPublishPhoto(mActivity);
            }
        } else if (id == R.id.iv_gift_giving_speak) {
            TTUserAccount userAccount = TTConfig.userAccount;
            if (userAccount == null) {
                ToastUtils.show(this, getString(R.string.log_first));
                return;
            }
            GiftGivingActivity.start(this, 0);
        } else if (id == R.id.civ_avatar || id == R.id.tv_nickname) {
            MyMsgActivity.start(this, 0,homeToneVoiceUrl);
        } else if (id == R.id.tv_specialty_store) {
            if (TTConfig.userAccount != null) {
                TTConfig.goShop(mContext,TTConfig.userAccount.getShopId());
            }
        } else if (id == R.id.tv_store_manager_setting) {//店长设置
            TTShopLabelSetActivity.start(this);
        } else if (id == R.id.iv_goods_receipt) {
            //橱窗
            TTShopWindowActivity.start(this);
        } else if (id == R.id.iv_in_store) {
            if (TTConfig.userAccount != null) {
                TTConfig.goShop(mContext,TTConfig.userAccount.getShopId());
            }
        }else if (id == R.id.iv_directory){
            if (TTConfig.userAccount == null) return;
            if (!TTConfig.userAccount.isDfml()) return;
            if (TTConfig.getUserHomeTown() == null) return;
            WebActivity2.newInstance(this,"地方名录",TTConstant.getTtDirectory(TTConfig.getUserHomeTown().provinceId,TTConfig.getUserHomeTown().townId+""));
        }else if (id == R.id.iv_smart_business_card){
            TTUserCardInfoDialog dialog = new TTUserCardInfoDialog();
            dialog.show(getSupportFragmentManager(),TTConfig.getUserIdInt());
        }
    }

    private void setHomeAddr () {
        if (TTConfig.userAccount == null) {
            ToastUtils.show(this, R.string.log_first);
            return;
        }
        if (TTConfig.userAccount != null && TTConfig.userAccount.getRole() == 1) {
            new TTPromptDialog().setMsg(getString(R.string.set_home_address_tip))
                    .setBtnText(getString(R.string.close))
                    .show(getSupportFragmentManager(), "ttPromptDialog");
        } else {
            TTHomeTownSettingActivity.start(this);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.e(TAG, "onPause()......");
        if (mPlayer != null) {
            if (mPlayer.isPlaying()) {
                mPlayer.pause();
            }
        }
        if (mRlIndicator != null) {
            mRlIndicator.setVisibility(View.GONE);
        }
        if (mIvHomeToneStatus != null) {
            mIvHomeToneStatus.setVisibility(View.VISIBLE);
        }
        DataObservable.getInstance().setData(HomeToneRecordDialog.PAUSE_PLAYER);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        MainHandler.get().unregister(this);
        DataObservable.getInstance().deleteObserver(this);
        TTVideoActUtils.removeActivity(this);
        if (myVideoPresenter != null) {
            myVideoPresenter.detachView();
            myVideoPresenter = null;
        }
        if (webmasterApplyPresenter != null) {
            webmasterApplyPresenter.detachView();
            webmasterApplyPresenter = null;
        }
        if (checkBlackPresenter != null) {
            checkBlackPresenter.detachView();
            checkBlackPresenter = null;
        }
        if (addVoicePresenter != null) {
            addVoicePresenter.detachView();
            addVoicePresenter = null;
        }
        if (updateVoicePresenter != null) {
            updateVoicePresenter.detachView();
            updateVoicePresenter = null;
        }
        if (updateBackgroundPresenter != null) {
            updateBackgroundPresenter.detachView();
            updateBackgroundPresenter = null;
        }
        if (myPageConfigruePresenter != null) {
            myPageConfigruePresenter.detachView();
            myPageConfigruePresenter = null;
        }
        if (mPlayer != null) {
            mPlayer.close();
            mPlayer = null;
        }
        if (mLoadingDialog != null) {
            mLoadingDialog.dismiss();
            mLoadingDialog = null;
        }
        if (mHomeToneRecordDialog != null) {
            mHomeToneRecordDialog.dismiss();
            mHomeToneRecordDialog.onDestroy();
            mHomeToneRecordDialog = null;
        }
    }

    @Override
    public void OnMyVideo(MyVideoReq data, String msg) {
        if (isFinishing()) return;
        if (mLoadingDialog != null) {
            mLoadingDialog.dismiss();
        }
        showMyVideoData(data, msg);
    }

    @Override
    public void OnWebmasterApply(BaseReq data, String msg) {
        if (isFinishing()) return;
        if (mLoadingDialog != null) {
            mLoadingDialog.dismiss();
        }
        if (data == null) {
            ToastUtils.show(this, msg);
            return;
        }
        ToastUtils.show(this, R.string.successful_application);
        sendCheckBlackRequest(0);
    }

    @Override
    public void
    OnCheckBlack(CheckBlackReq data, String msg,int type) {
        if (isFinishing()) return;
        if (mLoadingDialog != null) {
            mLoadingDialog.dismiss();
        }
        if (type == 1) toggleMenuDrawer(false);
        if (data == null) {
            ToastUtils.show(this, msg);
            return;
        }
        if (data.result == null) {
            ToastUtils.show(this, msg);
            return;
        }

        TTConfig.userAccount = data.result;
        TTConfig.setUserHomeTown(data.result.getHeadlineHomeAddress());
        sendBroadcast(TTConstant.USER_ACCOUNT_CHANGE);

        refreshBlackData();
    }



    private void showNoSetTownDialog() {
        final NoTownDialog dialog = new NoTownDialog();
        dialog.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                TTHomeTownSettingActivity.start(MyPageActivity.this);
                dialog.dismiss();
            }
        });
        dialog.show(getSupportFragmentManager(), "NoTownDialog");
    }



    @Override
    public void update(Observable observable, Object data) {
        if (data instanceof Integer) {
            int action = (int) data;
            if (action == Constant.Action.SEND_CHECK_BLACK_REQUEST) {
                sendCheckBlackRequest(0);
            } else if (action == Constant.Action.CLOSE_MYPAGE_MENU) {
                toggleMenuDrawer(true);
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && data != null) {
            if (requestCode == REQUEST_CODE_HOME_TOWN_NUM) {
                String num = data.getStringExtra("homeTownNum");
                if (!TextUtils.isEmpty(num)) {
                    TTConfig.setHomeNumber(num);
                    mTvGrabHometownNum.setTextColor(getResources().getColor(R.color.color_333333));
                    mTvGrabHometownNum.setText(num);
                    mTvGrabHometownNum.setEnabled(false);
                }
            } else if (requestCode == SELECT_PIC_RESULT_CODE) {
                List<String> picPath = data.getStringArrayListExtra(MyPageSelectPicActivity.SELECT_PIC_KEY);
                if (picPath!=null && picPath.size()>0)
                uploadBackground(picPath.get(0));
            }
        }
    }

    @Override
    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
        int id = buttonView.getId();
        if (id == R.id.toggle_privacy_setting) {
            mBasePresenter.SetPrivacy(1,isChecked);
        } else if (id == R.id.toggle_square_airplane_anim_setting) {
            mBasePresenter.SetPrivacy(3,isChecked);

            if (TTConfig.userAccount!=null) {
                boolean openSound = TTConfig.userAccount.getSetAircraftMusic() == 1;
                setSwitchCheckedNoCallListener(mToggleSquareAirPlaneAnimSoundSetting, isChecked && openSound);
                mTvSquareAirPlaneAnimSoundSetting.setClickable(isChecked);
                mToggleSquareAirPlaneAnimSoundSetting.setEnabled(isChecked);
            }

        } else if (id == R.id.toggle_square_card_setting) {
            mBasePresenter.SetPrivacy(2,isChecked);
        }else if (id == R.id.toggle_square_light_channel_shop_setting){
            if (TTConfig.userAccount ==null){
                setSwitchCheckedNoCallListener(mToggleSquareChannelShopSetting,!isChecked);
                return;
            }
            if (isChecked ){
             if (!TTConfig.userAccount.getInfocompleted()){
                 showChannelNoLightDialog(1);
//                 setSwitchCheckedNoCallListener(mToggleSquareChannelShopSetting, false);
             }
            }
            mBasePresenter.updateChannelShopSetting(isChecked);
        }else if (id == R.id.toggle_square_airplane_anim_sound_setting){
            mBasePresenter.SetPrivacy(4,isChecked);
        }else if (id == R.id.toggle_square_danmaku_setting){
            mBasePresenter.SetPrivacy(5,isChecked);
        }
    }

    private void showChannelNoLightDialog(final int type) {
        final TTMsgDialog dialog = new TTMsgDialog();
        String msg = "您需要补充完整门店资料后才可点亮您的店铺。";
        String confirmText = "去补充" ;
        dialog.setMsg(msg);
        dialog.setConfirmClick(confirmText, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                    String url = TTConfig.netType.getType() == TTConstant.NetType.RELEASE.getType() ? TTConstant.TT_CHANNEL_SHOP_UPDATE_RELEASE : TTConstant.TT_CHANNEL_SHOP_UPDATE_DEBUG;
                    String encodeUrl = TTConfig.encryptUserInfoIntoURL(getContext(), url);
                    TTConfig.openWebView(getContext(), encodeUrl);
                dialog.dismiss();
            }
        });
        dialog.show(getSupportFragmentManager(), "TTMsgDialog");
    }



    @Override
    public void OnAddVoice(BaseReq data, String msg) {
        if (isFinishing()) return;
        if (mLoadingDialog != null) {
            mLoadingDialog.dismiss();
        }
        if (data == null) {
            ToastUtils.show(mContext, msg);
            return;
        }
        ToastUtils.show(mContext, R.string.hometown_voice_upload_success);
        sendMyVideoRequest(true);
    }

    /**
     * 上传家乡音到腾讯COS
     *
     * @param voicePath
     * @param voiceLength
     */
    private void uploadVoice(final String voicePath, final int voiceLength) {
        Loger.e(TAG, "uploadVoice()-voicePath = " + voicePath);
        COSManager.getInstance().upload(COSManager.Type.VOICE, voicePath, new COSManager.COSUploadListener() {

            @Override
            public void onProgress(int progress) {
                Loger.e(TAG, "uploadVoice()-onProgress-progress = " + progress);
            }

            @Override
            public void onUploadResult(boolean isSuccess, String msg, String filePath) {
                Loger.e(TAG, "uploadVoice()-onUploadResult-isSuccess = " + isSuccess);
                Loger.e(TAG, "uploadVoice()-onUploadResult-msg = " + msg);
                Loger.e(TAG, "uploadVoice()-onUploadResult-filePath = " + filePath);
                if (!isSuccess || TextUtils.isEmpty(filePath)) {
                    ToastUtils.show(mContext, msg);
                    return;
                }
                sendAddVoiceRequest(filePath, voiceLength);
            }
        });
    }

    /**
     * 上传个人主页背景图片到腾讯COS
     *
     * @param imgPath
     */
    private void uploadBackground(final String imgPath) {
        Loger.e(TAG, "uploadBackground()-imgPath = " + imgPath);
        COSManager.getInstance().upload(COSManager.Type.IMAGE, imgPath, new COSManager.COSUploadListener() {

            @Override
            public void onProgress(int progress) {
            }

            @Override
            public void onUploadResult(boolean isSuccess, String msg, String filePath) {
                Loger.e(TAG, "uploadBackground()-onUploadResult-isSuccess = " + isSuccess);
                Loger.e(TAG, "uploadBackground()-onUploadResult-msg = " + msg);
                Loger.e(TAG, "uploadBackground()-onUploadResult-filePath = " + filePath);
                if (!isSuccess || TextUtils.isEmpty(filePath)) {
                    ToastUtils.show(mContext, msg);
                    return;
                }
                sendUpdateBackgroundRequest(filePath);
            }
        });
    }

    /**
     * 获取文件路径获取文件名称
     *
     * @param path
     * @return
     */
    private String getFileNameByPath(String path) {
        String fileName = "";
        if (!TextUtils.isEmpty(path)) {
            File file = new File(path);
            if (file != null) {
                fileName = file.getName();
            }
        }
        return fileName;
    }

    @Override
    public void OnUpdateBackground(BaseReq data, String msg) {
        if (isFinishing()) return;
        if (mLoadingDialog != null) {
            mLoadingDialog.dismiss();
        }
        if (data == null) {
            ToastUtils.show(mContext, msg);
            return;
        }
        if (drawer.isDrawerOpen(GravityCompat.END)) {
            drawer.closeDrawer(GravityCompat.END);
        }
        ToastUtils.show(mContext, R.string.set_my_page_background_success);
        sendMyVideoRequest(true);
    }

    @Override
    public void handleMainMessage(Message message) {
        if (isFinishing()) return;
        switch (message.what) {
            case Player.PLAYER_PREPARING:
                break;
            case Player.PLAYER_BUFFERING_START:
                break;
            case Player.PLAYER_BUFFERING_END:
                break;
            case Player.PLAYER_PREPARED:
                break;
            case Player.PLAYER_PROGRESS_INFO:
                break;
            case Player.PLAYER_COMPLETE:
//                Drawable drawable= mContext.getResources().getDrawable(R.mipmap.ic_unrecord);///这一步必须要做,否则不会显示.
//                drawable.setBounds(0,0,drawable.getMinimumWidth(),drawable.getMinimumHeight());
//                mTvHomeToneLable.setCompoundDrawables(null,null,drawable,null);
                mRlIndicator.setVisibility(View.GONE);
                mIvHomeToneStatus.setImageResource(TextUtils.isEmpty(homeToneVoiceUrl) ? R.mipmap.ic_unrecord : R.mipmap.ic_home_tone_play);
                mIvHomeToneStatus.setVisibility(View.VISIBLE);
                break;
            case Player.PLAYER_ERROR:
                break;
            case Player.PLAYER_SEEK_END:
                break;
        }
    }

    /**
     * 权限检测
     *
     * @param permission
     * @return
     */
    private boolean hasPermission(String permission) {
        if (TextUtils.isEmpty(permission)) return false;

        boolean hasPermission = true;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(this, permission)
                    != PackageManager.PERMISSION_GRANTED) {
                hasPermission = false;
            }
        }
        Log.e(TAG, "hasPermission()-hasPermission = " + hasPermission);
        return hasPermission;
    }

    private void requestPermission(String[] permissions, int requestCode) {
        ActivityCompat.requestPermissions(this, permissions, requestCode);
    }

    @Override
    public void OnUpdateVoice(BaseReq data, String msg) {
        if (isFinishing()) return;
        if (mLoadingDialog != null) {
            mLoadingDialog.dismiss();
        }
        if (data == null) {
            ToastUtils.show(mContext, msg);
            return;
        }
        ToastUtils.show(mContext, delHomeTone ? R.string.hometown_voice_del_success : R.string.hometown_voice_update_success);
        sendMyVideoRequest(true);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == ACCESS_VOICE_PERMISSION_CODE) {
            if (hasPermission(Manifest.permission.RECORD_AUDIO) && hasPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
                homeToneVoiceRecord();
            }
        } else if (requestCode == ACCESS_BACKGROUND_PERMISSION_CODE) {
            if (hasPermission(Manifest.permission.READ_EXTERNAL_STORAGE)) {
                showSetBackgroundDlg(false);
            }
        }
    }

    private void homeToneVoiceRecord() {
        if (mPlayer != null) {
            if (mPlayer.isPlaying()) {
                mPlayer.pause();
                mRlIndicator.setVisibility(View.GONE);
                mIvHomeToneStatus.setImageResource(TextUtils.isEmpty(homeToneVoiceUrl) ? R.mipmap.ic_unrecord : R.mipmap.ic_home_tone_play);
                mIvHomeToneStatus.setVisibility(View.VISIBLE);
            }
        }
        TTUserAccount userAccount = TTConfig.userAccount;
        if (userAccount == null) {
            ToastUtils.show(this, R.string.log_first);
            return;
        }
        if (!hasPermission(Manifest.permission.RECORD_AUDIO) || !hasPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
            String[] permissions = {Manifest.permission.RECORD_AUDIO, Manifest.permission.WRITE_EXTERNAL_STORAGE};
            requestPermission(permissions, ACCESS_VOICE_PERMISSION_CODE);
            return;
        }
        //没有家乡音直接录制
        if (TextUtils.isEmpty(homeToneVoiceUrl)) {
            if (mHomeToneRecordDialog != null) {
                mHomeToneRecordDialog.show();
                return;
            } else {
                mHomeToneRecordDialog = new HomeToneRecordDialog(this);
                mHomeToneRecordDialog.setOnHomeToneRecordListener(this);
                mHomeToneRecordDialog.show();
                return;
            }
        }
        showSetHomeToneDlg();
    }

    private void showSetHomeToneDlg() {
        SetHomeToneDialog setHomeToneDialog = new SetHomeToneDialog(this);
        setHomeToneDialog.setOnHomeToneSetListener(new SetHomeToneDialog.OnHomeToneSetListener() {
            @Override
            public void OnHomeToneSet(boolean delHomeTone) {
                if (mHomeToneRecordDialog != null) {
                    mHomeToneRecordDialog.dismiss();
                    mHomeToneRecordDialog.onDestroy();
                    mHomeToneRecordDialog = null;
                }
                if (delHomeTone) {
                    sendUpdateVoiceRequest(homeToneVoiceUrl, 0, true);
                    return;
                }
                HomeToneRecordDialog homeToneRecordDialog = new HomeToneRecordDialog(MyPageActivity.this);
                homeToneRecordDialog.setOnHomeToneRecordListener(new HomeToneRecordDialog.OnHomeToneRecordListener() {
                    @Override
                    public void OnHomeToneRecord(String voicePath, int time) {
                        uploadVoice(voicePath, time);
                    }
                });
                homeToneRecordDialog.show();
            }
        });
        setHomeToneDialog.show();
    }

    private void showSetBackgroundDlg(boolean showSetDlg) {
        TTUserAccount userAccount = TTConfig.userAccount;
        if (userAccount == null) {
            ToastUtils.show(this, R.string.log_first);
            return;
        }
        if (!hasPermission(Manifest.permission.READ_EXTERNAL_STORAGE)) {
            String[] permissions = {Manifest.permission.READ_EXTERNAL_STORAGE};
            requestPermission(permissions, ACCESS_BACKGROUND_PERMISSION_CODE);
            return;
        }
        if (!showSetDlg) {
            MyPageSelectPicActivity.intentStart(MyPageActivity.this, false,SELECT_PIC_RESULT_CODE);
            return;
        }
        SetMyPageBackgroundDialog setMyPageBackgroundDialog = new SetMyPageBackgroundDialog(this);
        setMyPageBackgroundDialog.setOnMyPageBackgroundSetListener(new SetMyPageBackgroundDialog.OnMyPageBackgroundSetListener() {
            @Override
            public void OnMyPageBackgroundSet() {
                MyPageSelectPicActivity.intentStart(MyPageActivity.this,false, SELECT_PIC_RESULT_CODE);
            }
        });
        setMyPageBackgroundDialog.show();
    }

    /**
     * 播放家乡音
     */
    private void playHomeTone() {
        TTUserAccount userAccount = TTConfig.userAccount;
        if (userAccount == null) {
            ToastUtils.show(this, R.string.log_first);
            return;
        }
        if (TextUtils.isEmpty(homeToneVoiceUrl)) {
            homeToneVoiceRecord();
            return;
        }
        if (mPlayer.isPlaying()) {
            mPlayer.pause();
            mRlIndicator.setVisibility(View.GONE);
            mIvHomeToneStatus.setImageResource(TextUtils.isEmpty(homeToneVoiceUrl) ? R.mipmap.ic_unrecord : R.mipmap.ic_home_tone_play);
            mIvHomeToneStatus.setVisibility(View.VISIBLE);
        } else {
            mRlIndicator.setVisibility(View.VISIBLE);
            mIvHomeToneStatus.setVisibility(View.GONE);
            if (!TextUtils.isEmpty(mPlayer.getLastPlayUrl())) {
                if (mPlayer.getLastPlayUrl().equals(homeToneVoiceUrl)) {
                    //如果没有播放完则继续播放，播放完毕就重新播放
                    if (mPlayer.getCurrentPosition() < mPlayer.getDuration()) {
                        mPlayer.resume();
                        return;
                    }
                }
            }
            mPlayer.playUrl(homeToneVoiceUrl, false);
        }
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        Log.e(TAG, "onKeyDown()......keyCode = " + keyCode);
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            if (drawer.isDrawerOpen(GravityCompat.END)) {
                drawer.closeDrawer(GravityCompat.END);
                return true;
            }
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    public void OnHomeToneRecord(String voicePath, int time) {
        uploadVoice(voicePath, time);
    }

    @Override
    public void OnMyPageConfigure(MyPageConfigureReq data, String msg) {
        if (data != null) {
            if (data.result != null) {
                configure2 = data.result.configure2;
                configure3 = data.result.configure3;
                mIvGiftGivingSpeak.setVisibility(configure3 == 1?View.VISIBLE:View.GONE);
                setBottomIconVisible();
            }
        }
        needShowHomeToneNotify();
    }

    public void setViewPagerTitle (String title,int position) {
        if (tabIndicator == null) return;
        if (TextUtils.isEmpty(title)) return;
        if (position > 2 || tabIndicator.getChildCount() == 0) return;

        CommonNavigator commonNavigator = (CommonNavigator)tabIndicator.getChildAt(0);
        TextView mTvVideoTitle = (TextView) commonNavigator.getPagerTitleView(position);

        mTvVideoTitle.setText(title);
    }

    public void setBottomIconVisible () {
        if (currentFragmentIndex == 0) {
            mIvGiftGiving.setImageResource(R.mipmap.ic_myvideo_gift_package);
            mIvGiftGiving.setVisibility(configure2 == 1?View.VISIBLE:View.GONE);
        } else if (currentFragmentIndex == 1) {
            if (myImagesFragment!=null) {
                mIvGiftGiving.setImageResource(R.mipmap.tt_icon_publish_img);
                mIvGiftGiving.setVisibility(myImagesFragment.isShowRightBtn() ? View.VISIBLE : View.GONE);
            }else{
                mIvGiftGiving.setVisibility(View.GONE);
            }
        } else if (currentFragmentIndex == 2) {
            mIvGiftGiving.setVisibility(View.GONE);
            mIvGiftGiving.setImageDrawable(null);
        }
    }

    public void setVideoCount (int count) {
        videoCount = count;
    }
    public void setImageCount (int count) {
        imageCount = count;
    }

    @Override
    public void updateChannelShopSettingFail() {
        setSwitchCheckedNoCallListener(mToggleSquareChannelShopSetting,!mToggleSquareChannelShopSetting.isChecked());
    }

    @Override
    public void updateChannelShopSettingSuccess() {
        TTConfig.userAccount.setOffLinePointSquareLightFlg(mToggleSquareChannelShopSetting.isChecked()?1:0);
        DataObservable.getInstance().setData(Constant.Action.REFRESH_SQUARE_CHANNEL_SHOP);//刷新广场渠道店点亮/置灰
    }

    @Override
    public void onSetPrivacySuccess(int id) {
        if (TTConfig.userAccount == null) {
           return;
        }
        if (id == 1){
            TTConfig.userAccount.setSetPrivacy(mTogglePrivacySetting.isChecked()?1:0);
        }else if (id == 2){
            TTConfig.userAccount.setSetCardSwith(mToggleSquareCardSetting.isChecked()?1:0);
        }else if (id == 3){
            TTConfig.userAccount.setSetAircraftAnimation(mToggleSquareAirPlaneAnimSetting.isChecked()?1:0);
        }else if (id == 4){
            TTConfig.userAccount.setSetAircraftMusic(mToggleSquareAirPlaneAnimSoundSetting.isChecked()?1:0);
        }else if (id == 5){
            TTConfig.userAccount.setSetNewyearBlessing(mToggleSquareDanmakuSetting.isChecked()?1:0);
        }
    }

    @Override
    public void onSetPrivacyFail(int id) {
        if (id == 1){
            setSwitchCheckedNoCallListener(mTogglePrivacySetting,!mTogglePrivacySetting.isChecked());
        }else if (id == 2){
            setSwitchCheckedNoCallListener(mToggleSquareCardSetting,!mToggleSquareCardSetting.isChecked());
        }else if (id == 3){
            setSwitchCheckedNoCallListener(mToggleSquareAirPlaneAnimSetting,!mToggleSquareAirPlaneAnimSetting.isChecked());
            if (TTConfig.userAccount!=null) {
                boolean openSound = TTConfig.userAccount.getSetAircraftMusic() == 1;
                setSwitchCheckedNoCallListener(mToggleSquareAirPlaneAnimSoundSetting, mToggleSquareAirPlaneAnimSetting.isChecked() && openSound);
                mTvSquareAirPlaneAnimSoundSetting.setClickable(mToggleSquareAirPlaneAnimSetting.isChecked());
                mToggleSquareAirPlaneAnimSoundSetting.setEnabled(mToggleSquareAirPlaneAnimSetting.isChecked());
            }
        }else if (id == 4){
            setSwitchCheckedNoCallListener(mToggleSquareAirPlaneAnimSoundSetting,!mToggleSquareAirPlaneAnimSoundSetting.isChecked());
        }else if (id == 5){
            setSwitchCheckedNoCallListener(mToggleSquareDanmakuSetting,!mToggleSquareDanmakuSetting.isChecked());
        }
    }
}
