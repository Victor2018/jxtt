package cn.tfb.msshop.ttlibrary.ui;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Message;
import android.support.design.widget.AppBarLayout;
import android.support.v4.app.Fragment;
import android.support.v4.view.ViewPager;
import android.support.v7.widget.GridLayoutManager;
import android.support.v7.widget.Toolbar;
import android.text.TextUtils;
import android.view.View;
import android.widget.AdapterView;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.alibaba.fastjson.JSON;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.animation.GlideAnimation;
import com.bumptech.glide.request.target.SimpleTarget;
import com.mvp.base.activity.BaseActivity;
import com.mvp.base.presenter.BasePresenter;
import com.mvp.base.util.DataConversionUtil;
import com.previewlibrary.GPreview;
import com.previewlibrary.GPreviewDialog;
import com.previewlibrary.enitity.ThumbViewInfo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.TTConstant;
import cn.tfb.msshop.ttlibrary.TTIMListener;
import cn.tfb.msshop.ttlibrary.adapter.CustomPagerAdapter;
import cn.tfb.msshop.ttlibrary.adapter.LeaderBoardAdapter;
import cn.tfb.msshop.ttlibrary.adapter.OtherPageVideoAdapter;
import cn.tfb.msshop.ttlibrary.base.TTBaseActivity;
import cn.tfb.msshop.ttlibrary.entity.BaseReq;
import cn.tfb.msshop.ttlibrary.entity.FollowParm;
import cn.tfb.msshop.ttlibrary.entity.FollowReq;
import cn.tfb.msshop.ttlibrary.entity.MyVideoParm;
import cn.tfb.msshop.ttlibrary.entity.MyVideoReq;
import cn.tfb.msshop.ttlibrary.entity.UserInfo;
import cn.tfb.msshop.ttlibrary.entity.UserInfoParm;
import cn.tfb.msshop.ttlibrary.entity.UserInfoReq;
import cn.tfb.msshop.ttlibrary.fragment.OtherImageFragment;
import cn.tfb.msshop.ttlibrary.fragment.OtherVideoFragment;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.presenter.impl.FollowPresenterImpl;
import cn.tfb.msshop.ttlibrary.presenter.impl.MyVideoPresenterImpl;
import cn.tfb.msshop.ttlibrary.presenter.impl.UnFollowPresenterImpl;
import cn.tfb.msshop.ttlibrary.presenter.impl.UserInfoPresenterImpl;
import cn.tfb.msshop.ttlibrary.ucg.TTPlayVideoActivity;
import cn.tfb.msshop.ttlibrary.ui.dialog.UnFollowConfirmDialog;
import cn.tfb.msshop.ttlibrary.util.AndroidBug54971Workaround;
import cn.tfb.msshop.ttlibrary.util.Constant;
import cn.tfb.msshop.ttlibrary.util.DataObservable;
import cn.tfb.msshop.ttlibrary.util.Loger;
import cn.tfb.msshop.ttlibrary.util.MainHandler;
import cn.tfb.msshop.ttlibrary.util.Player;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.StatusBarUtil;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.util.WebConfig;
import cn.tfb.msshop.ttlibrary.util.event.PlayVideoEvent;
import cn.tfb.msshop.ttlibrary.util.points.PointConstant;
import cn.tfb.msshop.ttlibrary.util.points.PointPathListManage;
import cn.tfb.msshop.ttlibrary.util.points.SensorsUtils;
import cn.tfb.msshop.ttlibrary.util.points.entity.PUserPageInteractiveDataBean;
import cn.tfb.msshop.ttlibrary.view.FollowView;
import cn.tfb.msshop.ttlibrary.view.MyVideoView;
import cn.tfb.msshop.ttlibrary.view.UnFollowView;
import cn.tfb.msshop.ttlibrary.view.UserInfoView;
import cn.tfb.msshop.ttlibrary.widget.AnimatorImageView;
import cn.tfb.msshop.ttlibrary.widget.AppBarStateChangeListener;
import cn.tfb.msshop.ttlibrary.widget.CircleBorderImageView;
import cn.tfb.msshop.ttlibrary.widget.LMRecyclerView;
import cn.tfb.msshop.ttlibrary.widget.LoadingDialog;
import cn.tfb.msshop.ttlibrary.widget.TTAddFriendFullDialog;
import cn.tfb.msshop.ttlibrary.widget.TTMsgDialog;
import cn.tfb.msshop.ttlibrary.widget.TTUserCardInfoDialog;
import cn.tfb.msshop.ttlibrary.widget.tabIndicator.TabIndicator;
import cn.tfb.msshop.ttlibrary.widget.tabIndicator.impl.CommonNavigator;
import cn.tfb.msshop.ttlibrary.widget.tabIndicator.impl.indicators.LinePagerIndicator;

public class OtherPageActivity extends TTBaseActivity<BasePresenter>
        implements AdapterView.OnItemClickListener, MyVideoView<MyVideoReq>,
        UserInfoView<UserInfoReq>, FollowView<FollowReq>, UnFollowView<BaseReq>,
        PlayVideoEvent.OnVideoMsgListener, MainHandler.OnMainHandlerImpl {
    private String TAG = "OtherPageActivity";

    public static final int SOURCE_NEARBY_HOME_TOWN_USER = 1;
    public static final int SOURCE_HOME_TOWN_USER = 2;
    public static final int SOURCE_MY_ATTENTOPN_USER = 3;
    public static final int SOURCE_MY_FANS_USER = 4;
    public static final int SOURCE_SQUARE = 5;
    public static final int SOURCE_VIDEO_PAGE = 6;
    public static final int SOURCE_SEARCH = 7;


    public static final String FOLLOW_USER_ID_KEY = "FOLLOW_USER_ID_KEY";
    public static final String COME_FROM_SQUARE_KEY = "COME_FROM_SQUARE_KEY";
    public static final String SOURCE_TYPE_KEY = "SOURCE_TYPE_KEY";
    private AppBarLayout mAppBarLayout;
    private ImageView mIvBack;
    private TextView mTvTitle;
    private CircleBorderImageView mCivAvatar;
    //    private TextView mTvSpecialtyStore;
//    private SmartRefreshLayout mSrlRefresh;
    private TextView mTvOtherVideoCount;
    //    private LMRecyclerView mRvVideo;
//    private TextView mTvNoVideoTip;
    private TextView mTvNickName;
    private TextView mTvHometownNum;
    private TextView mTvHometown;
    private ImageView mIvFollowStatus;
    private ImageView mIvHeader;
    private LinearLayout mLlHomeToneLable;
    private TextView mTvHomeToneLable;
    private RelativeLayout mRlIndicator;
    private ImageView mIvHomeToneStatus;
    private ImageView mIvPrivateLetter;
    private Toolbar mToolbar;
    private TabIndicator tabIndicator;
    private ViewPager viewPager;
    private ImageView mIvDirectory, mIvInStore;
    private OtherPageVideoAdapter otherPageVideoAdapter;
    private GridLayoutManager gridLayoutManager;
    private ImageView mIvSmartCard;
    private ImageView mIvRole;
    private AnimatorImageView mAivPrimaryAgent;

    private UserInfoPresenterImpl userInfoPresenter;
    private MyVideoPresenterImpl myVideoPresenter;
    private FollowPresenterImpl followPresenter;
    private UnFollowPresenterImpl unFollowPresenter;

    private ImageView mIvGoodsReceipt;

    private int currentPage = 1;
    private int followUserId;
    private int followStatus;
    private boolean comeFromSquare;

    private String homeToneVoiceUrl;
    private Player mPlayer;
    private UserInfo mUserInfo;

    private int sourceType;
    private PUserPageInteractiveDataBean.InterestedManInfo pDataBeaninfo;

    @Override
    protected int getLayoutId() {
        return R.layout.activity_other_page;
    }

    @Override
    public String getPAGE() {
        return PointConstant.otherUserPage.PAGE;
    }

    public static void intentStart(Activity act, int followUserId, int sourceType) {
        if (act == null) return;
        Intent intent = new Intent(act, OtherPageActivity.class);
        intent.putExtra(FOLLOW_USER_ID_KEY, followUserId);
        intent.putExtra(SOURCE_TYPE_KEY, sourceType);
        act.startActivity(intent);
        act.overridePendingTransition(R.anim.push_up_in, R.anim.push_up_out);
    }

    public static void intentStart(Context act, int followUserId, int sourceType) {
        if (act == null) return;
        Intent intent = new Intent(act, OtherPageActivity.class);
        intent.putExtra(FOLLOW_USER_ID_KEY, followUserId);
        intent.putExtra(SOURCE_TYPE_KEY, sourceType);
        act.startActivity(intent);
    }

    public static void intentStart(Context act, int followUserId, boolean comeFromSqure) {
        if (act == null) return;
        Intent intent = new Intent(act, OtherPageActivity.class);
        intent.putExtra(FOLLOW_USER_ID_KEY, followUserId);
        intent.putExtra(COME_FROM_SQUARE_KEY, comeFromSqure);
        intent.putExtra(SOURCE_TYPE_KEY, SOURCE_SQUARE);
        act.startActivity(intent);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_my_page);
        initialize();
        initDatas();
    }

    @Override
    protected void onResume() {
        super.onResume();
        PromptHelper.showLoadingDialog(this, getString(R.string.loading));
        sendUserInfoRequest();
        sendMyVideoRequest();
    }

    private void initialize() {
        MainHandler.get().register(this);
        TTVideoActUtils.addTTActivity(this);
        StatusBarUtil.translucentStatusBar(this, true, false);
        //重新计算view留出虚拟按键显示区域
        AndroidBug54971Workaround.assistActivity(findViewById(android.R.id.content));

        mPlayer = new Player(MainHandler.get());//初始化播放器
        PlayVideoEvent.getInstance().addListener(this);

        userInfoPresenter = new UserInfoPresenterImpl(this);
        myVideoPresenter = new MyVideoPresenterImpl(this);
        followPresenter = new FollowPresenterImpl(this);
        unFollowPresenter = new UnFollowPresenterImpl(this);

        mAppBarLayout = findViewById(R.id.appbar_layout);
        mIvBack = findViewById(R.id.iv_other_page_back);
        mTvTitle = findViewById(R.id.tv_title);
        mCivAvatar = findViewById(R.id.civ_avatar);
//        mSrlRefresh = findViewById(R.id.srl_refresh);

        mTvOtherVideoCount = findViewById(R.id.tv_other_video_count);
//        mRvVideo = findViewById(R.id.rv_my_page_video);
        //解决NestedScrollView 中 RecyclerView 滑动冲突
//        mRvVideo.setNestedScrollingEnabled(false);//会导致recyclerview加载更多失效
//        mTvNoVideoTip = findViewById(R.id.tv_no_video_tip);
        mTvNickName = findViewById(R.id.tv_nickname);
        mTvHometownNum = findViewById(R.id.tv_grab_hometown_num);
        mTvHometown = findViewById(R.id.tv_hometown);
        mIvFollowStatus = findViewById(R.id.iv_follow_status);
        mIvHeader = findViewById(R.id.iv_header);
        mLlHomeToneLable = findViewById(R.id.ll_home_tone_lable);
        mTvHomeToneLable = findViewById(R.id.tv_home_tone_lable);
        mRlIndicator = findViewById(R.id.rl_indicator);
        mIvHomeToneStatus = findViewById(R.id.iv_home_tone_status);
        mIvPrivateLetter = findViewById(R.id.iv_private_letter);
//        mTvSpecialtyStore = findViewById(R.id.tv_specialty_store);
//        mIvDirectory = findViewById(R.id.iv_directory);
        mToolbar = findViewById(R.id.toolbar);
        setSupportActionBar(mToolbar);
        mIvGoodsReceipt = findViewById(R.id.iv_goods_receipt);
        tabIndicator = findViewById(R.id.tab_indicator);
        viewPager = findViewById(R.id.view_pager);
        mIvInStore = findViewById(R.id.iv_in_store);
        mIvSmartCard = findViewById(R.id.iv_smart_business_card);

        mIvRole = findViewById(R.id.iv_role);
        mAivPrimaryAgent = findViewById(R.id.iv_primary_agent);

        otherPageVideoAdapter = new OtherPageVideoAdapter(this, this);
        otherPageVideoAdapter.setHeaderVisible(false);
        otherPageVideoAdapter.setFooterVisible(false);
        otherPageVideoAdapter.setEndTextColor(R.color.color_BDBDBD);
//        mRvVideo.setAdapter(otherPageVideoAdapter);

        gridLayoutManager = new GridLayoutManager(this, 3);//这里用线性宫格显示 类似于grid view
        //设置头部及底部View占据整行空间
        gridLayoutManager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                return (otherPageVideoAdapter.isHeaderView(position) || otherPageVideoAdapter.isBottomView(position)) ? gridLayoutManager.getSpanCount() : 1;
            }
        });
//        mRvVideo.setLayoutManager(gridLayoutManager);

        mAppBarLayout.addOnOffsetChangedListener(new AppBarStateChangeListener() {
            @Override
            public void onStateChanged(AppBarLayout appBarLayout, State state) {
//                if (mSrlRefresh == null) return;
                if (state == State.COLLAPSED) {
                    //折叠状态
//                    mSrlRefresh.setEnabled(false);
                    mIvBack.setImageResource(R.mipmap.ic_back_black);
                    mTvTitle.setVisibility(View.VISIBLE);
                    StatusBarUtil.translucentStatusBar(OtherPageActivity.this, true, true);
                } else if (state == State.EXPANDED) {
//                    mSrlRefresh.setEnabled(true);
                    mIvBack.setImageResource(R.mipmap.tt_icon_back_white);
                    mTvTitle.setVisibility(View.GONE);
                    StatusBarUtil.translucentStatusBar(OtherPageActivity.this, true, false);
                } else if (state == State.IDLE) {
//                    mSrlRefresh.setEnabled(false);
                }
            }
        });

       /* mRvVideo.setLoadMoreListener(new LMRecyclerView.OnLoadMoreListener() {
            @Override
            public void OnLoadMore() {
                currentPage++;
                sendMyVideoRequest();
            }
        });*/


        mIvBack.setOnClickListener(this);
        mIvFollowStatus.setOnClickListener(this);
        mLlHomeToneLable.setOnClickListener(this);
        mIvPrivateLetter.setOnClickListener(this);
        mCivAvatar.setOnClickListener(this);
//        mTvSpecialtyStore.setOnClickListener(this);
//        mIvDirectory.setOnClickListener(this);
        mIvInStore.setOnClickListener(this);
        mIvSmartCard.setOnClickListener(this);
        mTvHometown.setOnClickListener(this);
        mIvGoodsReceipt.setOnClickListener(this);
    }

    private void initTabPager() {
        List<Fragment> fragmentList = new ArrayList<>();
        fragmentList.add(OtherVideoFragment.newInstance(followUserId));
        fragmentList.add(OtherImageFragment.newInstance(followUserId));
        List<CharSequence> titleList = new ArrayList<>();
        titleList.add("视频(0)");
        titleList.add("图文(0)");
        CustomPagerAdapter mPagerAdapter = new CustomPagerAdapter(getSupportFragmentManager(), fragmentList, titleList);
        viewPager.setAdapter(mPagerAdapter);
        viewPager.setOffscreenPageLimit(fragmentList.size());
        tabIndicator.setupWithViewPager(viewPager);
    }

    private void initDatas() {
        followUserId = getIntent().getIntExtra(FOLLOW_USER_ID_KEY, 0);
        comeFromSquare = getIntent().getBooleanExtra(COME_FROM_SQUARE_KEY, false);
        sourceType = getIntent().getIntExtra(SOURCE_TYPE_KEY, 0);

        initTabPager();
    }

    private void sendUserInfoRequest() {
        if (userInfoPresenter == null) return;
        UserInfoParm parm = new UserInfoParm();
        parm.userId = DataConversionUtil.valueOfString(TTConfig.getUserId());
        parm.followUserId = followUserId;
        parm.loginToken = TTConfig.getUserLoginToken();

        if (comeFromSquare) {
            HashMap<String, Object> pointMap = new HashMap<>();
            pointMap.put("Log_type", "Click_picture");
            pointMap.put("Click_time", System.currentTimeMillis());
            pointMap.put("Target_UserId", followUserId);
            parm.BuriedPointParamter = NetWorkRequest.getPoint(pointMap);
        }

        userInfoPresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.USER_INFO_URL),
                WebConfig.getHttpHeaderParm(this), JSON.toJSONString(parm));
    }

    private void sendMyVideoRequest() {
        if (myVideoPresenter == null) return;
        MyVideoParm parm = new MyVideoParm();
        parm.type = 2;
        parm.pageNo = currentPage;
        parm.pageSize = WebConfig.PERSONAL_VIDEO_PAGE_SIZE;
        parm.userId = followUserId;
        parm.loginToken = TTConfig.getUserLoginToken();

        parm.followUserId = DataConversionUtil.valueOfString(TTConfig.getUserId());
        myVideoPresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.MY_VIDEO_URL),
                WebConfig.getHttpHeaderParm(this), JSON.toJSONString(parm));
    }

    private void showUserInfo(UserInfoReq data, String msg) {
        if (data == null) {
            PromptHelper.showToast(getApplicationContext(), msg);
            return;
        }
        if (data.result == null) {
            PromptHelper.showToast(getApplicationContext(), msg);
            return;
        }

        pDataBeaninfo = new PUserPageInteractiveDataBean.InterestedManInfo();
        pDataBeaninfo.Type = sourceType;
        pDataBeaninfo.Phone = data.result.mbphn;
        pDataBeaninfo.InterestedMan_Id = followUserId + "";

        mUserInfo = data.result;
        followStatus = data.result.isFollow;

        String userName = data.result.username;
        if (!TextUtils.isEmpty(userName)) {
            userName = userName.replaceAll("(\\d{3})\\d{4}(\\d{4})", "$1****$2");
            if (userName.length() > 11) {
                mTvNickName.setTextSize(getResources().getDimension(R.dimen.dp_10));
            }
        }
        mTvNickName.setText(userName);
        if (data.result.headlineHomeAddress != null) {
            mTvHometown.setText(data.result.headlineHomeAddress.address);
        }

        if (data.result.dfml) {
            Drawable drawable = mContext.getResources().getDrawable(R.mipmap.ic_mypage_addr);
            drawable.setBounds(0, 0, drawable.getMinimumWidth(), drawable.getMinimumHeight());
            mTvHometown.setCompoundDrawables(null, null, drawable, null);
        } else {
            mTvHometown.setCompoundDrawables(null, null, null, null);
        }

        if (followStatus == 0) {
            mIvFollowStatus.setImageResource(R.mipmap.ic_userinfo_follow);
        } else if (followStatus == 1) {
            mIvFollowStatus.setImageResource(R.mipmap.ic_other_page_followed);
        } else if (followStatus == 2) {
            mIvFollowStatus.setImageResource(R.mipmap.ic_other_page_utual_concern);
        }

        mTvHometownNum.setText(data.result.hometownNum);
        Glide.with(mContext).load(data.result.userLog).placeholder(R.mipmap.ic_avatar_place_holder).override(400,400).centerCrop().into(mCivAvatar);

//        mTvSpecialtyStore.setVisibility(TextUtils.isEmpty(data.result.shopId) ? View.GONE : View.VISIBLE);
        mIvInStore.setVisibility(TextUtils.isEmpty(mUserInfo.shopId) ? View.GONE : View.VISIBLE);

        if (data.result.headlineHomeAddress != null) {
            mIvSmartCard.setVisibility(data.result.headlineHomeAddress.setCardSwith == 0 ? View.GONE : View.VISIBLE);
        }

        if (data.result.imType == 1) {
            mIvPrivateLetter.setImageResource(R.mipmap.ic_add_friend);
        } else if (data.result.imType == 2) {
            mIvPrivateLetter.setImageResource(R.mipmap.ic_private_letter);
        } else if (data.result.imType == 3) {
            mIvPrivateLetter.setImageResource(R.mipmap.ic_private_letter);
        } else if (data.result.imType == 4) {
            mIvPrivateLetter.setImageResource(R.mipmap.ic_pending);
        }

        if (data.result.headPicType == 1) {//普通用户
            mIvRole.setVisibility(View.INVISIBLE);
            mAivPrimaryAgent.setVisibility(View.GONE);
        } else if (data.result.headPicType == 2) {//村文建代表
            mIvRole.setVisibility(View.VISIBLE);
            mAivPrimaryAgent.setVisibility(View.GONE);
            mIvRole.setImageResource(R.mipmap.ic_square_user_marker_village_representative);
        } else if (data.result.headPicType == 3) {//站长
            mIvRole.setVisibility(View.VISIBLE);
            mAivPrimaryAgent.setVisibility(View.GONE);
            mIvRole.setImageResource(R.mipmap.ic_square_user_marker_webmaster);
        } else if (data.result.headPicType == 4) {//一级代理商
            mIvRole.setVisibility(View.INVISIBLE);
            mAivPrimaryAgent.setVisibility(View.VISIBLE);
        } else if (data.result.headPicType == 5) {//店长
            mIvRole.setVisibility(View.VISIBLE);
            mAivPrimaryAgent.setVisibility(View.GONE);
            mIvRole.setImageResource(R.mipmap.ic_square_user_marker_store_manager);
        }
    }

    private String handleUrl(String url) {
        Pattern p = Pattern.compile("\\s*|\t|\r|\n");
        Matcher m = p.matcher(url);
        String strNoBlank = m.replaceAll("");
        return strNoBlank;
    }

    private void showMyVideoData(MyVideoReq data, String msg) {
        Loger.e(TAG, "showMyVideoData()......");
        if (data == null) {
//            mTvNoVideoTip.setVisibility(View.VISIBLE);
//            mRvVideo.setVisibility(View.INVISIBLE);
            PromptHelper.showToast(getApplicationContext(), msg);
            return;
        }
        if (data.result == null) {
//            mTvNoVideoTip.setVisibility(View.VISIBLE);
//            mRvVideo.setVisibility(View.INVISIBLE);
            PromptHelper.showToast(getApplicationContext(), msg);
            return;
        }
//        mTvOtherVideoCount.setText("(" + data.result.videoNum + ")");

        mLlHomeToneLable.setVisibility(TextUtils.isEmpty(data.result.voiceUrl) ? View.GONE : View.VISIBLE);
        homeToneVoiceUrl = data.result.voiceUrl;

        if (!TextUtils.isEmpty(data.result.backgroundPic)) {
//            Glide.with(this).load(data.result.backgroundPic).into(mIvHeader);

            Glide.with(mContext).load(data.result.backgroundPic).asBitmap().into(new SimpleTarget<Bitmap>() {
                @Override
                public void onResourceReady(Bitmap resource, GlideAnimation<? super Bitmap> glideAnimation) {
                    mIvHeader.setImageBitmap(resource);
                }
            });
        } else {
            Glide.with(this).load(R.mipmap.img_my_page_header).into(mIvHeader);
        }

        mIvGoodsReceipt.setVisibility(data.result.isWindow ==1?View.VISIBLE:View.GONE);

        /*if (data.result.data == null) {
            if (currentPage == 1) {
                mTvNoVideoTip.setVisibility(View.VISIBLE);
                mRvVideo.setVisibility(View.INVISIBLE);
                otherPageVideoAdapter.clear();
                otherPageVideoAdapter.notifyDataSetChanged();
            } else {
                mRvVideo.setHasMore(false);
                otherPageVideoAdapter.setLoadState(LeaderBoardAdapter.LOADING_END);
            }
            return;
        }
        if (currentPage == 1) {
            otherPageVideoAdapter.clear();
            mTvNoVideoTip.setVisibility(data.result.data.size() == 0? View.VISIBLE : View.GONE);
            mRvVideo.setVisibility(data.result.data.size() == 0? View.INVISIBLE : View.VISIBLE);
        } else {
            mRvVideo.setVisibility(View.VISIBLE);
        }
        otherPageVideoAdapter.setFooterVisible(true);
        otherPageVideoAdapter.add(data.result.data);
        if (data.result.data.size() < WebConfig.PERSONAL_VIDEO_PAGE_SIZE) {
            mRvVideo.setHasMore(false);
            otherPageVideoAdapter.setLoadState(LeaderBoardAdapter.LOADING_END);
        } else {
            mRvVideo.setHasMore(true);
            otherPageVideoAdapter.setLoadState(LeaderBoardAdapter.LOADING);
        }
        otherPageVideoAdapter.notifyDataSetChanged();*/
    }

    private void sendFollowRequest() {
        if (followPresenter == null) return;
        FollowParm parm = new FollowParm();
        parm.userId = DataConversionUtil.valueOfString(TTConfig.getUserId());
        parm.followUserId = followUserId;

        followPresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.FOLLOW_URL),
                WebConfig.getHttpHeaderParm(this), JSON.toJSONString(parm));

        PromptHelper.showLoadingDialog(this, getString(R.string.loading));
    }

    private void sendUnFollowRequest() {
        if (unFollowPresenter == null) return;
        FollowParm parm = new FollowParm();
        parm.userId = DataConversionUtil.valueOfString(TTConfig.getUserId());
        parm.followUserId = followUserId;

        unFollowPresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.UNFOLLOW_URL),
                WebConfig.getHttpHeaderParm(this), JSON.toJSONString(parm));

        PromptHelper.showLoadingDialog(this, getString(R.string.loading));
    }

    @Override
    protected BasePresenter createPresenter() {
        return null;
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

    }

    @Override
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        PointPathListManage.setClickName(PointConstant.otherUserPage.CLICK_VIDEO);
        TTPlayVideoActivity.start(OtherPageActivity.this, TTPlayVideoActivity.TYPE_OTHER,
                currentPage, WebConfig.PERSONAL_VIDEO_PAGE_SIZE, otherPageVideoAdapter.getDatas(), position);
    }

    @Override
    public void onClick(View v) {
        super.onClick(v);
        int id = v.getId();
        if (id == R.id.iv_other_page_back) {
            finish();
        } else if (id == R.id.iv_follow_status) {
            if (!TTConfig.hasLogin()) {
                TTConfig.noUserLoginDo(OtherPageActivity.this);
                return;
            }

            if (followStatus == 0) {
                sendFollowRequest();
            } else if (followStatus == 1 || followStatus == 2) {
                showUnFollowDialog();
            }
        } else if (id == R.id.ll_home_tone_lable) {
//            Drawable drawable= mContext.getResources().getDrawable(R.mipmap.ic_home_tone_playing);///这一步必须要做,否则不会显示.
//            drawable.setBounds(0,0,drawable.getMinimumWidth(),drawable.getMinimumHeight());
//            mTvHomeToneLable.setCompoundDrawables(null,null,drawable,null);

            if (mPlayer != null) {
                if (mPlayer.isPlaying()) {
                    mPlayer.pause();
                    mRlIndicator.setVisibility(View.GONE);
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
        } else if (id == R.id.iv_private_letter) {
            if (!TTConfig.hasLogin()) {
                TTConfig.noUserLoginDo(mContext);
                return;
            }
            if (mUserInfo != null) {
                if (mUserInfo.imType != 1 && mUserInfo.imType != 4) {
                    TTConfig.intentImAct(mContext, mUserInfo.mbphn, mUserInfo.truename, mUserInfo.userLog);
                    PUserPageInteractiveDataBean<String> bean = new PUserPageInteractiveDataBean<>(3);
                    bean.setInterestedMan_Info(pDataBeaninfo);
                    SensorsUtils.track(bean);
                } else if (mUserInfo.imType == 1) {
                    showLoading();
                    TTConfig.addFriends(followUserId, mUserInfo.mbphn, new TTIMListener() {
                        @Override
                        public void onImResult(boolean bool, int i, String msg) {
                            dismissLoading();
                            if (bool || i == 4) {
                                mIvPrivateLetter.setImageResource(R.mipmap.ic_pending);
                                ToastUtils.show(mContext, "好友申请发送成功");
                                mUserInfo.imType = 4;
                                mIvPrivateLetter.setImageResource(R.mipmap.ic_pending);
                                PUserPageInteractiveDataBean<String> bean = new PUserPageInteractiveDataBean<>(2);
                                bean.setInterestedMan_Info(pDataBeaninfo);
                                SensorsUtils.track(bean);
                            } else if (i == 2) {
                                TTAddFriendFullDialog dialog = new TTAddFriendFullDialog();
                                dialog.show(getSupportFragmentManager(), "TTAddFriendFullDialog");
                            }else{
                                ToastUtils.show(mContext,msg);
                            }
                        }
                    });
                }
            }
        } else if (id == R.id.civ_avatar) {
            ArrayList<ThumbViewInfo> gpList = new ArrayList<>();
            int[] viewLocation = new int[2];
            mCivAvatar.getLocationOnScreen(viewLocation);
            Rect rect = new Rect(viewLocation[0], viewLocation[1], viewLocation[0] + mCivAvatar.getWidth(), viewLocation[1] + mCivAvatar.getHeight());
            gpList.add(new ThumbViewInfo(mUserInfo == null ? null : mUserInfo.userLog, R.mipmap.ic_avatar_place_holder, rect));

            new GPreview.Build(this).imgList(gpList).index(0).build().show();
//            gPreviewDialog.setList(gpList);
//            gPreviewDialog.setPosition(0);
//            gPreviewDialog.show(getSupportFragmentManager(),"GPreviewDialog");
        }
//        else if (id == R.id.tv_specialty_store) {
//            if (mUserInfo != null) {
//                TTConfig.goShop(mContext,mUserInfo.shopId);
//            }
//        }
        else if (id == R.id.tv_hometown) {
            if (mUserInfo.dfml)
                WebActivity2.newInstance(this, "地方名录", TTConstant.getTtDirectory(mUserInfo.headlineHomeAddress.provinceId, mUserInfo.headlineHomeAddress.townId+""));
        } else if (id == R.id.iv_in_store) {
            if (mUserInfo != null) {
                TTConfig.goShop(mContext, mUserInfo.shopId);
            }
        } else if (id == R.id.iv_smart_business_card) {
            TTUserCardInfoDialog dialog = new TTUserCardInfoDialog();
            dialog.show(getSupportFragmentManager(), followUserId);
        } else if (id == R.id.iv_goods_receipt) {
            //橱窗
            TTOtherShopWindowActivity.start(this,followUserId);
        }
    }


    private LoadingDialog mLoadingDialog;

    private void showLoading() {
        if (mLoadingDialog == null)
            mLoadingDialog = new LoadingDialog(getContext());
        mLoadingDialog.show();
    }

    private void dismissLoading() {
        if (mLoadingDialog != null)
            mLoadingDialog.dismiss();
    }



    @Override
    protected void onPause() {
        super.onPause();
        if (mPlayer != null) {
            if (mPlayer.isPlaying()) {
                mPlayer.pause();
            }
            if (mRlIndicator != null) {
                mRlIndicator.setVisibility(View.GONE);
            }
            if (mIvHomeToneStatus != null) {
                mIvHomeToneStatus.setVisibility(View.VISIBLE);
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        MainHandler.get().unregister(this);
        TTVideoActUtils.removeActivity(this);

        if (userInfoPresenter != null) {
            userInfoPresenter.detachView();
            userInfoPresenter = null;
        }
        if (myVideoPresenter != null) {
            myVideoPresenter.detachView();
            myVideoPresenter = null;
        }
        if (followPresenter != null) {
            followPresenter.detachView();
            followPresenter = null;
        }
        if (unFollowPresenter != null) {
            unFollowPresenter.detachView();
            unFollowPresenter = null;
        }
        if (mPlayer != null) {
            mPlayer.close();
            mPlayer = null;
        }
        PlayVideoEvent.getInstance().removeListener(this);
    }


    private void showUnFollowDialog() {
        final TTMsgDialog unFollowConfirmDialog = new TTMsgDialog()
                .setMsg(getString(R.string.unfollow_tip));
        unFollowConfirmDialog.setConfirmClick(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendUnFollowRequest();
                unFollowConfirmDialog.dismiss();
            }
        });
        unFollowConfirmDialog.show(getSupportFragmentManager(), "UnFollowConfirmDialog");
    }


    @Override
    public void OnUserInfo(UserInfoReq data, String msg) {
        if (isFinishing()) return;
        PromptHelper.dismissLoadingDialog();
        showUserInfo(data, msg);
    }

    @Override
    public void OnMyVideo(MyVideoReq data, String msg) {
        if (isFinishing()) return;
        PromptHelper.dismissLoadingDialog();
        showMyVideoData(data, msg);
    }

    @Override
    public void OnFollow(FollowReq data, String msg) {
        if (isFinishing()) return;
        PromptHelper.dismissLoadingDialog();
        if (data == null) {
            PromptHelper.showToast(getApplicationContext(), msg);
            return;
        }
        followStatus = data.result;

        if (followStatus == 1) {
            mIvFollowStatus.setImageResource(R.mipmap.ic_other_page_followed);
        } else if (followStatus == 2) {
            mIvFollowStatus.setImageResource(R.mipmap.ic_other_page_utual_concern);
        }
        PlayVideoEvent.getInstance().sendAttention(followUserId);
        sendMyVideoRequest();
        DataObservable.getInstance().setData(Constant.Action.REFRESH_FOLLOW_STATUS);
        PUserPageInteractiveDataBean<String> bean = new PUserPageInteractiveDataBean<>(4);
        bean.setInterestedMan_Info(pDataBeaninfo);
        SensorsUtils.track(bean);
    }

    @Override
    public void OnUnFollow(BaseReq data, String msg) {
        if (isFinishing()) return;
        PromptHelper.dismissLoadingDialog();
        if (data == null) {
            PromptHelper.showToast(getApplicationContext(), msg);
            return;
        }
        followStatus = 0;
        mIvFollowStatus.setImageResource(R.mipmap.ic_userinfo_follow);
        PlayVideoEvent.getInstance().sendUnAttention(followUserId);
        DataObservable.getInstance().setData(Constant.Action.REFRESH_FOLLOW_STATUS);
        PUserPageInteractiveDataBean<String> bean = new PUserPageInteractiveDataBean<>(6);
        bean.setInterestedMan_Info(pDataBeaninfo);
        SensorsUtils.track(bean);
    }

    @Override
    public void onVideoMsgReceive(PlayVideoEvent.VideoMsg msg) {
        switch (msg.type) {
            case PlayVideoEvent.VideoMsg.TYPE_LOAD_MORE:
//                currentPage++;
//                sendMyVideoRequest();
                break;
            case PlayVideoEvent.VideoMsg.TYPE_SCROLL_TO:
                break;
            case PlayVideoEvent.VideoMsg.TYPE_SET_LIKE:
                sendUserInfoRequest();
                sendMyVideoRequest();
                break;
            case PlayVideoEvent.VideoMsg.TYPE_VIDEO_UPDATA:
                break;
            case PlayVideoEvent.VideoMsg.TYPE_ADD_COMMENT:
                break;
        }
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
                mRlIndicator.setVisibility(View.GONE);
                mIvHomeToneStatus.setVisibility(View.VISIBLE);
                break;
            case Player.PLAYER_ERROR:
                break;
            case Player.PLAYER_SEEK_END:
                break;
        }
    }

    public void setViewPagerTitle(String title, int position) {
        if (tabIndicator == null) return;
        if (TextUtils.isEmpty(title)) return;
        if (tabIndicator.getChildCount() == 0) return;

        CommonNavigator commonNavigator = (CommonNavigator) tabIndicator.getChildAt(0);
        TextView mTvVideoTitle = (TextView) commonNavigator.getPagerTitleView(position);
        mTvVideoTitle.setText(title);
    }
}
