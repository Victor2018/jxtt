package cn.tfb.msshop.ttlibrary.ui;

import android.Manifest;
import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.graphics.drawable.AnimationDrawable;
import android.location.Location;
import android.os.Build;
import android.support.annotation.NonNull;
import android.support.v4.app.ActivityCompat;
import android.support.v4.content.ContextCompat;
import android.support.v4.widget.NestedScrollView;
import android.os.Bundle;
import android.support.v7.widget.OrientationHelper;
import android.util.Log;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.AdapterView;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.alibaba.fastjson.JSON;
import com.bumptech.glide.Glide;
import com.mvp.base.activity.BaseActivity;
import com.mvp.base.presenter.BasePresenter;
import com.mvp.base.util.DataConversionUtil;

import cn.jzvd.Jzvd;
import cn.jzvd.JzvdStd;
import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.TTIMListener;
import cn.tfb.msshop.ttlibrary.adapter.HometownVideoAdapter;
import cn.tfb.msshop.ttlibrary.adapter.LeaderBoardAdapter;
import cn.tfb.msshop.ttlibrary.adapter.NearbyHometownerAdapter;
import cn.tfb.msshop.ttlibrary.adapter.TurnUpHometownerAdapter;
import cn.tfb.msshop.ttlibrary.constants.BroadcastAction;
import cn.tfb.msshop.ttlibrary.entity.AddressInfo;
import cn.tfb.msshop.ttlibrary.entity.HometownCircleParm;
import cn.tfb.msshop.ttlibrary.entity.HometownCircleReq;
import cn.tfb.msshop.ttlibrary.entity.HometownerInfo;
import cn.tfb.msshop.ttlibrary.holder.NearbyHometownerContentViewHolder;
import cn.tfb.msshop.ttlibrary.holder.TurnUpHometownerContentViewHolder;
import cn.tfb.msshop.ttlibrary.presenter.impl.HometownCirclePresenterImpl;
import cn.tfb.msshop.ttlibrary.ui.addressbook.TTInviteFriendsActivity;
import cn.tfb.msshop.ttlibrary.util.AndroidBug54971Workaround;
import cn.tfb.msshop.ttlibrary.util.Constant;
import cn.tfb.msshop.ttlibrary.util.LocationUtil;
import cn.tfb.msshop.ttlibrary.util.LocationUtils;
import cn.tfb.msshop.ttlibrary.util.PermissionUtils;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.SharePreferencesUtil;
import cn.tfb.msshop.ttlibrary.util.StatusBarUtil;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.util.WebConfig;
import cn.tfb.msshop.ttlibrary.view.HometownCircleView;
import cn.tfb.msshop.ttlibrary.widget.LMRecyclerView;
import cn.tfb.msshop.ttlibrary.widget.LoadingDialog;
import cn.tfb.msshop.ttlibrary.widget.PagePointView;
import cn.tfb.msshop.ttlibrary.widget.PileLayout;
import cn.tfb.msshop.ttlibrary.widget.TTAddFriendFullDialog;
import cn.tfb.msshop.ttlibrary.widget.ViewPagerLayoutManager;
import cn.tfb.msshop.ttlibrary.widget.slidinguppanel.SlidingUpPanelLayout;

public class TTHometownCircleActivity extends BaseActivity<BasePresenter> implements View.OnClickListener,
        AdapterView.OnItemClickListener, LMRecyclerView.OnLoadMoreListener,
        SlidingUpPanelLayout.PanelSlideListener,ViewPagerLayoutManager.OnViewPagerListener,
        NestedScrollView.OnScrollChangeListener, HometownCircleView<HometownCircleReq> {
    private String TAG = "TTHometownCircleActivity";

    private static final String TITLE_KEY = "TITLE_KEY";
    private static final int ACCESS_FINE_LOCATION_CODE = 0x601;

    private PileLayout mPileLayout;
    private SlidingUpPanelLayout mSlidingUpPanelLayout;
    private ImageView mIvHometownVideoBack;
    private ImageView mIvHomeBack;
    private ImageView mIvAddUser;
    private ImageView mIvArrowUp;
    private ImageView mIvArrowDown;
    private TextView mTvArrowDownTip;
    private TextView mTvHometownAddr;
    private ImageView mIvLeaderRank;
    private TextView mTvHometownRed;
    private TextView mTvHometownCount;
    private TextView mTvNearbyHometownMore,mTvTurnUpHometownMore;
    private LinearLayout mLlNewMessage;
    private FrameLayout mFlMainContent;
    private RelativeLayout mRlNearbyHometownTitle,mRlTurnUpHometownTitle;
    private FrameLayout mFlNearbyHometown;
    private RelativeLayout mRlFindMoreNeaybyHometown;
    private TextView mTvFindMoreHometown;
    private RelativeLayout mRlHeader;
    private ImageView mIvHeader;
    private TextView mTvNoVideoTip;
    private View mBottomView;
    private PagePointView mPagePointView;
    private NestedScrollView mNestedScrollView;
    private LMRecyclerView mRvHometownerVideo;
    private LMRecyclerView mRvNearbyHometowner;
    private LMRecyclerView mRvTurnUpHometowner;

    private HometownVideoAdapter mHometownVideoAdapter;
    private NearbyHometownerAdapter mNearbyHometownerAdapter;
    private TurnUpHometownerAdapter mTurnUpHometownerAdapter;

    private ViewPagerLayoutManager mViewPagerLayoutManager;

    private Animation mAnimArrowUp;
    private AnimationDrawable mAnimArrowDown;

    private HometownCirclePresenterImpl hometownCirclePresenter;
    private int turnUpPepoleCount;//到场家乡人数据
    private int pointViewLastIndex;
    private RelativeLayout mRlTurnUpHometownTitle2;
    private RelativeLayout mRlNearbyHometownTitle2;
    private LinearLayout llTitleLayout;
    private TextView mTvNearbyHometownMore2;
    private TextView mTvTurnUpHometownMore2;
    private TextView tvMessageSum;
    private MessageCountBroadcastReceiver messageCountBroadcastReceiver;
    private float mSlideOffset = 1.0f;

    @Override
    protected BasePresenter createPresenter() {
        return null;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.activity_tthometown_circle;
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

    public static void intentStart(Activity act) {
        if (act == null) return;
        Intent intent = new Intent(act,TTHometownCircleActivity.class);
        act.startActivity(intent);
        act.overridePendingTransition(R.anim.push_up_in, R.anim.push_up_out);
    }
    public static void intentStart(Activity act, String title) {
        if (act == null) return;
        Intent intent = new Intent(act,TTHometownCircleActivity.class);
        intent.putExtra(TITLE_KEY,title);
        act.startActivity(intent);
        act.overridePendingTransition(R.anim.push_up_in, R.anim.push_up_out);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        setContentView(R.layout.activity_tthometown_circle);
        registerMsgCountReceiver();
        initialize();
    }

    private void initialize () {
        TTVideoActUtils.addTTActivity(this);
        StatusBarUtil.translucentStatusBar(this,true,false);
        //重新计算view留出虚拟按键显示区域
        AndroidBug54971Workaround.assistActivity(findViewById(android.R.id.content));

        hometownCirclePresenter = new HometownCirclePresenterImpl(this);

        mPileLayout = findViewById(R.id.pile_layout);
        mSlidingUpPanelLayout = findViewById(R.id.sliding_layout);
        mSlidingUpPanelLayout.setPanelState(SlidingUpPanelLayout.PanelState.EXPANDED);

        mIvHometownVideoBack = findViewById(R.id.iv_hometown_video_back);
        tvMessageSum = findViewById(R.id.tv_messageSum);
        mRlHeader = findViewById(R.id.rl_header);
        mIvHeader = findViewById(R.id.iv_main_header);
        mTvNoVideoTip = findViewById(R.id.tv_no_video_tip);
        mBottomView = findViewById(R.id.view_bottom);
        mIvHomeBack = findViewById(R.id.iv_home_back);
        mIvAddUser = findViewById(R.id.iv_add_user);
        mIvArrowUp = findViewById(R.id.iv_arrow_up);
        mIvArrowDown = findViewById(R.id.iv_arrow_down);
        mTvArrowDownTip = findViewById(R.id.iv_arrow_down_tip);
        mTvHometownAddr = findViewById(R.id.tv_hometown_addr);
        mIvLeaderRank = findViewById(R.id.iv_leader_rank);
        mTvHometownRed = findViewById(R.id.tv_hometown_red);
        mTvHometownCount = findViewById(R.id.tv_hometown_count);
        mTvNearbyHometownMore = findViewById(R.id.tv_nearby_hometown_more);
        mTvTurnUpHometownMore = findViewById(R.id.tv_turnup_hometown_more);
        mTvNearbyHometownMore2 = findViewById(R.id.tv_nearby_hometown_more2);
        mTvTurnUpHometownMore2 = findViewById(R.id.tv_turnup_hometown_more2);
        mLlNewMessage = findViewById(R.id.ll_new_message);
        mFlMainContent = findViewById(R.id.fl_main_content);
        mRlNearbyHometownTitle = findViewById(R.id.rl_nearby_hometown_title);
        mRlNearbyHometownTitle2 = findViewById(R.id.rl_nearby_hometown_title2);
        mRlTurnUpHometownTitle = findViewById(R.id.rl_turnup_hometown_title);
        mRlTurnUpHometownTitle2 = findViewById(R.id.rl_turnup_hometown_title2);
        llTitleLayout = findViewById(R.id.ll_title_layout);
        mFlNearbyHometown = findViewById(R.id.fl_nearby_hometown);
        mRlFindMoreNeaybyHometown = findViewById(R.id.rl_find_more_nearby_hometown);
        mTvFindMoreHometown = findViewById(R.id.tv_find_more_nearby_hometown);
        mPagePointView = findViewById(R.id.circle_indicator);
        mNestedScrollView = findViewById(R.id.scroll_view);
        mRvHometownerVideo = findViewById(R.id.rv_hometowner_video);
        mRvHometownerVideo.setHasFixedSize(true);
        mRvHometownerVideo.setNestedScrollingEnabled(false);
        mRvNearbyHometowner = findViewById(R.id.rv_near_hometowner);
        mRvNearbyHometowner.setHasFixedSize(true);
        mRvNearbyHometowner.setNestedScrollingEnabled(false);
        mRvTurnUpHometowner = findViewById(R.id.rv_turn_up_hometowner);
        mRvTurnUpHometowner.setHasFixedSize(true);
        mRvTurnUpHometowner.setNestedScrollingEnabled(false);
        mIvHometownVideoBack.setOnClickListener(this);
        mIvHomeBack.setOnClickListener(this);
        mIvAddUser.setOnClickListener(this);

        mViewPagerLayoutManager = new ViewPagerLayoutManager(this, OrientationHelper.HORIZONTAL);
        mRvHometownerVideo.setLayoutManager(mViewPagerLayoutManager);

        mHometownVideoAdapter = new HometownVideoAdapter(this,this);
        mHometownVideoAdapter.setHeaderVisible(false);
        mHometownVideoAdapter.setFooterVisible(false);

        mNearbyHometownerAdapter = new NearbyHometownerAdapter(this,this);
        mNearbyHometownerAdapter.setHeaderVisible(false);
        mNearbyHometownerAdapter.setFooterVisible(false);

        mTurnUpHometownerAdapter = new TurnUpHometownerAdapter(this,this);
        mTurnUpHometownerAdapter.setHeaderVisible(false);
        mTurnUpHometownerAdapter.setFooterVisible(false);


        mRvHometownerVideo.setAdapter(mHometownVideoAdapter);
        mRvHometownerVideo.setLoadMoreListener(this);

        mRvNearbyHometowner.setAdapter(mNearbyHometownerAdapter);
        mRvNearbyHometowner.setLoadMoreListener(this);

        mRvTurnUpHometowner.setAdapter(mTurnUpHometownerAdapter);
        mRvTurnUpHometowner.setLoadMoreListener(this);

        mSlidingUpPanelLayout.addPanelSlideListener(this);
        mSlidingUpPanelLayout.setFadeOnClickListener(this);

        mViewPagerLayoutManager.setOnViewPagerListener(this);

        mNestedScrollView.setOnScrollChangeListener(this);

        mAnimArrowUp = AnimationUtils.loadAnimation(this,R.anim.anim_arrow_up);
        mIvArrowUp.startAnimation(mAnimArrowUp);


        boolean isArrowDownShow = SharePreferencesUtil.getBoolean(this, Constant.IS_HOMWTOWN_ARROW_DOWN_SHOW_KEY);
        mIvArrowDown.setVisibility(isArrowDownShow? View.GONE : View.VISIBLE);
        mTvArrowDownTip.setVisibility(isArrowDownShow? View.GONE : View.VISIBLE);
        if (!isArrowDownShow) {
            mAnimArrowDown = (AnimationDrawable) mIvArrowDown.getBackground();
            mAnimArrowDown.start();
            SharePreferencesUtil.putBoolean(this, Constant.IS_HOMWTOWN_ARROW_DOWN_SHOW_KEY,true);
        }

        mIvLeaderRank.setOnClickListener(this);
        mTvHometownRed.setOnClickListener(this);
        mTvNearbyHometownMore.setOnClickListener(this);
        mTvTurnUpHometownMore.setOnClickListener(this);
        mTvNearbyHometownMore2.setOnClickListener(this);
        mTvTurnUpHometownMore2.setOnClickListener(this);
        mRlNearbyHometownTitle2.setOnClickListener(this);
        mRlTurnUpHometownTitle2.setOnClickListener(this);

        mTvFindMoreHometown.setOnClickListener(this);
        mLlNewMessage.setOnClickListener(this);
        mRlHeader.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    if (mSlidingUpPanelLayout.getPanelState() != SlidingUpPanelLayout.PanelState.COLLAPSED) {
                        mSlidingUpPanelLayout.setTouchEnabled(true);
                    }
                }
                return false;
            }
        });
    }

    private void initDatas () {
        AddressInfo info = TTConfig.getUserHomeTown();
        if (info != null) {
            String addr = info.city + info.town;
            mTvHometownAddr.setText(addr);
        }
        sendHometownCircleRequest();
    }

    private void sendHometownCircleRequest () {
        if (!LocationUtils.isGpsServiceOpen(this)) {
            LocationUtils.openGpsService(this);
            return;
        }
        if (!hasGpsPermission()) {
            String[] permissions = {Manifest.permission.ACCESS_FINE_LOCATION};
            ActivityCompat.requestPermissions(this, permissions, ACCESS_FINE_LOCATION_CODE);
            return;
        }
        if (hometownCirclePresenter == null) return;
        final HometownCircleParm parm = new HometownCircleParm();
        parm.userId = DataConversionUtil.valueOfString(TTConfig.getUserId());
//        parm.userId = 3092561;
        parm.type = "ALL";

        Location location = LocationUtils.getInstance(this).getLocation();
        if (location != null) {
            parm.longitude = location.getLongitude();
            parm.latitude = location.getLatitude();
        }
        parm.loginToken = TTConfig.getUserLoginToken();
        hometownCirclePresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.HOMETOWN_CIRCLE_URL),
                WebConfig.getHttpHeaderParm(TTHometownCircleActivity.this), JSON.toJSONString(parm));

    }

    private void showHometownCircleData (HometownCircleReq data, String msg) {
        if (data == null || data.result == null) {
            mRlNearbyHometownTitle.setVisibility(LocationUtil.isOPen(this) && PermissionUtils.isGranted(Manifest.permission.ACCESS_FINE_LOCATION) ? View.GONE : View.VISIBLE);
            mFlNearbyHometown.setVisibility(LocationUtil.isOPen(this) && PermissionUtils.isGranted(Manifest.permission.ACCESS_FINE_LOCATION) ? View.GONE : View.VISIBLE);
            mRlTurnUpHometownTitle.setVisibility(View.GONE);
            ToastUtils.showShort(getApplicationContext(),msg);
            return;
        }
        if (data.result.data == null) {
            mRlNearbyHometownTitle.setVisibility(LocationUtil.isOPen(this) && PermissionUtils.isGranted(Manifest.permission.ACCESS_FINE_LOCATION) ? View.GONE : View.VISIBLE);
            mFlNearbyHometown.setVisibility(LocationUtil.isOPen(this) && PermissionUtils.isGranted(Manifest.permission.ACCESS_FINE_LOCATION) ? View.GONE : View.VISIBLE);
            mRlTurnUpHometownTitle.setVisibility(View.GONE);
            mNearbyHometownerAdapter.clear();
            mNearbyHometownerAdapter.notifyDataSetChanged();

            mTurnUpHometownerAdapter.clear();
            mTurnUpHometownerAdapter.notifyDataSetChanged();
            return;
        }
        turnUpPepoleCount = data.result.count;
        mTvHometownCount.setText(String.format(Constant.HOMETOWN_COUNT_FORMAT,data.result.count));

        //显示最近登陆三个用户
       /* if (data.result.data.hometownList != null && data.result.data.hometownList.size() > 0) {
            mPileLayout.removeAllViews();
            LayoutInflater inflater = LayoutInflater.from(this);
            for (int i=0; i<data.result.data.hometownList.size();i++) {
                CircleBorderImageView imageView = (CircleBorderImageView) inflater.inflate(R.layout.hometowner_praise_item, mPileLayout, false);
                if (i == 2) {
                    imageView.setBorderColor(getResources().getColor(R.color.color_ffe258));
                }else {
                    imageView.setBorderColor(getResources().getColor(R.color.color_ff651a));
                }
                Glide.with(this).load(data.result.data.hometownList.get(i).userLog).into(imageView);
                mPileLayout.addView(imageView);
            }
        } else {
            mPileLayout.removeAllViews();
        }*/

        //显示家乡圈视频
        if (data.result.data.videoList != null && data.result.data.videoList.size() > 0) {
            mRvHometownerVideo.setHasMore(false);
            mHometownVideoAdapter.clear();
            mHometownVideoAdapter.add(data.result.data.videoList);
            mHometownVideoAdapter.setLoadState(LeaderBoardAdapter.LOADING_COMPLETE);

            mPagePointView.setItemSelect(0);
            mPagePointView.setItemCount(data.result.data.videoList.size());
            mPagePointView.setItemSelect(pointViewLastIndex);

            //显示头部图片
          /*  MediaUtils.getImageForVideo(data.result.data.videoList.get(0).videoUrl, new MediaUtils.OnVideoImageListener() {
                @Override
                public void OnVideoImage(Bitmap bitmap) {
                    if (bitmap != null) {
                        mIvHeader.setImageBitmap(bitmap);
                    }
                }
            });*/
            Glide.with(mContext).load(data.result.data.videoList.get(0).videoLogo).into(mIvHeader);
        } else {
            mHometownVideoAdapter.clear();
            mHometownVideoAdapter.notifyDataSetChanged();
        }

        //显示附近家乡人
        if (data.result.data.nearbyHomeList != null && data.result.data.nearbyHomeList.size() > 0) {
            mFlNearbyHometown.setVisibility(View.VISIBLE);
            mRlFindMoreNeaybyHometown.setVisibility(View.GONE);

            mRvNearbyHometowner.setHasMore(false);
            mNearbyHometownerAdapter.setFooterVisible(true);
            mNearbyHometownerAdapter.clear();
            mNearbyHometownerAdapter.add(data.result.data.nearbyHomeList);
            mNearbyHometownerAdapter.setLoadState(LeaderBoardAdapter.LOADING_COMPLETE);

            mRlNearbyHometownTitle.setVisibility(View.VISIBLE);
            mTvFindMoreHometown.setVisibility(View.GONE);
        } else {
            mRlNearbyHometownTitle.setVisibility(LocationUtil.isOPen(this) && PermissionUtils.isGranted(Manifest.permission.ACCESS_FINE_LOCATION) ? View.GONE : View.VISIBLE);
            mFlNearbyHometown.setVisibility(LocationUtil.isOPen(this) && PermissionUtils.isGranted(Manifest.permission.ACCESS_FINE_LOCATION) ? View.GONE : View.VISIBLE);
            mTvFindMoreHometown.setVisibility(View.VISIBLE);
            mNearbyHometownerAdapter.clear();
            mNearbyHometownerAdapter.notifyDataSetChanged();
        }

        //显示到场家乡人
        if (data.result.data.sceneHomeList != null && data.result.data.sceneHomeList.size() > 0) {
            mRlTurnUpHometownTitle.setVisibility(View.VISIBLE);
            mRvTurnUpHometowner.setHasMore(false);
            mTurnUpHometownerAdapter.setFooterVisible(true);
            mTurnUpHometownerAdapter.clear();
            mTurnUpHometownerAdapter.add(data.result.data.sceneHomeList);
            mTurnUpHometownerAdapter.setLoadState(LeaderBoardAdapter.LOADING_COMPLETE);
        } else {
            mRlTurnUpHometownTitle.setVisibility(View.GONE);
            mTurnUpHometownerAdapter.clear();
            mTurnUpHometownerAdapter.notifyDataSetChanged();
        }

//        //滚动到顶部
//        MainHandler.get().post(new Runnable() {
//            @Override
//            public void run() {
//                mNestedScrollView.fling(0);
//                mNestedScrollView.smoothScrollTo(0,0);
//                mRvTurnUpHometowner.smoothScrollToPosition(0);
//            }
//        });


    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.iv_add_user) {
            TTInviteFriendsActivity.gotoInviteFriendsAct(this,turnUpPepoleCount);
        } else if (id == R.id.iv_home_back) {
            finish();
        } else if (id == R.id.iv_leader_rank) {
            HometownRedListActivity.intentStart(this);
        } else if (id == R.id.tv_hometown_red) {
            HometownRedListActivity.intentStart(this);
        } else if (id == R.id.iv_hometown_video_back) {
            mSlidingUpPanelLayout.setPanelState(SlidingUpPanelLayout.PanelState.EXPANDED);
        } else if (id == R.id.tv_nearby_hometown_more || id == R.id.tv_nearby_hometown_more2) {
            HometownActivity.intentStart(this,true);
        } else if (id == R.id.tv_turnup_hometown_more || id == R.id.tv_turnup_hometown_more2) {
            HometownActivity.intentStart(this,false);
        } else if (id == R.id.tv_find_more_nearby_hometown) {
            if (!LocationUtils.isGpsServiceOpen(this)) {
                LocationUtils.openGpsService(this);
            }
        } else if (id == R.id.ll_new_message) {
//            PromptHelper.showToast(this,"聊天功能正在开发中...敬请期待！");
            TTConfig.intentImListAct(this);
        }
    }

    @Override
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        if (mSlideOffset != 1.0f) {
            return;
        }
        if (id == R.id.iv_nearby_hometowner_avatar) {
            if (position < mNearbyHometownerAdapter.getItemCount()) {
                OtherPageActivity.intentStart(this,mNearbyHometownerAdapter.getItem(position).userId,OtherPageActivity.SOURCE_NEARBY_HOME_TOWN_USER);
            }
        } else if (id == R.id.tv_nearby_hometowner_phone) {
            if (position < mNearbyHometownerAdapter.getItemCount()) {
                OtherPageActivity.intentStart(this,mNearbyHometownerAdapter.getItem(position).userId,OtherPageActivity.SOURCE_NEARBY_HOME_TOWN_USER);
            }
        } else if (id == NearbyHometownerContentViewHolder.ONITM_CLICK) {
//            PromptHelper.showToast(this,"聊天功能正在开发中...敬请期待！");
//            if (position < mNearbyHometownerAdapter.getItemCount()) {
//                addFriendOrOpenChat(mTurnUpHometownerAdapter.getItem(position));
//            }
            if (position < mNearbyHometownerAdapter.getItemCount()) {
                OtherPageActivity.intentStart(this,mNearbyHometownerAdapter.getItem(position).userId,OtherPageActivity.SOURCE_NEARBY_HOME_TOWN_USER);
            }
        } else if (id == R.id.iv_turnup_hometowner_avatar) {
            if (position < mTurnUpHometownerAdapter.getItemCount()) {
                OtherPageActivity.intentStart(this,mTurnUpHometownerAdapter.getItem(position).userId,OtherPageActivity.SOURCE_HOME_TOWN_USER);
            }
        } else if (id == R.id.tv_turnup_hometowner_phone) {
            if (position < mTurnUpHometownerAdapter.getItemCount()) {
                OtherPageActivity.intentStart(this,mTurnUpHometownerAdapter.getItem(position).userId,OtherPageActivity.SOURCE_HOME_TOWN_USER);
            }
        } else if(id == R.id.iv_nearby_private_letter){
            if (position < mNearbyHometownerAdapter.getItemCount()) {
                addFriendOrOpenChat(mNearbyHometownerAdapter.getItem(position),position,1);
            }
        } else if(id == R.id.iv_turnup_private_letter){
            if (position < mTurnUpHometownerAdapter.getItemCount()) {
                addFriendOrOpenChat(mTurnUpHometownerAdapter.getItem(position),position,0);
            }
        } else if (id == TurnUpHometownerContentViewHolder.ONITM_CLICK){
//            if (position < mTurnUpHometownerAdapter.getItemCount()) {
//                addFriendOrOpenChat(mTurnUpHometownerAdapter.getItem(position));
//            }
            if (position < mTurnUpHometownerAdapter.getItemCount()) {
                OtherPageActivity.intentStart(this,mTurnUpHometownerAdapter.getItem(position).userId,OtherPageActivity.SOURCE_HOME_TOWN_USER);
            }
        }
    }

    private void addFriendOrOpenChat(HometownerInfo info, final int position, final int type){
        if (!TTConfig.hasLogin()) {
            TTConfig.noUserLoginDo(mContext);
            return;
        }
        if (info != null) {
            if (info.imType != 1 && info.imType != 4) {
                TTConfig.intentImAct(mContext, info.mbphn, info.realName, info.headportrait);
            } else if (info.imType == 1){
                showLoading();
                TTConfig.addFriends(info.userId, info.mbphn, new TTIMListener() {
                    @Override
                    public void onImResult(boolean bool, int i, String msg) {
                        dismissLoading();
                        if (bool || i == 4) {
                            ToastUtils.show(mContext,"好友申请发送成功");
                            if (type == 1){
                                mNearbyHometownerAdapter.getDatas().get(position).imType = 4;
                                mNearbyHometownerAdapter.notifyItemChanged(position);
                            }else{
                                mTurnUpHometownerAdapter.getDatas().get(position).imType = 4;
                                mTurnUpHometownerAdapter.notifyItemChanged(position);
                            }
                        }else if (i == 2){
                            TTAddFriendFullDialog dialog = new TTAddFriendFullDialog();
                            dialog.show(getSupportFragmentManager(), "TTAddFriendFullDialog");
                        }else{
                            ToastUtils.show(mContext,msg);
                        }

                    }
                });
            }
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
    public void OnLoadMore() {

    }

    @Override
    public void onPanelSlide(View panel, float slideOffset) {
        mSlideOffset = slideOffset;
        Log.e(TAG, "onPanelSlide()......offset " + slideOffset);
        mRlHeader.setAlpha(slideOffset);
        float alpha = (1 -slideOffset) * 10;
        if (alpha <= 1) {
            mIvArrowDown.setAlpha((1 - alpha));
            mTvArrowDownTip.setAlpha((1 - alpha));
            mIvHeader.setAlpha((1 - alpha));
        }
    }

    @Override
    public void onPanelStateChanged(View panel, SlidingUpPanelLayout.PanelState previousState, SlidingUpPanelLayout.PanelState newState) {
        Log.e(TAG, "onPanelStateChanged()......newState = " + newState);
        if (newState == SlidingUpPanelLayout.PanelState.EXPANDED) {
//            JzvdStd.goOnPlayOnPause();
            JzvdStd.releaseAllVideos();
            mTvNoVideoTip.setVisibility(View.GONE);
            mBottomView.setVisibility(View.GONE);
            mFlMainContent.setBackgroundResource(R.mipmap.img_homwtown_circle_main_content);
            mRvHometownerVideo.setVisibility(View.GONE);
            mNestedScrollView.scrollTo(0,0);
        } else if (newState == SlidingUpPanelLayout.PanelState.COLLAPSED) {
//            JzvdStd.goOnPlayOnResume();
            playVideo(mPagePointView.getLastIndex());
            mTvNoVideoTip.setVisibility(mHometownVideoAdapter.getItemCount() > 0 ? View.GONE : View.VISIBLE);
            mBottomView.setVisibility(mHometownVideoAdapter.getItemCount() > 0 ? View.VISIBLE : View.GONE);
            mFlMainContent.setBackgroundResource(mHometownVideoAdapter.getItemCount() > 0 ? 0 : R.mipmap.img_homwtown_circle_main_content);
            mRvHometownerVideo.setVisibility(mHometownVideoAdapter.getItemCount() > 0 ? View.VISIBLE : View.GONE);
            mSlidingUpPanelLayout.setTouchEnabled(true);

            mIvArrowDown.clearAnimation();
            mIvArrowDown.setVisibility(View.GONE);
            mTvArrowDownTip.setVisibility(View.GONE);
        }
    }

    @Override
    public void onInitComplete() {
        Log.e(TAG,"onInitComplete().....");
        playVideo(0);
    }

    @Override
    public void onPageRelease(boolean isNext, int position) {
        Log.e(TAG,"onPageRelease()......position = " + position + "-isNext = "+ isNext);
        int index = 0;
        if (isNext){
            index = 0;
        }else {
            index = 1;
        }
        releaseVideo(index);
    }

    @Override
    public void onPageSelected(int position, boolean isBottom) {
        Log.e(TAG,"onPageSelected()......position = " + position + "-isBottom = "+isBottom);
        playVideo(position);
        if (mPagePointView != null) {
            mPagePointView.setItemSelect(position);
        }
    }

    @Override
    public void onScrollChange(NestedScrollView v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
//        Log.e(TAG,"onScrollChange-scrollY =" + scrollY);

        if (mSlidingUpPanelLayout.getPanelState() != SlidingUpPanelLayout.PanelState.COLLAPSED) {
            mSlidingUpPanelLayout.setTouchEnabled(scrollY < 20);
        }

        Log.e("scroll",scrollY+"");
        if (scrollY<mRlNearbyHometownTitle.getTop()){
            mRlNearbyHometownTitle2.setVisibility(View.GONE);
            mRlTurnUpHometownTitle2.setVisibility(View.GONE);
            llTitleLayout.setScrollY(0);
        }else if (scrollY >= mRlNearbyHometownTitle.getTop()&& scrollY<mRlTurnUpHometownTitle.getTop()-mRlNearbyHometownTitle2.getHeight()){
            mRlNearbyHometownTitle2.setVisibility(View.VISIBLE);
            mRlTurnUpHometownTitle2.setVisibility(View.GONE);
            llTitleLayout.setScrollY(0);
        }else if (scrollY>=mRlTurnUpHometownTitle.getTop()-mRlNearbyHometownTitle2.getHeight() && scrollY <mRlTurnUpHometownTitle.getTop()){
            mRlTurnUpHometownTitle2.setVisibility(View.VISIBLE);
            mRlNearbyHometownTitle2.setVisibility(View.VISIBLE);
            llTitleLayout.setScrollY(scrollY-mRlTurnUpHometownTitle.getTop()+mRlNearbyHometownTitle2.getHeight());
        }else if (scrollY>=mRlTurnUpHometownTitle.getTop()){
            mRlTurnUpHometownTitle2.setVisibility(View.VISIBLE);
            mRlNearbyHometownTitle2.setVisibility(View.VISIBLE);
            llTitleLayout.setScrollY(mRlNearbyHometownTitle2.getHeight());
        }

        if (scrollY > oldScrollY) {
            // 向下滑动
        }

        if (scrollY < oldScrollY) {
            // 向上滑动
        }

        if (scrollY == 0) {
            // 顶部
        }

        if (scrollY == (v.getChildAt(0).getMeasuredHeight() - v.getMeasuredHeight())) {
            // 底部
        }
    }

    private int playIndex = -1;

    private void playVideo (int position) {
        View itemView = mViewPagerLayoutManager.findViewByPosition(position);
        if (itemView == null) {
            Log.e(TAG,"itemView == null");
            return;
        }
        JzvdStd mJzPlayer = itemView.findViewById(R.id.jz_player_hometown);
        if (mJzPlayer != null) {
            playIndex = position;
            mJzPlayer.startVideo();
        }
    }

    private void releaseVideo(int position){
        View itemView = mViewPagerLayoutManager.findViewByPosition(position);
        if (itemView == null) {
            Log.e(TAG,"itemView == null");
            return;
        }
        JzvdStd mJzPlayer = itemView.findViewById(R.id.jz_player_hometown);
        mJzPlayer.release();
    }

    private void pauseVideo(){
        if (playIndex >-1){
            View itemView = mViewPagerLayoutManager.findViewByPosition(playIndex);
            if (itemView == null) {
                Log.e(TAG,"itemView == null");
                return;
            }
            JzvdStd mJzPlayer = itemView.findViewById(R.id.jz_player_hometown);
            if (mJzPlayer != null) {
                mJzPlayer.goOnPlayOnResume();
            }
        }
    }

    private void resumeVideo(){
        if (playIndex>-1){
            View itemView = mViewPagerLayoutManager.findViewByPosition(playIndex);
            if (itemView == null) {
                Log.e(TAG,"itemView == null");
                return;
            }
            JzvdStd mJzPlayer = itemView.findViewById(R.id.jz_player_hometown);
            if (mJzPlayer != null) {
                mJzPlayer.goOnPlayOnResume();
            }
        }
    }



    @Override
    protected void onResume() {
        super.onResume();
        resumeVideo();
        initDatas();
    }

    @Override
    protected void onPause() {
        super.onPause();
//        JzvdStd.goOnPlayOnPause();
        pauseVideo();
        pointViewLastIndex = mPagePointView.getLastIndex();
    }

    @Override
    public void onBackPressed() {
        if (Jzvd.backPress()) {
            return;
        }
        super.onBackPressed();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        TTVideoActUtils.removeActivity(this);
        if (hometownCirclePresenter != null) {
            hometownCirclePresenter.detachView();
            hometownCirclePresenter = null;
        }
        LocationUtils.getInstance(this).removeLocationUpdatesListener();
        if (null != messageCountBroadcastReceiver) {
            unregisterReceiver(messageCountBroadcastReceiver);
        }
    }

    @Override
    public void OnHometownCircle(HometownCircleReq data, String msg) {
        if (isFinishing()) return;
        PromptHelper.dismissLoadingDialog();
        showHometownCircleData(data,msg);
    }

    /**
     * 检测是否有定位权限
     * @return
     */
    private boolean hasGpsPermission () {
        boolean hasGpsPermission = true;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                    != PackageManager.PERMISSION_GRANTED) {
                hasGpsPermission = false;
            }
        }
        Log.e(TAG,"hasGpsPermission()-hasGpsPermission = " + hasGpsPermission);
        return hasGpsPermission;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == ACCESS_FINE_LOCATION_CODE) {
            if (hasGpsPermission()) {
                sendHometownCircleRequest();
            }
        }
    }

    private void registerMsgCountReceiver() {
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction(BroadcastAction.ACTION_MSG_COUNT_ACTION);
        messageCountBroadcastReceiver = new MessageCountBroadcastReceiver();
        registerReceiver(messageCountBroadcastReceiver, intentFilter);
    }

    /**
     * 未读消息数量接受广播
     */
    public class MessageCountBroadcastReceiver extends BroadcastReceiver {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (null != intent) {
                int data = intent.getIntExtra("data", 0);
                if (data > 0) {
                    tvMessageSum.setVisibility(View.VISIBLE);
                    tvMessageSum.setText(String.valueOf(data));
                }else{
                    tvMessageSum.setVisibility(View.GONE);
                }
            }
        }
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK){
            if (mSlidingUpPanelLayout.getPanelState() == SlidingUpPanelLayout.PanelState.COLLAPSED) {
                mSlidingUpPanelLayout.setPanelState(SlidingUpPanelLayout.PanelState.EXPANDED);
                return true;
            }
        }
        return super.onKeyDown(keyCode, event);
    }
}
