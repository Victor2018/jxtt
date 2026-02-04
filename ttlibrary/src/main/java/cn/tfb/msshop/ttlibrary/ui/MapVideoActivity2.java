package cn.tfb.msshop.ttlibrary.ui;

import android.app.Activity;
import android.content.Intent;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.support.design.widget.AppBarLayout;
import android.support.v4.app.Fragment;
import android.support.v4.view.ViewPager;
import android.support.v7.widget.Toolbar;
import android.text.TextUtils;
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
import com.mvp.base.activity.BaseActivity;
import com.mvp.base.util.ActivityUtil;
import com.scwang.smartrefresh.layout.SmartRefreshLayout;
import com.scwang.smartrefresh.layout.api.RefreshHeader;
import com.scwang.smartrefresh.layout.listener.SimpleMultiPurposeListener;

import java.util.ArrayList;
import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.adapter.CustomPagerAdapter;
import cn.tfb.msshop.ttlibrary.entity.MyImagesData;
import cn.tfb.msshop.ttlibrary.entity.TTPhotoInfo;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.entity.VideoShareInfoEntity;
import cn.tfb.msshop.ttlibrary.fragment.MapImgFragment;
import cn.tfb.msshop.ttlibrary.fragment.MapVideoFragment;
import cn.tfb.msshop.ttlibrary.net.entity.ListEntity;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTMapVideoPresenterImpl;
import cn.tfb.msshop.ttlibrary.util.StatusBarUtil;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.util.TTVideoRecodeManage;
import cn.tfb.msshop.ttlibrary.util.event.PlayVideoEvent;
import cn.tfb.msshop.ttlibrary.view.ITTMapVideoView;
import cn.tfb.msshop.ttlibrary.widget.AppBarStateChangeListener;
import cn.tfb.msshop.ttlibrary.widget.TopicShareDialog;
import cn.tfb.msshop.ttlibrary.widget.tabIndicator.TabIndicator;
import cn.tfb.msshop.ttlibrary.widget.tabIndicator.impl.CommonNavigator;

/**
 * @author XiangBill
 * @date 2019-4-16
 * @description 地图视频页面
 * @params
 */

public class MapVideoActivity2 extends BaseActivity<TTMapVideoPresenterImpl> implements ITTMapVideoView,
        PlayVideoEvent.OnVideoMsgListener, GeocodeSearch.OnGeocodeSearchListener {

    public static final String VIDEO_INFO = "ttVideoInfo";
    public static final int MAP_RESLUT_CODE = 100;
    private List<Fragment> fragmentList = new ArrayList<>();
    private SmartRefreshLayout smartRefreshLayout;
    private TabIndicator tabIndicator;
    private ViewPager viewPager;
    private CustomPagerAdapter mPagerAdapter;
    private View viewMapVideo;
    private Toolbar toolbar;
    private TextView tvVideoCount;
    private ImageView ivBack;
    private ImageView ivShare;
    private ImageView ivPublish;
    private MapView mapView;
    private AppBarLayout mAppBarLayout;
    private TextView tvTitle;
    private TextView tvAddress;
    private AMap aMap;//地圖view
    private GeocodeSearch geocoderSearch;//用來檢索地址的經緯度
    private TopicShareDialog dialog;
    private TTVideoInfo ttVideoInfo;
    private int selectedPos;

    @Override
    protected TTMapVideoPresenterImpl createPresenter() {
        return new TTMapVideoPresenterImpl(this);
    }

    @Override
    protected int getLayoutId() {
        return R.layout.activity_map_video2;
    }

    public static void start(Activity context, TTVideoInfo ttVideoInfo) {
        Intent starter = new Intent(context, MapVideoActivity2.class);
        starter.putExtra(VIDEO_INFO, ttVideoInfo);
        context.startActivity(starter);
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTranslucentForImageViewInFragment();
        mapView = findViewById(R.id.mapView_mapVideo);
        mapView.onCreate(savedInstanceState);// 此方法必须重写
    }

    private void init() {
        List<CharSequence> tabStringList = new ArrayList<>();
        tabStringList.add("视频(0)");
        tabStringList.add("图文(0)");
        TTVideoActUtils.addTTActivity(this);
        PlayVideoEvent.getInstance().addListener(this);
        ttVideoInfo = (TTVideoInfo) getIntent().getSerializableExtra(VIDEO_INFO);
        if (ttVideoInfo == null) {
            ttVideoInfo = new TTVideoInfo();
        }
        fragmentList.add(MapVideoFragment.newInstance(ttVideoInfo));
        fragmentList.add(MapImgFragment.newInstance(ttVideoInfo));
        mPagerAdapter = new CustomPagerAdapter(getSupportFragmentManager(), fragmentList, tabStringList);
        viewPager.setAdapter(mPagerAdapter);
        viewPager.setOffscreenPageLimit(fragmentList.size());
        tabIndicator.setupWithViewPager(viewPager);
        final String address = ttVideoInfo.getCity() + "" + ttVideoInfo.getTown();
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
        smartRefreshLayout = findViewById(R.id.smartRefreshLayout_mapVideo);
        ivPublish = findViewById(R.id.iv_mapVideo_publish);
        toolbar = findViewById(R.id.toolbar);
        tabIndicator = findViewById(R.id.tab_mapVideo);
        viewPager = findViewById(R.id.viewPager_mapVideo);
        tvVideoCount = findViewById(R.id.tv_mapVideoCount);
        mAppBarLayout = findViewById(R.id.appbar_mapVideo);
        ivShare = findViewById(R.id.iv_mapVideo_share);
        tvTitle = findViewById(R.id.tv_mapVideo_title);
        ivBack = findViewById(R.id.iv_mapVideo_back);
        viewMapVideo = findViewById(R.id.view_mapVideo);
        tvAddress = findViewById(R.id.tv_mapVideo_address);
        init();
    }

    @Override
    protected void initToolBar() {

    }

    @Override
    protected void initData() {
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

    private boolean isGotoMapAct = true;
    private int mOffset = 0;
    private int mScrollY = 0;

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        Log.e("INFO", "smartRefreshLayout-----onActivityResult" + requestCode + "  " + resultCode);
        isGotoMapAct = true;
        super.onActivityResult(requestCode, resultCode, data);
    }

    @Override
    protected void registerListener() {
        barLayoutStatusListener();
        ivBack.setOnClickListener(this);
        ivShare.setOnClickListener(this);
        viewMapVideo.setOnClickListener(this);
        ivPublish.setOnClickListener(this);
        smartRefreshLayout.setOnMultiPurposeListener(new SimpleMultiPurposeListener() {

            @Override
            public void onHeaderMoving(RefreshHeader header, boolean isDragging, float percent, int offset, int headerHeight, int maxDragHeight) {
                mOffset = offset / 2;
                mapView.setTranslationY(mOffset - mScrollY);
                if (!isDragging && isGotoMapAct && offset > 240) {
                    isGotoMapAct = false;
                    String address = ttVideoInfo.getProvince() + ttVideoInfo.getCity() + ttVideoInfo.getCounty() + ttVideoInfo.getTown();
                    MapViewActivity.start(MapVideoActivity2.this, address, ttVideoInfo.getCity(), ttVideoInfo.getTown());
                }
            }
        });
        viewPager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {

            }

            @Override
            public void onPageSelected(int position) {
                selectedPos = position;
                tabChange();
            }

            @Override
            public void onPageScrollStateChanged(int state) {

            }
        });
        tabIndicator.setOnIndicatorChangeListener(new TabIndicator.OnIndicatorChange() {
            @Override
            public void onChange(int position) {
                selectedPos = position;
                tabChange();
            }
        });
    }

    public void tabChange() {
        Fragment fragment = fragmentList.get(selectedPos);
        if (fragment != null) {
            switch (selectedPos) {
                case 0:
                    ivPublish.setImageResource(R.mipmap.tt_icon_publish_video);
                    MapVideoFragment mapVideoFragment = (MapVideoFragment) fragment;
                    if (mapVideoFragment.getMapVideoAdapter() != null && !mapVideoFragment.getMapVideoAdapter().getData().isEmpty()) {
                        ivPublish.setVisibility(View.VISIBLE);
                    } else {
                        setPublishGone();
                    }
                    break;
                case 1:
                    ivPublish.setImageResource(R.mipmap.tt_icon_publish_img);
                    MapImgFragment mapImgFragment = (MapImgFragment) fragment;
                    if (mapImgFragment.getMapImgAdapter() != null && !mapImgFragment.getMapImgAdapter().getData().isEmpty()) {
                        ivPublish.setVisibility(View.VISIBLE);
                    } else {
                        setPublishGone();
                    }
                    break;
            }
        }
    }

    private void barLayoutStatusListener() {
        mAppBarLayout.addOnOffsetChangedListener(new AppBarStateChangeListener() {
            @Override
            public void onStateChanged(AppBarLayout appBarLayout, State state) {
                if (state == State.COLLAPSED) {
                    //折叠状态
                    StatusBarUtil.setTranslucentBar(MapVideoActivity2.this, true, true);
                    ivBack.setImageResource(R.mipmap.ic_back_black);
                    ivShare.setImageResource(R.mipmap.tt_icon_map_share_black);
                    tvTitle.setVisibility(View.VISIBLE);
                } else if (state == State.EXPANDED) {
                    StatusBarUtil.setTranslucentBar(MapVideoActivity2.this, true, false);
                    ivBack.setImageResource(R.mipmap.back_icon_white);
                    ivShare.setImageResource(R.mipmap.tt_icon_map_share_white);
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
            MapViewActivity.start(MapVideoActivity2.this, address, ttVideoInfo.getCity(), ttVideoInfo.getTown());
        } else if (viewId == R.id.iv_mapVideo_share) {
            if (dialog == null) {
                dialog = new TopicShareDialog();
            }
            dialog.show(getSupportFragmentManager(), TopicShareDialog.MAP_VIDEO_LIST, ttVideoInfo.getCity() + " " + ttVideoInfo.getTown(),ttVideoInfo.getStreetId()+"");
        } else if (viewId == R.id.iv_mapVideo_publish) {
            if (!TTConfig.hasLogin()) {
                TTConfig.noUserLoginDo(this);
                return;
            }
            if (selectedPos == 0) {
                TTVideoRecodeManage.getInstance().startRecordVideoPage(this, getSupportFragmentManager());
            } else {
                TTVideoRecodeManage.getInstance().startPublishPhoto(this,true);
            }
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

    public void setViewPagerTitle(String title, int position) {
        if (tabIndicator == null || TextUtils.isEmpty(title)) return;
        if (position > 1 || tabIndicator.getChildCount() == 0) return;
        CommonNavigator commonNavigator = (CommonNavigator) tabIndicator.getChildAt(0);
        TextView mTvVideoTitle = (TextView) commonNavigator.getPagerTitleView(position);
        mTvVideoTitle.setText(title);
    }

    public void setPublishGone() {
        ivPublish.setVisibility(View.GONE);
    }

    @Override
    public void getMapVideoListSuccess(ListEntity<TTVideoInfo> list, boolean isMore) {

    }

    @Override
    public void getMapImgListSuccess(MyImagesData myImagesData, boolean isMore) {

    }

    @Override
    public void getMapShareVideoSuccess(VideoShareInfoEntity videoShareInfoEntity) {
    }

    @Override
    public void onVideoMsgReceive(PlayVideoEvent.VideoMsg msg) {

    }
}



