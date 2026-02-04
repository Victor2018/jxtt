package cn.tfb.msshop.ttlibrary.ui;

import android.app.Activity;
import android.content.Intent;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.support.constraint.ConstraintLayout;
import android.support.design.widget.AppBarLayout;
import android.support.v7.widget.RecyclerView;
import android.support.v7.widget.Toolbar;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.TextView;

import com.amap.api.maps.AMap;
import com.amap.api.maps.CameraUpdate;
import com.amap.api.maps.CameraUpdateFactory;
import com.amap.api.maps.MapView;
import com.amap.api.maps.model.BitmapDescriptorFactory;
import com.amap.api.maps.model.CameraPosition;
import com.amap.api.maps.model.LatLng;
import com.amap.api.maps.model.Marker;
import com.amap.api.maps.model.MarkerOptions;
import com.amap.api.maps.model.MyLocationStyle;
import com.amap.api.services.core.LatLonPoint;
import com.amap.api.services.geocoder.GeocodeAddress;
import com.amap.api.services.geocoder.GeocodeQuery;
import com.amap.api.services.geocoder.GeocodeResult;
import com.amap.api.services.geocoder.GeocodeSearch;
import com.amap.api.services.geocoder.RegeocodeResult;
import com.bumptech.glide.Glide;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.BaseViewHolder;
import com.chad.library.adapter.base.loadmore.LoadMoreView;
import com.mvp.base.activity.BaseActivity;
import com.mvp.base.util.ActivityUtil;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshHeader;
import com.scwang.smartrefresh.layout.listener.SimpleMultiPurposeListener;

import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.entity.MyImagesData;
import cn.tfb.msshop.ttlibrary.entity.TTPhotoInfo;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.entity.VideoShareInfoEntity;
import cn.tfb.msshop.ttlibrary.net.entity.ListEntity;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTMapVideoPresenterImpl;
import cn.tfb.msshop.ttlibrary.ucg.TTPlayVideoActivity;
import cn.tfb.msshop.ttlibrary.util.BrvahUtils;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.RvUtils;
import cn.tfb.msshop.ttlibrary.util.SPUtils;
import cn.tfb.msshop.ttlibrary.util.StatusBarUtil;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.util.WebConfig;
import cn.tfb.msshop.ttlibrary.util.event.PlayVideoEvent;
import cn.tfb.msshop.ttlibrary.view.ITTMapVideoView;
import cn.tfb.msshop.ttlibrary.widget.AppBarStateChangeListener;
import cn.tfb.msshop.ttlibrary.widget.TopicShareDialog;

/**
 * @author XiangBill
 * @date 2019-4-16
 * @description 地图视频页面
 * @params
 */

public class MapVideoActivity extends BaseActivity<TTMapVideoPresenterImpl> implements AdapterView.OnItemClickListener
        , ITTMapVideoView, PlayVideoEvent.OnVideoMsgListener, GeocodeSearch.OnGeocodeSearchListener {

    public static final String VIDEO_INFO = "ttVideoInfo";
    public static final int MAP_RESLUT_CODE = 100;

    private SmartRefreshLayout smartRefreshLayout;
    private View viewMapVideo;
    private RecyclerView recyclerViewVideo;
    private Toolbar toolbar;
    private TextView tvVideoCount;
    private ImageView ivBack;
    private ImageView ivShare;
    private MapView mapView;
    private AppBarLayout mAppBarLayout;
    private TextView tvTitle;
    private TextView tvAddress;
    private ConstraintLayout emptyLayout;
    private MapVideoAdapter mapVideoAdapter;
    private AMap aMap;//地圖view
    private GeocodeSearch geocoderSearch;//用來檢索地址的經緯度
    private TopicShareDialog dialog;
    private TTVideoInfo ttVideoInfo;
    //視頻經緯度
    private boolean isGotoMapAct = true;//是否跳轉到地圖頁面 默認true 跳轉

    @Override
    protected TTMapVideoPresenterImpl createPresenter() {
        return new TTMapVideoPresenterImpl(this);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.activity_map_video;
    }

    public static void start(Activity context, TTVideoInfo ttVideoInfo) {
        Intent starter = new Intent(context, MapVideoActivity.class);
        starter.putExtra(VIDEO_INFO, ttVideoInfo);
        context.startActivity(starter);
    }


//    @Override
//    protected void onNewIntent(Intent intent) {
//        super.onNewIntent(intent);
//        ToastUtils.showShort(this, intent + "===");
//        if (intent != null) {
//            init();
//            initData();
//        }
//    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTranslucentForImageViewInFragment();
        mapView = findViewById(R.id.mapView_mapVideo);
        mapView.onCreate(savedInstanceState);// 此方法必须重写
        toolbar = findViewById(R.id.toolbar);
        tvVideoCount = findViewById(R.id.tv_mapVideoCount);
        smartRefreshLayout = findViewById(R.id.smartRefreshLayout_mapVideo);
        mAppBarLayout = findViewById(R.id.appbar_mapVideo);
        ivShare = findViewById(R.id.iv_mapVideo_share);
        tvTitle = findViewById(R.id.tv_mapVideo_title);
        recyclerViewVideo = findViewById(R.id.recyclerView_mapVideo);
        ivBack = findViewById(R.id.iv_mapVideo_back);
        viewMapVideo = findViewById(R.id.view_mapVideo);
        tvAddress = findViewById(R.id.tv_mapVideo_address);
        emptyLayout = findViewById(R.id.empty_layout);
        init();
    }

    private void init() {
        ttVideoInfo = (TTVideoInfo) getIntent().getSerializableExtra(VIDEO_INFO);
        if (ttVideoInfo == null) {
            ttVideoInfo = new TTVideoInfo();
        }
        mapVideoAdapter = new MapVideoAdapter();
        mapVideoAdapter.setLoadMoreView(new MapVideoLoadMoreView());
        mapVideoAdapter.setEnableLoadMore(true);
        final String address = ttVideoInfo.getCity() + "" + ttVideoInfo.getTown();
        mapVideoAdapter.setOnLoadMoreListener(new BaseQuickAdapter.RequestLoadMoreListener() {
            @Override
            public void onLoadMoreRequested() {
                mBasePresenter.getMapVideoAllList(true, false,1, ttVideoInfo.getLongitude(), ttVideoInfo.getLatitude(), address,ttVideoInfo.getStreetId());
            }
        }, recyclerViewVideo);
        RvUtils.with(this).gridLayout(3).adapter(mapVideoAdapter).into(recyclerViewVideo);
        TTVideoActUtils.addTTActivity(this);
        PlayVideoEvent.getInstance().addListener(this);
        tvAddress.setText(address.replaceAll(" +", ""));
        tvTitle.setText(address.replaceAll(" +", ""));
        geocoderSearch = new GeocodeSearch(this);
        geocoderSearch.setOnGeocodeSearchListener(this);
        GeocodeQuery geocodeQuery = new GeocodeQuery(ttVideoInfo.getProvince() + ttVideoInfo.getCity() + ttVideoInfo.getCounty()
                + ttVideoInfo.getTown(), ttVideoInfo.getCity());
        geocoderSearch.getFromLocationNameAsyn(geocodeQuery);
    }

    private void initMap(double latitude, double longitude) {
        if (aMap == null) {
            aMap = mapView.getMap();
        }
        aMap.setMapType(AMap.MAP_TYPE_NORMAL);// 地图模式
        if ((latitude == 0.0 && longitude == 0.0) || latitude == longitude) {
            MyLocationStyle myLocationStyle = new MyLocationStyle();//初始化定位蓝点样式类myLocationStyle.myLocationType(MyLocationStyle.LOCATION_TYPE_LOCATION_ROTATE);//连续定位、且将视角移动到地图中心点，定位点依照设备方向旋转，并且会跟随设备移动。（1秒1次定位）如果不设置myLocationType，默认也会执行此种模式。
            myLocationStyle.myLocationType(MyLocationStyle.LOCATION_TYPE_LOCATE);//只定位一次。且将视角移动到地图中心点。
            myLocationStyle.myLocationIcon(BitmapDescriptorFactory.fromBitmap(BitmapFactory.decodeResource(getResources(), R.mipmap.icon_map_location)));
            aMap.setMyLocationStyle(myLocationStyle);//设置定位蓝点的Style
            aMap.getUiSettings().setMyLocationButtonEnabled(true);//设置默认定位按钮是否显示，非必需设置。
            aMap.setMyLocationEnabled(true);//   设置为true表示启动显示定位蓝点，false表示隐藏定
        } else {
            LatLng latLng = new LatLng(latitude, longitude);
            CameraUpdate mCameraUpdate = CameraUpdateFactory.newCameraPosition(new CameraPosition(latLng, 12, 30, 0));
            aMap.moveCamera(mCameraUpdate);
            MarkerOptions snippet = new MarkerOptions();
            snippet.position(latLng);
            snippet.title(ttVideoInfo.getCity() + " " + ttVideoInfo.getTown());
            snippet.icon(BitmapDescriptorFactory.fromBitmap(BitmapFactory.decodeResource(getResources(), R.mipmap.icon_map_location)));
            snippet.setFlat(false);
            Marker marker = aMap.addMarker(snippet);
            marker.showInfoWindow();
        }
        aMap.getUiSettings().setZoomControlsEnabled(false);
        aMap.getUiSettings().setAllGesturesEnabled(false);
    }

    @Override
    protected void initView() {

    }

    @Override
    protected void initToolBar() {

    }

    @Override
    protected void initData() {
//        PromptHelper.showLoadingDialog(this, "玩命加载中...", true);
        mBasePresenter.getMapVideoAllList(false, true,1, ttVideoInfo.getLongitude(), ttVideoInfo.getLatitude(), ttVideoInfo.getCity() + " " + ttVideoInfo.getTown(),ttVideoInfo.getStreetId());
    }

    @Override
    protected void onResume() {
        super.onResume();
        mapView.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        mapView.onPause();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        mapView.onDestroy();
        TTVideoActUtils.removeActivity(this);
        PlayVideoEvent.getInstance().removeListener(this);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        mapView.onSaveInstanceState(outState);
    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        Log.e("INFO", "smartRefreshLayout-----onActivityResult" + requestCode + "  " + resultCode);
        isGotoMapAct = true;
        super.onActivityResult(requestCode, resultCode, data);
    }

    private int mOffset = 0;
    private int mScrollY = 0;

    @Override
    protected void registerListener() {
        barLayoutStatusListener();
        ivBack.setOnClickListener(this);
        ivShare.setOnClickListener(this);
        viewMapVideo.setOnClickListener(this);
        mapVideoAdapter.setOnItemClickListener(new BaseQuickAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(BaseQuickAdapter adapter, View view, int position) {
                TTPlayVideoActivity.start(MapVideoActivity.this, TTPlayVideoActivity.TYPE_MAP_VIDEO_LIST,
                        mBasePresenter.getPageNo(), WebConfig.PERSONAL_VIDEO_PAGE_SIZE, mapVideoAdapter.getData(), position);
            }
        });
        smartRefreshLayout.setOnMultiPurposeListener(new SimpleMultiPurposeListener() {
//            @Override
//            public void onRefresh(@NonNull RefreshLayout refreshLayout) {
//                refreshLayout.finishRefresh(1000);
//            }
//
//            @Override
//            public void onLoadMore(@NonNull RefreshLayout refreshLayout) {
//                refreshLayout.finishLoadMore(1000);
//            }

            @Override
            public void onHeaderMoving(RefreshHeader header, boolean isDragging, float percent, int offset, int headerHeight, int maxDragHeight) {
                mOffset = offset / 2;
                mapView.setTranslationY(mOffset - mScrollY);
                if (!isDragging && isGotoMapAct && offset > 240) {
                    isGotoMapAct = false;
                    String address = ttVideoInfo.getProvince() + ttVideoInfo.getCity() + ttVideoInfo.getCounty() + ttVideoInfo.getTown();
                    MapViewActivity.start(MapVideoActivity.this, address, ttVideoInfo.getCity(), ttVideoInfo.getTown());
                }
            }
        });
    }

    private void barLayoutStatusListener() {
        mAppBarLayout.addOnOffsetChangedListener(new AppBarStateChangeListener() {
            @Override
            public void onStateChanged(AppBarLayout appBarLayout, State state) {
                if (state == State.COLLAPSED) {
                    //折叠状态
                    StatusBarUtil.setTranslucentBar(MapVideoActivity.this, true, true);
                    ivBack.setImageResource(R.mipmap.ic_back_black);
                    ivShare.setImageResource(R.mipmap.icon_share_black);
                    tvTitle.setVisibility(View.VISIBLE);
                } else if (state == State.EXPANDED) {
                    StatusBarUtil.setTranslucentBar(MapVideoActivity.this, true, false);
                    ivBack.setImageResource(R.mipmap.back_icon_white);
                    ivShare.setImageResource(R.mipmap.icon_share_white);
                    tvTitle.setVisibility(View.GONE);
                } else if (state == State.IDLE) {
                }
            }
        });
    }


    @Override
    public void onClick(View v) {
        int viewId = v.getId();
        if (viewId == R.id.iv_mapVideo_back) {
            ActivityUtil.stopActivity(this);
        } else if (viewId == R.id.view_mapVideo) {
            String address = ttVideoInfo.getProvince() + ttVideoInfo.getCity() + ttVideoInfo.getCounty() + ttVideoInfo.getTown();
            MapViewActivity.start(MapVideoActivity.this, address, ttVideoInfo.getCity(), ttVideoInfo.getTown());
        } else if (viewId == R.id.iv_mapVideo_share) {
            if (dialog == null) {
                dialog = new TopicShareDialog();
            }
            dialog.show(getSupportFragmentManager(), TopicShareDialog.MAP_VIDEO_LIST, ttVideoInfo.getCity() + " " + ttVideoInfo.getTown(),ttVideoInfo.getStreetId()+"");
        }
    }

    @Override
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {

    }

    @Override
    public void getMapVideoListSuccess(ListEntity<TTVideoInfo> list, boolean isMore) {
        PromptHelper.dismissLoadingDialog();
        smartRefreshLayout.finishRefresh();
        if (list == null || list.data == null) {
            if (!isMore) {
                recyclerViewVideo.setVisibility(View.GONE);
                emptyLayout.setVisibility(View.VISIBLE);
            } else {
                mapVideoAdapter.loadMoreEnd();
            }
        } else {
            if (!isMore){
                recyclerViewVideo.setVisibility(View.VISIBLE);
                emptyLayout.setVisibility(View.GONE);
            }
            tvVideoCount.setText("（" + list.countNum + "）");
            BrvahUtils.setData(mapVideoAdapter, list.data, isMore);
        }
    }

    @Override
    public void getMapImgListSuccess(MyImagesData myImagesData, boolean isMore) {

    }


    @Override
    public void getMapShareVideoSuccess(VideoShareInfoEntity videoShareInfoEntity) {
        PromptHelper.dismissLoadingDialog();
        if (videoShareInfoEntity != null) {

        }
    }

    @Override
    public void onVideoMsgReceive(PlayVideoEvent.VideoMsg msg) {
        if (msg.what == TTPlayVideoActivity.TYPE_MAP_VIDEO_LIST && null != mapVideoAdapter) {
            msg.position = msg.position + mapVideoAdapter.getHeaderLayoutCount();
        }
        switch (msg.type) {
            case PlayVideoEvent.VideoMsg.TYPE_LOAD_MORE:
                if (msg.what != TTPlayVideoActivity.TYPE_MAP_VIDEO_LIST) return;
                if (mapVideoAdapter != null) {
                    if (msg.list != null)
                        mapVideoAdapter.addData(msg.list);
                    if (msg.isNoMore)
                        mapVideoAdapter.loadMoreEnd();
                    if (msg.pageNo != 0 && mBasePresenter != null) {
                        mBasePresenter.pageNo = msg.pageNo;
                    }
                }
                break;
            case PlayVideoEvent.VideoMsg.TYPE_SCROLL_TO:
                if (msg.what != TTPlayVideoActivity.TYPE_MAP_VIDEO_LIST) return;
                if (mapVideoAdapter != null && msg.position > -1) {
                    recyclerViewVideo.scrollToPosition(msg.position);
                }
                break;
            case PlayVideoEvent.VideoMsg.TYPE_SET_LIKE:
                if (mapVideoAdapter == null) return;
                if (msg.what == TTPlayVideoActivity.TYPE_MAP_VIDEO_LIST) {
                    mapVideoAdapter.notifyItemChanged(msg.position);
                } else {
//                    mapVideoAdapter.setLike(msg.videoId);
                }
                break;
            case PlayVideoEvent.VideoMsg.TYPE_VIDEO_UPDATA:
                if (mapVideoAdapter == null) return;
                if (msg.what == TTPlayVideoActivity.TYPE_MAP_VIDEO_LIST) {
                    mapVideoAdapter.notifyItemChanged(msg.position);
                } else {
//                    mapVideoAdapter.updataData(msg.videoId, msg.details);
                }
                break;
            case PlayVideoEvent.VideoMsg.TYPE_ADD_COMMENT:
                if (mapVideoAdapter == null) return;
                if (msg.what == TTPlayVideoActivity.TYPE_MAP_VIDEO_LIST) {
                    mapVideoAdapter.notifyItemChanged(msg.position);
                } else {
//                    videoListAdapter.addComment(msg.videoId);
                }
                break;
        }
    }

    @Override
    public void onRegeocodeSearched(RegeocodeResult regeocodeResult, int i) {
        Log.e("INFO", "onRegeocodeSearched");
    }

    @Override
    public void onGeocodeSearched(GeocodeResult geocodeResult, int i) {
        Log.e("INFO", "onGeocodeSearched");
        List<GeocodeAddress> geocodeAddressList = geocodeResult.getGeocodeAddressList();
        if (geocodeAddressList != null && !geocodeAddressList.isEmpty()) {
            LatLonPoint latLonPoint = geocodeAddressList.get(0).getLatLonPoint();
            initMap(latLonPoint.getLatitude(), latLonPoint.getLongitude());
        } else {
            initMap(0.0, 0.0);
        }
    }
}

class MapVideoLoadMoreView extends LoadMoreView {

    @Override
    public int getLayoutId() {
        return R.layout.view_map_video_load_more;
    }

    @Override
    protected int getLoadingViewId() {
        return R.id.load_more_loading_view;
    }

    @Override
    protected int getLoadFailViewId() {
        return R.id.load_more_load_fail_view;
    }

    @Override
    protected int getLoadEndViewId() {
        return R.id.load_more_load_end_view;
    }
}

/**
 * 地址下的視頻列表
 */
class MapVideoAdapter extends BaseQuickAdapter<TTVideoInfo, BaseViewHolder> {

    MapVideoAdapter() {
        super(R.layout.activity_map_video_item);
    }

    @Override
    protected void convert(BaseViewHolder helper, TTVideoInfo item) {
        helper.setText(R.id.iv_mapVideo_playCount, SPUtils.toNumber(item.getPlayNum()));
        Glide.with(mContext).load(item.getVideoLogo()).placeholder(R.mipmap.img_place_holder).into((ImageView) helper.getView(R.id.iv_mapVideo_img));
        String ranking = item.getRanking();
        ImageView mIvRanking = helper.getView(R.id.iv_ranking);
        if ("1".equals(ranking)) {
            mIvRanking.setVisibility(View.VISIBLE);
        } else {
            mIvRanking.setVisibility(View.GONE);
        }
    }
}
