package cn.tfb.msshop.ttlibrary.fragment;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.support.v4.content.ContextCompat;
import android.support.v4.view.ViewPager;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.amap.api.location.AMapLocation;
import com.google.gson.Gson;
import com.mvp.base.fragment.BaseFragment;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.TTConstant;
import cn.tfb.msshop.ttlibrary.adapter.CustomPagerAdapter;
import cn.tfb.msshop.ttlibrary.constants.BroadcastAction;
import cn.tfb.msshop.ttlibrary.constants.Constants;
import cn.tfb.msshop.ttlibrary.entity.AddressInfo;
import cn.tfb.msshop.ttlibrary.entity.HomeTownCountBean;
import cn.tfb.msshop.ttlibrary.entity.TTRankImageBean;
import cn.tfb.msshop.ttlibrary.entity.TTSystemConfig;
import cn.tfb.msshop.ttlibrary.entity.TTUserAccount;
import cn.tfb.msshop.ttlibrary.entity.TTUserLevelUpdateInfo;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.entity.TXUGCPublishTypeDef;
import cn.tfb.msshop.ttlibrary.presenter.impl.TouTiaoPresenterImpl;
import cn.tfb.msshop.ttlibrary.ucg.TTPlayVideoActivity;
import cn.tfb.msshop.ttlibrary.ui.MyPageActivity;
import cn.tfb.msshop.ttlibrary.ui.SearchActivity2;
import cn.tfb.msshop.ttlibrary.ui.dialog.TTLevelUpDialog;
import cn.tfb.msshop.ttlibrary.util.Constant;
import cn.tfb.msshop.ttlibrary.util.CrashUtils;
import cn.tfb.msshop.ttlibrary.util.GiftAnimManage;
import cn.tfb.msshop.ttlibrary.util.LocationUtil;
import cn.tfb.msshop.ttlibrary.util.LogUtils;
import cn.tfb.msshop.ttlibrary.util.MainHandler;
import cn.tfb.msshop.ttlibrary.util.PermissionConstants;
import cn.tfb.msshop.ttlibrary.util.PermissionUtils;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.ScreenUtil;
import cn.tfb.msshop.ttlibrary.util.StatusBarUtil;
import cn.tfb.msshop.ttlibrary.util.TTPublishUtils;
import cn.tfb.msshop.ttlibrary.util.TTVideoRecodeManage;
import cn.tfb.msshop.ttlibrary.util.points.PointConstant;
import cn.tfb.msshop.ttlibrary.util.points.PointPathListManage;
import cn.tfb.msshop.ttlibrary.view.ITouTiaoView;
import cn.tfb.msshop.ttlibrary.widget.LoadingDialog;
import cn.tfb.msshop.ttlibrary.widget.SlideViewPager;
import cn.tfb.msshop.ttlibrary.widget.TTTabCentreBar;
import cn.tfb.msshop.ttlibrary.widget.tabIndicator.TabIndicator;


/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (2018/11/13)
 */
public class TouTiaoFragment2 extends BaseFragment<TouTiaoPresenterImpl> implements ITouTiaoView, BaseFragment.OnReceiverCallbackListener,
        View.OnClickListener, TTPublishUtils.OnPublishListener, LocationUtil.LocationListener {

    private final int[] lightTabBarIcon = {R.drawable.tt_icon_tab_home, R.drawable.tt_icon_tab_sort, R.drawable.tt_icon_tab_shop_cat, R.drawable.tt_icon_tab_me};
    private final int[] darkTabBarIcon = {R.drawable.tt_icon_tab_home_dark, R.drawable.tt_icon_tab_sort_dark, R.drawable.tt_icon_tab_shop_cat_dark, R.drawable.tt_icon_tab_me_dark};
    private final String[] tabTitle = {"首页", "分类", "购物车", "我的"};

    TabIndicator tabIndicator;
    SlideViewPager vpContent;
    ImageView myHeadLineBtn;

    ImageView homeTownListBtn;
    ImageView homeBtn;

    RelativeLayout tabLayout;

    View statusBar;

    TTTabCentreBar mTabBar;

    private ArrayList<Fragment> fragmentList;
    private List<CharSequence> tab_list;
    HometownTouTiaoFragment hometownTouTiaoFragment;
    SquareFragment squareFragment;

    private CustomPagerAdapter mPagerAdapter;
    private LoadingDialog loadingDialog;

    private boolean isFirstVisible = false;

    private boolean isLazy = false;

    private ImageView searchBtn;

    private int topMenuMarginTop;

    private int selectorPage;

    private HomeTownCountBean townBean, countyBean;

    private boolean hasGetTXUGCInfo = false;

    private boolean isDark;

    private boolean hasCreate;

    public static TouTiaoFragment2 newInstance(boolean isLazy) {
        Bundle args = new Bundle();
        args.putBoolean("isLazy", isLazy);
        TouTiaoFragment2 fragment = new TouTiaoFragment2();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        isFirstVisible = true;
        if (getArguments() != null) {
            isLazy = getArguments().getBoolean("isLazy");
        }
    }

    @Override
    protected void initView() {
        tabLayout = mView.findViewById(R.id.tab_layout);
        tabIndicator = mView.findViewById(R.id.tabIndicator);
        vpContent = mView.findViewById(R.id.vp_content);
        myHeadLineBtn = mView.findViewById(R.id.me_head_line_btn);
        homeTownListBtn = mView.findViewById(R.id.iv_home_town_list);
        homeBtn = mView.findViewById(R.id.home_btn);
        searchBtn = mView.findViewById(R.id.search_btn);

        statusBar = mView.findViewById(R.id.status_bar);

        mTabBar = mView.findViewById(R.id.tab_bar);

        mView.findViewById(R.id.me_head_line_btn).setOnClickListener(this);
        mView.findViewById(R.id.search_btn).setOnClickListener(this);
        homeBtn.setOnClickListener(this);
        homeTownListBtn.setOnClickListener(this);
        StatusBarUtil.replaceStatusBarHeight(getActivity(), statusBar);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_toutiao;
    }

    @Override
    protected TouTiaoPresenterImpl createPresenter() {
        return new TouTiaoPresenterImpl(this);
    }

    @Override
    protected void initToolBar() {

    }

    @Override
    protected void initData() {
//        LocationUtil.getInstance().startLocation(false);
        if (!isLazy) {
            lazyInit();
        }
    }

    /**
     * 设置图标风格
     *
     * @param isDark 是否黑色
     */
    private void setTabDark(boolean isDark) {
        this.isDark = isDark;
        StatusBarUtil.setTranslucentBar(getActivity(), true, isDark);
        if (isDark) {
            tabLayout.setBackgroundColor(ContextCompat.getColor(getContext(), R.color.white));
        } else {
//            tabLayout.setBackgroundResource(R.drawable.tt_main_title_bg_shadow);
            tabLayout.setBackground(null);
        }

        searchBtn.setImageResource(isDark ? R.drawable.tt_icon_main_search_gray : R.drawable.tt_icon_main_search_white);
        myHeadLineBtn.setImageResource(isDark ? R.drawable.tt_icon_main_me_gray : R.drawable.tt_icon_main_me_white);
        homeBtn.setImageResource(isDark ? R.drawable.tt_main_home_btn_gray_selector : R.drawable.tt_main_home_btn_white_selector);
        tabIndicator.setTextColor(isDark ? R.color.color_999999 : R.color.color_white_60);
        tabIndicator.setSelectTextColor(isDark ? R.color.color_e6_ff6619 : R.color.white);
        tabIndicator.setIndicatorColor(isDark ? R.color.color_e6_ff6619 : R.color.white);
        tabIndicator.refresh();
        mTabBar.setVisibility(isDark ? View.VISIBLE : View.GONE);
//        mTabBar.setVisibility(View.GONE);
        mTabBar.setBackgroundColor(ContextCompat.getColor(getContext(), isDark ? R.color.white : R.color.color_80_1A1B1F));
        mTabBar.refresh();
    }

    @SuppressLint("WrongConstant")
    private void getLocation() {
        PermissionUtils.permission(
                PermissionConstants.LOCATION,
                PermissionConstants.STORAGE,
                Manifest.permission.READ_PHONE_STATE)
                .callback(new PermissionUtils.FullCallback() {

                    @SuppressLint("MissingPermission")
                    @Override
                    public void onGranted(List<String> permissionsGranted) {
                        Log.e("permission", "授予了权限:" + Arrays.toString(permissionsGranted.toArray()));
                        if (permissionsGranted.contains(Manifest.permission.ACCESS_FINE_LOCATION)) {
                            //权限已经被授予，在这里直接写要执行的相应方法即可
                            LocationUtil.getInstance().getLocation(TouTiaoFragment2.this);
                        }
                        if (permissionsGranted.contains(Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
                            //权限已经被授予，在这里直接写要执行的相应方法即可
                            File file = new File(TTConfig.LOG_SAVE_FILE);
                            if (!file.exists()) {
                                file.mkdirs();
                            }
                            CrashUtils.init(file);
                            Log.e("CrashUtils", "Crash日志收集开启成功");
                        }
                    }

                    @Override
                    public void onDenied(List<String> permissionsDeniedForever, List<String> permissionsDenied) {
                        Log.e("permission", "拒绝了权限");
                    }
                })
                .request();
    }

    @Override
    protected void registerListener() {

    }

    @Override
    public void setUserVisibleHint(boolean isVisibleToUser) {
        super.setUserVisibleHint(isVisibleToUser);
        if (isFirstVisible && isVisibleToUser) {
            lazyInit();
        }
//        if (hasCreate && mainFragment !=null && selectorPage ==0){
//            if (isVisibleToUser){
//                mainFragment.resumePlay();
//            }else{
//                mainFragment.pausePlay();
//            }
//        }
    }

    private boolean hidden = true;

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        this.hidden = hidden;
        if (!hidden && mBasePresenter != null && selectorPage == 0) {
            mBasePresenter.getUserLevelUpdateInfo();
        }
        if (hasCreate && squareFragment != null && selectorPage == 1) {
            squareFragment.setUserVisibleHint(!hidden);
            if (mBasePresenter != null)
                mBasePresenter.userLoginSquare(!hidden);
            if (hidden) {
                GiftAnimManage.instant().stop();
            } else {
            }
        }
    }


    private void lazyInit() {
        hidden = false;
        PointPathListManage.removeAll();
        PointPathListManage.savePath(this, PointConstant.HomeTownPage.PAGE);
        mTabBar.setOnTabLoad(new TTTabCentreBar.OnTabLoad() {
            @Override
            public void onTabLoad(View view, int position) {
                ImageView iv = view.findViewById(R.id.tab_icon);
                TextView tv = view.findViewById(R.id.tab_tv);
                iv.setImageResource(isDark ? darkTabBarIcon[position] : lightTabBarIcon[position]);
                tv.setText(tabTitle[position]);
                tv.setTextColor(ContextCompat.getColor(getContext(), isDark ? R.color.color_666666 : R.color.color_BFBFBF));
            }
        });

        mTabBar.setOnTabClick(new TTTabCentreBar.onTabClick() {
            @Override
            public boolean onTabClick(View view, int position) {
                if (onBottomTabClick != null)
                    onBottomTabClick.onTabClick(position);
                return false;
            }

            @Override
            public void onCentreClick(View view) {
                startRecordVideoPage();
            }
        });

        loadingDialog = PromptHelper.getLoadingDialog(getActivity(), "请稍后...");
        if (getChildFragmentManager().getFragments() != null) {
            for (Fragment fragment : getChildFragmentManager().getFragments()) {
                if (fragment instanceof HometownTouTiaoFragment)
                    hometownTouTiaoFragment = (HometownTouTiaoFragment) fragment;
                if (fragment instanceof SquareFragment)
                    squareFragment = (SquareFragment) fragment;
            }
        }
        fragmentList = new ArrayList<>();
        if (hometownTouTiaoFragment == null)
            hometownTouTiaoFragment = new HometownTouTiaoFragment();
        if (squareFragment == null)
            squareFragment = new SquareFragment();
        fragmentList.add(hometownTouTiaoFragment);
        fragmentList.add(squareFragment);
        tab_list = new ArrayList<>();
        tab_list.add("家乡");
        tab_list.add("广场");
        mPagerAdapter = new CustomPagerAdapter(getChildFragmentManager(), fragmentList, tab_list);

        registerBoradcastReceiver(BroadcastAction.ACTION_PUBLISH_TT_VIDEO,
                TTConstant.USER_ACCOUNT_CHANGE,
                TTConstant.REFRESH_DATA,
                BroadcastAction.ACTION_LOGIN_SUCCESS,
                BroadcastAction.ACTION_SET_HOMETOWN_ADDRESS,
                BroadcastAction.ACTION_SWITCH_TT_MAIN
        );
        setReceiverListener(this);
        isFirstVisible = false;

        vpContent.setAdapter(mPagerAdapter);
        vpContent.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
            }

            @Override
            public void onPageSelected(int position) {
                if (selectorPage != position) {
                    mBasePresenter.userLoginSquare(position == 1);
                    if (position == 0) {
                        GiftAnimManage.instant().stop();
                    } else {
//                        GiftAnimManage.instant().start();
                    }
                }
                selectorPage = position;
                setTabDark(position == 0);
                myHeadLineBtn.setVisibility(position == 1 ? View.GONE : View.VISIBLE);
                searchBtn.setVisibility(position == 1 ? View.GONE : View.VISIBLE);
                if (onPageChange != null)
                    onPageChange.onChange(position);
            }

            @Override
            public void onPageScrollStateChanged(int state) {
                if (state != 1) return;
            }
        });
        vpContent.setOffscreenPageLimit(fragmentList.size());
        tabIndicator.setCustomTitle(tab_list);
        tabIndicator.setupWithViewPager(vpContent);
        tabIndicator.setOnIndicatorChangeListener(new TabIndicator.OnIndicatorChange() {
            @Override
            public void onChange(int position) {
                if (vpContent.getCurrentItem() == 0 && position == 0) {
                    hometownTouTiaoFragment.toTop();
                }
                if (position == 0) {
                    PointPathListManage.savePath(TouTiaoFragment2.this, PointConstant.HomeTownPage.PAGE);
                } else if (position == 1) {
                    PointPathListManage.savePath(TouTiaoFragment2.this, PointConstant.SquarePage.PAGE);
                } else if (position == 2) {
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
                        }
                    }
                }
            }
        });
        setTabDark(true);
        getLocation();

        reLoadData(true);
        if (isJumpSquare) {
            vpContent.setCurrentItem(1);
            isJumpSquare = false;
        }
        hasCreate = true;
//        StatusBarUtil.setTranslucentBar(getActivity(),true,true);
//        MainHandler.get().postDelayed(closeTopMenuRunnable,10*1000);
    }

    public void onClick(View view) {
        int i = view.getId();

        if (i == R.id.me_head_line_btn) {
            if (!TTConfig.hasLogin()) {
                TTConfig.noUserLoginDo(getActivity());
                return;
            }
            MyPageActivity.intentStart(getActivity());
        } else if (i == R.id.search_btn) {
            if (!TTConfig.hasLogin()) {
                TTConfig.noUserLoginDo(getActivity());
                return;
            }
            SearchActivity2.startAct(mActivity,SearchActivity2.SEARCH_TYPE_TOUTIAO);
//            startActivity(getActivity(),SearchActivity.class);
        }
    }

    public void startRecordVideoPage() {
        PointPathListManage.setClickName(PointConstant.HomeTownPage.CLICK_VIDEO_RELEASE);
        TTVideoRecodeManage.getInstance().startRecordVideoPage(getContext(), getChildFragmentManager());
    }

    private boolean isJumpSquare = false;

    public void jumpSquare() {
        if (mPagerAdapter != null && vpContent != null && hasCreate) {
            vpContent.setCurrentItem(1);
        } else {
            isJumpSquare = true;
        }
    }

    public void jumpHometown() {
        if (mPagerAdapter != null && vpContent != null && hasCreate) {
            vpContent.setCurrentItem(0);
        } else {
            isJumpSquare = false;
        }
    }


    public void uploadSucceed(int publishId, String videoUrl, String coverUrl, int videoId) {
        LogUtils.e("update", "上报服务器成功");
        PromptHelper.showToast(getActivity(), "上传成功");
        hometownTouTiaoFragment.uploadSuccess(publishId, videoUrl, coverUrl, videoId);
//        nearByTouTiaoFragment.uploadSuccess(videoUrl, coverUrl, videoId);
    }

    public void uploadFail(int publishId) {
        LogUtils.e("update", "上报服务器失败");
        hometownTouTiaoFragment.uploadFail(publishId);
//        nearByTouTiaoFragment.uploadFail();
    }

    public void uploadProgress(int publishId, int progress) {
        hometownTouTiaoFragment.uploadProgress(publishId, progress);
//        nearByTouTiaoFragment.uploadProgress(progress);
    }

    public void startUploadVideo(TTVideoInfo info) {
        hometownTouTiaoFragment.startUploadVideo(info);
//        nearByTouTiaoFragment.startUploadVideo(info);
    }

    @Override
    public void checkBlacklistSuccess(TTUserAccount entity) {
        if (entity == null) {
            toast("网络异常，请稍后再试。");
            return;
        }
        TTConfig.userAccount = entity;
        TTConfig.setUserHomeTown(entity.getHeadlineHomeAddress());
        TTConfig.setHomeNumber(entity.getHometownNum());
        if (TTConfig.getUserHomeTown() != null && (TTConfig.getUserHomeTown().latitude == null || TTConfig.getUserHomeTown().longitude == null)) {
            AddressInfo info = TTConfig.getUserHomeTown();
            //没有定位地址
            mBasePresenter.setHomeAddress(info.province, info.provinceId, info.city, info.cityId, info.area, info.areaId, info.town, info.townId, info.address);
        }

        sendBroadcast(TTConstant.USER_ACCOUNT_CHANGE);
    }

    @Override
    public void checkBlacklistFail() {
    }

    @Override
    public void onTopResult(List<HomeTownCountBean> list) {
        if (list != null) {
            for (int i = 0; i < list.size(); i++) {
                HomeTownCountBean bean = list.get(i);
                if (bean.type == 1) {
                    townBean = bean;
                } else if (bean.type == 2) {
                    countyBean = bean;
                }
            }
        }
        if (hometownTouTiaoFragment != null)
            hometownTouTiaoFragment.onTopResult(list);
    }

    @Override
    public void getTownVideoListSuccess(List<TTVideoInfo> list, int type) {
        startLivePlay(type, list);
    }

    @Override
    public void setHomeAddressSuccess(String address, boolean isGet) {
        reLoadData(true);
    }

    @Override
    public void setHomeAddressFailed(String msg) {

    }

    @Override
    public void getTTSystemConfigSuccess(TTSystemConfig config) {
    }

    @Override
    public void getUserLevelUpdateInfoSuccess(TTUserLevelUpdateInfo info) {
        TTConfig.taskHasGuided = info.taskHasGuided;
        if (info.hasData && selectorPage == 0) {
            new TTLevelUpDialog().show(getChildFragmentManager(), info.userTypeAfter, info.id);
        }
    }

    @Override
    public void showLiftTab() {
        if (!tab_list.contains("生活")) {
            tab_list.add("生活");
            tabIndicator.setCustomTitle(tab_list);
            ViewGroup.LayoutParams lp = tabIndicator.getLayoutParams();
            lp.width = ScreenUtil.dip2px(180);
            tabIndicator.setLayoutParams(lp);
            tabIndicator.refresh();
        }
    }

    @Override
    public void setRankImage(TTRankImageBean bean) {

    }

    /**
     * 开始播放视频
     */
    @SuppressLint("WrongConstant")
    private void startLivePlay(final int type, final List<TTVideoInfo> list) {
        PermissionUtils.permission(Manifest.permission.READ_PHONE_STATE, PermissionConstants.STORAGE)
                .callback(new PermissionUtils.SimpleCallback() {
                    @Override
                    public void onGranted() {
                        startPlay(type, list);
                    }

                    @Override
                    public void onDenied() {
                        startPlay(type, list);
                    }
                }).request();
    }

    public void startPlay(int type, List<TTVideoInfo> list) {
        if (list == null && list.size() < 1) return;
        TTPlayVideoActivity.start(getActivity(), type == 2 ? TTPlayVideoActivity.TYPE_COUNTY_LIST : TTPlayVideoActivity.TYPE_TOWN_LIST, 1, 10, list, 0);
    }

    public void setBundle(final Bundle bundle) {
        if (bundle != null) {
            Log.e("首页通知", bundle.toString());
            if (bundle.getInt(Constant.INTENT_ACTION_KEY, 0) == Constant.Action.AIRDROP_GIFT_SUCCESS) {
                MainHandler.get().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        jumpSquare();
                        if (squareFragment != null) {
                            squareFragment.grantGiftSuccess(bundle);
                        }
                    }
                }, 100);
            } else {
                jumpHometown();
            }
        } else {
            Log.e("首页通知", "无数据");
            jumpHometown();
        }
    }

    @Override
    public void receiverUpdate(Intent intent) {
        if (intent == null) {
            return;
        }
        if (intent.getAction().equals(BroadcastAction.ACTION_PUBLISH_TT_VIDEO)) {
            Log.e("uploadVideo", "接收到上传视频广播");
            TXUGCPublishTypeDef.TXPublishParam txpublishParam = (TXUGCPublishTypeDef.TXPublishParam) intent.getSerializableExtra(Constants.DATA);
            if (txpublishParam != null) {
                //判断重复上传
                for (TXUGCPublishTypeDef.TXPublishParam txPublishParam : TTConfig.hasUpdataList) {
                    if (txPublishParam.coverPath.equals(txpublishParam.coverPath) && txPublishParam.videoPath.equals(txpublishParam.videoPath)) {
                        Log.e("uploadVideo", "视频已经上传");
                        return;
                    }
                }
                TTConfig.hasUpdataList.add(txpublishParam);
                Log.e("uploadVideo", "接收到视频上传广播，videoPath:" + txpublishParam.videoPath + "  coverPath:" + txpublishParam.coverPath);

                uploadVideo(txpublishParam);
            }
        } else if (TTConstant.USER_ACCOUNT_CHANGE.equals(intent.getAction())) {
            if (hometownTouTiaoFragment != null)
                hometownTouTiaoFragment.refreshHomeTownData();

        } else if (TTConstant.REFRESH_DATA.equals(intent.getAction())) {
            boolean isRefreshBlack = intent.getBooleanExtra("refreshBlack", false);
            reLoadData(isRefreshBlack);
        } else if (TTConstant.REFRESH_USER_DATA.equals(intent.getAction())) {
            if (mBasePresenter != null && TTConfig.hasLogin())
                mBasePresenter.checkBlacklist(false);
        } else if (BroadcastAction.ACTION_LOGIN_SUCCESS.equals(intent.getAction())) {//登陆成功
            if (selectorPage == 1)
                mBasePresenter.userLoginSquare(true);
            reLoadData(true);
        } else if (BroadcastAction.ACTION_SET_HOMETOWN_ADDRESS.equals(intent.getAction())) {
            mBasePresenter.userLoginSquare(selectorPage == 1);
            reLoadData(false);
        } else if (BroadcastAction.ACTION_LOGIN_OUT_ACTION.equals(intent.getAction())) {
            TTConfig.userAccount = null;
            TTConfig.setHomeNumber(null);
            TTConfig.setUserHomeTown(null);
            mBasePresenter.userLoginSquare(selectorPage == 1);
        } else if (BroadcastAction.ACTION_SWITCH_TT_MAIN.equals(intent.getAction())) {

        }
    }

    private void reLoadData(boolean isRefreshBlack) {
        if (mBasePresenter == null) return;
        mBasePresenter.getTTSystemConfigData();
        mBasePresenter.configData();
        if (!TTConfig.hasLogin()) return;
        if (isRefreshBlack)
            mBasePresenter.checkBlacklist(false);
        mBasePresenter.getHomeTownCount();
        if (!isHidden())
            mBasePresenter.getUserLevelUpdateInfo();
    }

    public void uploadVideo(TXUGCPublishTypeDef.TXPublishParam param) {
        Log.e("uploadVideo", "开始上传:" + new Gson().toJson(param));
        TTPublishUtils utils = new TTPublishUtils(param);
        utils.setOnPublishListener(this);
        utils.startPublish();
    }

    @Override
    public void onStartPublish(TTVideoInfo info) {
        startUploadVideo(info);
    }

    @Override
    public void onPublishProgress(int id, int progress) {
        Log.i("uploadVideo", "上传进度：" + progress);
        uploadProgress(id, progress);
    }

    @Override
    public void onPublishComplete(TXUGCPublishTypeDef.TXPublishParam param) {
        Log.e("uploadVideo", "上传腾讯完成");
    }

    @Override
    public void onPublishError(int id, String msg) {
        Log.e("uploadVideo", "上传失败");
        uploadFail(id);
    }

    @Override
    public void onPushServerComplete(int publishId, String videoUrl, String coverUrl, int videoId) {
        uploadSucceed(publishId, videoUrl, coverUrl, videoId);
    }

    @Override
    public void onPushServerFail(int publishId, String msg) {
        uploadFail(publishId);
    }

    @Override
    public void onLocationSuccess(AMapLocation aMapLocation, boolean isHistory) {
        if (!isHistory) {
            if (mBasePresenter != null && TTConfig.hasLogin()) {
                mBasePresenter.checkBlacklist(false);
            }
        }
    }

    @Override
    public void onLocationDisable(boolean hasHistory) {

    }


    @Override
    public void onPause() {
        super.onPause();
        if (hasCreate && !hidden && squareFragment != null && selectorPage == 1) {
//            squareFragment.setUserVisibleHint(false);
            GiftAnimManage.instant().pause();
        }
    }


    @Override
    public void onResume() {
        super.onResume();
        if (hasCreate && !hidden && squareFragment != null && selectorPage == 1) {
//            squareFragment.setUserVisibleHint(true);
            GiftAnimManage.instant().resume();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        GiftAnimManage.instant().stop();
        LocationUtil.getInstance().removeLocationListener(this);
    }

    private onBottomTabClick onBottomTabClick;

    public void setOnBottomTabClick(TouTiaoFragment2.onBottomTabClick onBottomTabClick) {
        this.onBottomTabClick = onBottomTabClick;
    }

    public interface onBottomTabClick {
        void onTabClick(int postion);
    }


    /*-----------------------------   商城调用 ------------------------*/

    private onPageChange onPageChange;

    public void setOnPageChange(TouTiaoFragment2.onPageChange onPageChange) {
        this.onPageChange = onPageChange;
    }

    public interface onPageChange {
        /**
         * 切换fragment监听  0 推荐  1 家乡
         *
         * @param position
         */
        void onChange(int position);
    }

    /*-----------------------------   商城调用 ------------------------*/

    /**
     * 处理返回按键
     *
     * @return
     */
    public boolean handleBackEvent() {
        if (squareFragment != null) {
            if (squareFragment.isVisibleToUser()) {
                return squareFragment.handleBackEvent();
            }
        }
        return false;
    }

    public int getTabSize() {
        return tab_list == null ? 0 : tab_list.size();
    }
}
