package cn.tfb.msshop.ttlibrary.fragment;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.support.v7.widget.RecyclerView;
import android.support.v7.widget.SimpleItemAnimator;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import com.amap.api.location.AMapLocation;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.mvp.base.fragment.BaseFragment;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshLayout;
import com.scwang.smartrefresh.layout.listener.OnRefreshListener;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.adapter.TouTiaoVideoListAdapter;
import cn.tfb.msshop.ttlibrary.constants.BroadcastAction;
import cn.tfb.msshop.ttlibrary.constants.Constants;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.presenter.impl.NearByTouTiaoPresenterImpl;
import cn.tfb.msshop.ttlibrary.ucg.TTPlayVideoActivity;
import cn.tfb.msshop.ttlibrary.ui.SelectLocationActivity;
import cn.tfb.msshop.ttlibrary.util.BrvahUtils;
import cn.tfb.msshop.ttlibrary.util.LogUtils;
import cn.tfb.msshop.ttlibrary.util.PermissionConstants;
import cn.tfb.msshop.ttlibrary.util.PermissionUtils;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.util.event.PlayVideoEvent;
import cn.tfb.msshop.ttlibrary.view.INearbyTouTiaoView;
import cn.tfb.msshop.ttlibrary.util.GridSpacingItemDecoration;
import cn.tfb.msshop.ttlibrary.util.LocationUtil;
import cn.tfb.msshop.ttlibrary.widget.CircleProgressBar;
import cn.tfb.msshop.ttlibrary.widget.ProgressActivity;

/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (2018/11/13)
 */
public class NearByTouTiaoFragment extends BaseFragment<NearByTouTiaoPresenterImpl> implements INearbyTouTiaoView,
        BaseFragment.OnReceiverCallbackListener, LocationUtil.LocationListener,PlayVideoEvent.OnVideoMsgListener,
        View.OnClickListener {

    RecyclerView commonListRv;
    SmartRefreshLayout commonListRefresh;
    ProgressActivity commonListProgress;
    TextView setLocationBtn;
    TextView locationTv;

    private TouTiaoVideoListAdapter mUGCListViewAdapter  = new TouTiaoVideoListAdapter();
    //避免连击
    private long mLastClickTime = 0;
    boolean isRefresh;
    boolean isLoadMore;
//    private TXUGCPublish mTXugcPublish;
//    TXUGCPublishTypeDef.TXPublishParam txpublishParam;
    String locationAddress;
    double locationLat;
    double locationLon;

    String latitude;
    String longitude;
    CircleProgressBar progressBar;
    private boolean isPublish;

    private boolean isFirstVisible = false;

    private SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");


    @Override
    protected void initView() {
        commonListRv = mView.findViewById(R.id.common_list_rv);
        commonListRefresh = mView.findViewById(R.id.common_list_refresh);
        commonListProgress = mView.findViewById(R.id.common_list_progress);
        setLocationBtn = mView.findViewById(R.id.set_location_btn);
        locationTv = mView.findViewById(R.id.location_tv);
        setLocationBtn.setOnClickListener(this);
        setLocationBtn.setVisibility(View.GONE);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.fragment_nearby_toutiao;
    }

    @Override
    protected NearByTouTiaoPresenterImpl createPresenter() {
        return new NearByTouTiaoPresenterImpl(this);
    }

    @Override
    protected void initToolBar() {

    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        isFirstVisible = true;
    }

    @Override
    public void onResume() {
        super.onResume();
    }

    @Override
    public void setUserVisibleHint(boolean isVisibleToUser) {
        super.setUserVisibleHint(isVisibleToUser);
        if (isVisibleToUser && isFirstVisible){
            isFirstVisible = false;
            registerBoradcastReceiver(BroadcastAction.ACTION_PUBLISH_TT_VIDEO, BroadcastAction.ACTION_UPDATE_VIDEO_LIST_SUCCESS, BroadcastAction.ACTION_LOGIN_SUCCESS);
            setReceiverListener(this);
            if (mUGCListViewAdapter==null || mUGCListViewAdapter.getData().size()<1){
                commonListProgress.showLoading();
            }
            getLocation();
        }
    }

    @Override
    protected void initData() {
        initVideoListView();
    }

    public void toTop(){
        if (commonListRv!=null){
            commonListRv.scrollToPosition(0);
        }
    }

    private void getLocation(){
        PermissionUtils.permission(
                PermissionConstants.LOCATION)
                .rationale(new PermissionUtils.OnRationaleListener() {
                    @Override
                    public void rationale(ShouldRequest shouldRequest) {
                        LogUtils.e("再次申请");
                        shouldRequest.again(true);
                    }
                })
                .callback(new PermissionUtils.FullCallback() {
                    @Override
                    public void onGranted(List<String> permissionsGranted) {
                        Log.e("permission","授予了权限:");
                        //权限已经被授予，在这里直接写要执行的相应方法即可
                        commonListProgress.showLoading();
                        locationTv.setText("正在定位中");
                        LocationUtil.getInstance().getLocation(NearByTouTiaoFragment.this);
                    }

                    @Override
                    public void onDenied(List<String> permissionsDeniedForever, List<String> permissionsDenied) {
                        Log.e("permission","拒绝了权限");
                        locationTv.setText("定位权限未开启");


                        if (permissionsDeniedForever.contains(Manifest.permission.ACCESS_COARSE_LOCATION) || permissionsDeniedForever.contains(Manifest.permission.ACCESS_FINE_LOCATION)){
                            commonListProgress.showEmpty(getResources().getDrawable(R.mipmap.tt_icon_no_video_bg), "附近头条功能需要使用定位权限，请确认开启", "", "确认开启", new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    PermissionUtils.launchAppDetailsSettings(NearByTouTiaoFragment.this,0x56);
                                }
                            });
                        }else {
                            commonListProgress.showEmpty(getResources().getDrawable(R.mipmap.tt_icon_no_video_bg), "附近头条功能需要使用定位权限，请确认开启", "", "确认开启", new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    getLocation();
                                }
                            });

                        }
                    }
                })
                .request();
    }

    public void getData() {
        TTConfig.refreshLocationVideoListTime = sdf.format(new Date());
        mBasePresenter.getNearbyHeadlineVideoList(false);
    }

    @Override
    protected void registerListener() {
        commonListRefresh.setOnRefreshListener(new OnRefreshListener() {
            @Override
            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
                isRefresh = true;
                isLoadMore = false;
                if (!TextUtils.isEmpty(latitude) && !TextUtils.isEmpty(longitude)) {
                    getData();
                    return;
                }
                getLocation();
                commonListRefresh.finishRefresh(true);
            }
        });
        PlayVideoEvent.getInstance().addListener(this);
    }

    private void initVideoListView() {

        mUGCListViewAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                try {
                    if (0 == mLastClickTime || System.currentTimeMillis() - mLastClickTime > 1000) {
                        TTVideoInfo item = mUGCListViewAdapter.getData().get(position);
                        if (item == null) {
                            return;
                        }
                        if (item.isPublish()) {
                            showToast("视频上传中");
                            return;
                        }

                        startLivePlay(position);
                    }
                    mLastClickTime = System.currentTimeMillis();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
        mUGCListViewAdapter.setEnableLoadMore(true);
        mUGCListViewAdapter.setOnLoadMoreListener(new BaseQuickAdapter.RequestLoadMoreListener() {
            @Override
            public void onLoadMoreRequested() {
                isRefresh = false;
                isLoadMore = true;
                mBasePresenter.getNearbyHeadlineVideoList(true);
            }
        },commonListRv);
        RvUtils.with(getActivity()).gridLayout(2)
                .itemDecoration(new GridSpacingItemDecoration(2, getResources().getDimensionPixelSize(R.dimen.tt_dp4), true))
                .adapter(mUGCListViewAdapter)
                .into(commonListRv);
        ((SimpleItemAnimator)commonListRv.getItemAnimator()).setSupportsChangeAnimations(false);
    }

    /**
     * 开始播放视频
     */
    @SuppressLint("WrongConstant")
    private void startLivePlay(final int position) {
        PermissionUtils.permission(Manifest.permission.READ_PHONE_STATE,PermissionConstants.STORAGE)
                .callback(new PermissionUtils.SimpleCallback() {
                    @Override
                    public void onGranted() {
                        TTPlayVideoActivity.start(getActivity(),TTPlayVideoActivity.TYPE_NEARBY,mBasePresenter.getPageNo(),mBasePresenter.getPageSize(),mUGCListViewAdapter.getData(),position,latitude,longitude);
                    }

                    @Override
                    public void onDenied() {
                        TTPlayVideoActivity.start(getActivity(),TTPlayVideoActivity.TYPE_NEARBY,mBasePresenter.getPageNo(),mBasePresenter.getPageSize(),mUGCListViewAdapter.getData(),position,latitude,longitude);
                    }
                }).request();
    }

    @Override
    public void getNearbyHeadlineVideoListSuccess(List<TTVideoInfo> videoInfoList,boolean isMore) {
        commonListRefresh.finishRefresh();
        commonListRefresh.finishLoadMore();

        BrvahUtils.setData(mUGCListViewAdapter,videoInfoList,isMore,10);

        if (videoInfoList == null || videoInfoList.size() == 0) {
            if (!isMore) {
                commonListProgress.showEmpty(getResources().getDrawable(R.mipmap.tt_icon_no_video_bg), "~ 点击右下角按钮发布你的视频 ~", "");
            }
        }else{
            commonListProgress.showContent();
        }
    }

    @Override
    public void getNearbyHeadlineVideoListFail(boolean isMore) {
        commonListRefresh.finishRefresh();
        commonListRefresh.finishLoadMore();
        commonListProgress.showError(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                isRefresh = true;
                isLoadMore = false;
                if (TextUtils.isEmpty(latitude) || TextUtils.isEmpty(longitude)) {
                    initData();
                    return;
                }
                commonListProgress.showLoading();
                mBasePresenter.getNearbyHeadlineVideoList(false);
            }
        });
    }


    @Override
    public String getLat() {
        return latitude;
    }

    @Override
    public String getLon() {
        return longitude;
    }

    @Override
    public String getFirstVideoTime(boolean isMore) {
        return TTConfig.refreshLocationVideoListTime;
    }

    @Override
    public void receiverUpdate(Intent intent) {
        if (intent.getAction().equals(BroadcastAction.ACTION_PUBLISH_TT_VIDEO)) {
            return;
        }

        if (intent.getAction().equals(BroadcastAction.ACTION_UPDATE_VIDEO_LIST_SUCCESS)) {
            String type = intent.getStringExtra(Constants.TYPE);
            if (!"nearby".equals(type)) {
                return;
            }

            List<TTVideoInfo> temp = (List<TTVideoInfo>) intent.getSerializableExtra(Constants.DATA);
            int position = intent.getIntExtra(Constants.INDEX, -1);
            mUGCListViewAdapter.setNewData(temp);
            mUGCListViewAdapter.disableLoadMoreIfNotFullPage();
            if (position != -1) {
                commonListRv.scrollToPosition(position);
            }
            return;
        }

        if (intent.getAction().equals(BroadcastAction.ACTION_LOGIN_SUCCESS)) {
            isRefresh = true;
            isLoadMore = false;
            commonListProgress.showLoading();
            getData();
        }
    }

    @Override
    public void onLocationSuccess(AMapLocation aMapLocation,boolean isHistory) {
        setLocationBtn.setVisibility(View.VISIBLE);
        locationTv.setText(String.format("当前位置：%s", aMapLocation.getProvince()+aMapLocation.getCity()+aMapLocation.getDistrict()+aMapLocation.getAoiName()));
        locationAddress = aMapLocation.getProvince()+aMapLocation.getCity()+aMapLocation.getDistrict()+aMapLocation.getAoiName();
            locationLat = aMapLocation.getLatitude();
            locationLon = aMapLocation.getLongitude();
            latitude = aMapLocation.getLatitude() + "";
            longitude = aMapLocation.getLongitude() + "";
            getData();
    }

    @Override
    public void onLocationDisable(boolean hasHistory) {
        if (!hasHistory) {
            locationTv.setText("定位服务未开启");
            commonListProgress.showEmpty(getResources().getDrawable(R.mipmap.tt_icon_no_video_bg), "附近头条功能需要使用定位服务，请开启定位服务。", "", "前往开启", new View.OnClickListener() {
                @Override
                public void onClick(View v) {
//                getLocation();
                    Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                    startActivityForResult(intent, 0x56);
                }
            });
        }
    }


    @Override
    public void onClick(View view) {
        int i = view.getId();
        if (i == R.id.set_location_btn) {
            SelectLocationActivity.start(this,locationLat,locationLon,locationAddress,101);
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {

        if (requestCode == 0x56){
            getLocation();
        }

        if (resultCode != -1) {
            return;
        }

        if (requestCode == 101) {
            String location = data.getStringExtra(Constants.LocationConstants.LOCATION);
            double lat = data.getDoubleExtra(Constants.LocationConstants.LATITUDE,-1);
            double lon = data.getDoubleExtra(Constants.LocationConstants.LONGITUDE,-1);
            latitude = lat<0?"":lat+"";
            longitude = lon<0?"":lon+"";
            locationTv.setText(String.format("当前位置：%s", location));
            isRefresh = true;
            isLoadMore = false;
            commonListProgress.showLoading();
            getData();
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        PlayVideoEvent.getInstance().removeListener(this);
        LocationUtil.getInstance().removeLocationListener(this);
    }

    @Override
    public void onVideoMsgReceive(PlayVideoEvent.VideoMsg msg) {
        switch (msg.type) {
            case PlayVideoEvent.VideoMsg.TYPE_LOAD_MORE:
                if (msg.what != TTPlayVideoActivity.TYPE_NEARBY) return;
                if (mUGCListViewAdapter != null) {
                    if (msg.list != null)
                        mUGCListViewAdapter.addData(msg.list);
                    if (msg.isNoMore)
                        mUGCListViewAdapter.loadMoreEnd();
                    if (msg.pageNo != 0 && mBasePresenter != null) {
                        mBasePresenter.pageNo = msg.pageNo;
                    }
                }
                break;
            case PlayVideoEvent.VideoMsg.TYPE_SCROLL_TO:
                if (msg.what != TTPlayVideoActivity.TYPE_NEARBY) return;
                if (commonListRv != null && msg.position > -1) {
                    commonListRv.scrollToPosition(msg.position);
                }
                break;
            case PlayVideoEvent.VideoMsg.TYPE_SET_LIKE:
                if (mUGCListViewAdapter == null) return;
                if (msg.what == TTPlayVideoActivity.TYPE_NEARBY){
                    mUGCListViewAdapter.notifyItemChanged(msg.position);
                }else {
                    mUGCListViewAdapter.setLike(msg.videoId);
                }
                break;
            case PlayVideoEvent.VideoMsg.TYPE_VIDEO_UPDATA:
                if (mUGCListViewAdapter == null) return;
                if (msg.what == TTPlayVideoActivity.TYPE_NEARBY){
                    mUGCListViewAdapter.notifyItemChanged(msg.position);
                }else {
                    mUGCListViewAdapter.updataData(msg.videoId, msg.details);
                }
                break;
            case PlayVideoEvent.VideoMsg.TYPE_ADD_COMMENT:
                if (mUGCListViewAdapter == null) return;
                if (msg.what == TTPlayVideoActivity.TYPE_NEARBY){
                    mUGCListViewAdapter.notifyItemChanged(msg.position);
                }else {
                    mUGCListViewAdapter.addComment(msg.videoId);
                }
                break;
            case PlayVideoEvent.VideoMsg.TYPE_ATTENTION_USER:
                if (mUGCListViewAdapter == null) return;
                for (TTVideoInfo ttVideoInfo : mUGCListViewAdapter.getData()) {
                    if (ttVideoInfo.getUserId() == msg.userId){
                        ttVideoInfo.setIsFollow(1);
                    }
                }
                break;
            case PlayVideoEvent.VideoMsg.TYPE_UNATTENTION_USER:
                if (mUGCListViewAdapter == null) return;
                for (TTVideoInfo ttVideoInfo : mUGCListViewAdapter.getData()) {
                    if (ttVideoInfo.getUserId() == msg.userId){
                        ttVideoInfo.setIsFollow(0);
                    }
                }
                break;
        }
    }
}
