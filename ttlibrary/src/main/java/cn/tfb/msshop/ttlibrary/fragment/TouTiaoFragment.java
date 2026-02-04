package cn.tfb.msshop.ttlibrary.fragment;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;

import com.amap.api.location.AMapLocation;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.google.gson.Gson;
import com.mvp.base.activity.ActivityManager;
import com.mvp.base.fragment.BaseFragment;

import java.io.File;
import java.util.Arrays;
import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.TTConstant;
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
import cn.tfb.msshop.ttlibrary.entity.UnclaimedGiftInfo;
import cn.tfb.msshop.ttlibrary.presenter.impl.TouTiaoPresenterImpl2;
import cn.tfb.msshop.ttlibrary.ucg.TTPlayVideoActivity;
import cn.tfb.msshop.ttlibrary.ui.MyPageActivity;
import cn.tfb.msshop.ttlibrary.ui.SearchActivity2;
import cn.tfb.msshop.ttlibrary.ui.TTPublishActivity;
import cn.tfb.msshop.ttlibrary.ui.TTRankingMoreListActivity;
import cn.tfb.msshop.ttlibrary.ui.dialog.SquareStoreDetailDialog;
import cn.tfb.msshop.ttlibrary.ui.dialog.TTLevelUpDialog;
import cn.tfb.msshop.ttlibrary.util.Constant;
import cn.tfb.msshop.ttlibrary.util.CrashUtils;
import cn.tfb.msshop.ttlibrary.util.GiftAnimManage;
import cn.tfb.msshop.ttlibrary.util.LocationUtil;
import cn.tfb.msshop.ttlibrary.util.LogUtils;
import cn.tfb.msshop.ttlibrary.util.PermissionConstants;
import cn.tfb.msshop.ttlibrary.util.PermissionUtils;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.StatusBarUtil;
import cn.tfb.msshop.ttlibrary.util.TTPublishUtils;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.util.TTVideoRecodeManage;
import cn.tfb.msshop.ttlibrary.util.points.PointConstant;
import cn.tfb.msshop.ttlibrary.util.points.PointPathListManage;
import cn.tfb.msshop.ttlibrary.view.ITouTiaoView;
import cn.tfb.msshop.ttlibrary.widget.TTNewUserDialog;


/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (2018/11/13)
 */
public class TouTiaoFragment extends BaseFragment<TouTiaoPresenterImpl2> implements ITouTiaoView, BaseFragment.OnReceiverCallbackListener,
        View.OnClickListener, TTPublishUtils.OnPublishListener, LocationUtil.LocationListener {

    ImageView myHeadLineBtn;

    RelativeLayout tabLayout;

    HometownTouTiaoFragment hometownTouTiaoFragment;

    private boolean isFirstVisible = false;

    private boolean isLazy = false;

    private ImageView searchBtn;

    private ImageView rankBtn;

    public static TouTiaoFragment newInstance(boolean isLazy) {
        Bundle args = new Bundle();
        args.putBoolean("isLazy", isLazy);
        TouTiaoFragment fragment = new TouTiaoFragment();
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
        myHeadLineBtn = mView.findViewById(R.id.me_head_line_btn);
        searchBtn = mView.findViewById(R.id.search_btn);
        rankBtn = mView.findViewById(R.id.rank_btn);
        searchBtn.setOnClickListener(this);
        myHeadLineBtn.setOnClickListener(this);
        rankBtn.setOnClickListener(this);
        StatusBarUtil.replaceStatusBarHeight(getActivity(), mView.findViewById(R.id.status_bar));
    }

    @Override
    protected int getLayoutId() {
        return R.layout.tt_fragment_toutiao2;
    }

    @Override
    protected TouTiaoPresenterImpl2 createPresenter() {
        return new TouTiaoPresenterImpl2(this);
    }

    @Override
    protected void initToolBar() {

    }

    @Override
    protected void initData() {
        if (!isLazy) {
            lazyInit();
        }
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
                            LocationUtil.getInstance().getLocation(TouTiaoFragment.this);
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
    }

    private boolean hidden = true;

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        this.hidden = hidden;
        if (!hidden && mBasePresenter != null) {
            mBasePresenter.getUserLevelUpdateInfo();
        }
    }


    private void lazyInit() {
        hidden = false;
        PointPathListManage.removeAll();
        PointPathListManage.savePath(this, PointConstant.HomeTownPage.PAGE);
        if (getChildFragmentManager().getFragments() != null) {
            for (Fragment fragment : getChildFragmentManager().getFragments()) {
                if (fragment instanceof HometownTouTiaoFragment)
                    hometownTouTiaoFragment = (HometownTouTiaoFragment) fragment;
            }
        }
        if (hometownTouTiaoFragment == null) {
            hometownTouTiaoFragment = new HometownTouTiaoFragment();
            getChildFragmentManager().beginTransaction().add(R.id.constraint_layout, hometownTouTiaoFragment, "hometownTouTiaoFragment").show(hometownTouTiaoFragment).commit();
        } else {
            getChildFragmentManager().beginTransaction().show(hometownTouTiaoFragment).commit();
        }
        registerBoradcastReceiver(BroadcastAction.ACTION_PUBLISH_TT_VIDEO,
                TTConstant.USER_ACCOUNT_CHANGE,
                TTConstant.REFRESH_DATA,
                BroadcastAction.ACTION_LOGIN_SUCCESS,
                BroadcastAction.ACTION_SET_HOMETOWN_ADDRESS,
                BroadcastAction.ACTION_SWITCH_TT_MAIN
        );
        setReceiverListener(this);
        isFirstVisible = false;
        PointPathListManage.savePath(TouTiaoFragment.this, PointConstant.HomeTownPage.PAGE);
        getLocation();
        reLoadData(true);
        mBasePresenter.getRankImage();
    }

    public void onClick(View view) {
        int i = view.getId();
        if (i == R.id.me_head_line_btn) {
            if (!TTConfig.hasLogin()) {
                TTConfig.noUserLoginDo(getActivity());
                return;
            }
            MyPageActivity.intentStart(getActivity());
//            testGift();
//            startActivity(getActivity(),TTPublishActivity.class);
        } else if (i == R.id.search_btn) {
            if (!TTConfig.hasLogin()) {
                TTConfig.noUserLoginDo(getActivity());
                return;
            }
            SearchActivity2.startAct(mActivity,SearchActivity2.SEARCH_TYPE_TOUTIAO);
//            startActivity(getActivity(),SearchActivity.class);
        }else if (i == R.id.rank_btn){
            TTRankingMoreListActivity.startAct(getActivity());
//            showNewUserDialog();
        }
    }


    public void showNewUserDialog(){
        TTNewUserDialog dialog = new TTNewUserDialog();
        dialog.setType(TTNewUserDialog.TYPE_NO_COMPLETE);
        dialog.show(getChildFragmentManager(),"TTNewUserDialog");
    }



    public void startRecordVideoPage() {
        PointPathListManage.setClickName(PointConstant.HomeTownPage.CLICK_VIDEO_RELEASE);
        TTVideoRecodeManage.getInstance().startRecordVideoPage(getContext(), getChildFragmentManager());
    }

    public void openLife() {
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

    public void uploadSucceed(int publishId, String videoUrl, String coverUrl, int videoId) {
        LogUtils.e("update", "上报服务器成功");
        PromptHelper.showToast(getActivity(), "上传成功");
        hometownTouTiaoFragment.uploadSuccess(publishId, videoUrl, coverUrl, videoId);
    }

    public void uploadFail(int publishId) {
        LogUtils.e("update", "上报服务器失败");
        hometownTouTiaoFragment.uploadFail(publishId);
    }

    public void uploadProgress(int publishId, int progress) {
        hometownTouTiaoFragment.uploadProgress(publishId, progress);
    }

    public void startUploadVideo(TTVideoInfo info) {
        hometownTouTiaoFragment.startUploadVideo(info);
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
        if (info.hasData) {
            new TTLevelUpDialog().show(getChildFragmentManager(), info.userTypeAfter, info.id);
        }
    }

    @Override
    public void showLiftTab() {
    }

    @Override
    public void setRankImage(TTRankImageBean bean) {
        if (bean!=null){
            Glide.with(this).load(bean.picUrl).diskCacheStrategy(DiskCacheStrategy.ALL).into(rankBtn);
        }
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
        } else {
            Log.e("首页通知", "无数据");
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
            reLoadData(true);
        } else if (BroadcastAction.ACTION_SET_HOMETOWN_ADDRESS.equals(intent.getAction())) {
            reLoadData(false);
        } else if (BroadcastAction.ACTION_LOGIN_OUT_ACTION.equals(intent.getAction())) {
            TTConfig.userAccount = null;
            TTConfig.setHomeNumber(null);
            TTConfig.setUserHomeTown(null);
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
        PointPathListManage.removeAll();
        PointPathListManage.savePath(TouTiaoFragment.class,PointConstant.HomeTownPage.PAGE);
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
        LogUtils.eTag("toutiao","onPause");
    }


    @Override
    public void onResume() {
        super.onResume();
        LogUtils.eTag("toutiao","onResume");
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        GiftAnimManage.instant().stop();
        LocationUtil.getInstance().removeLocationListener(this);
    }

    /*-----------------------------   商城调用 ------------------------*/

    private onPageChange onPageChange;

    public void setOnPageChange(TouTiaoFragment.onPageChange onPageChange) {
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
}
