package cn.tfb.msshop.ttlibrary.ui;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Point;
import android.location.Location;
import android.location.LocationManager;
import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;
import android.util.Log;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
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

import java.util.List;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.presenter.impl.TTMapVideoPresenterImpl;


/**
 * @author XiangBill
 * @date 2019-4-16
 * @description 地图页面
 * @params
 */

public class MapViewActivity extends BaseActivity<TTMapVideoPresenterImpl> implements View.OnClickListener, AMap.OnMyLocationChangeListener,
        GeocodeSearch.OnGeocodeSearchListener {

    private ImageView ivBack;
    private LinearLayout llClose;
    private LinearLayout llTouchClose;
    private TextView tvClose;
    private TextView tvAddress;
    private GestureDetector mGestureDetector;
    private MapView mapView;
    private AMap aMap;
    private GeocodeSearch geocoderSearch;//用來檢索地址的經緯度
    private String address;
    private String city;
    private String town;
    public static final String ADDRESS = "address";
    public static final String CITY = "city";
    public static final String TOWN = "town";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mapView = findViewById(R.id.mapView_map);
        mapView.onCreate(savedInstanceState);// 此方法必须重写
        address = getIntent().getStringExtra(ADDRESS);
        city = getIntent().getStringExtra(CITY);
        town = getIntent().getStringExtra(TOWN);
        tvClose = findViewById(R.id.tv_mapViewClose);
        tvAddress = findViewById(R.id.tv_mapView_address);
        llTouchClose = findViewById(R.id.ll_mapView_TouchClose);
        ivBack = findViewById(R.id.iv_mapView);
        llClose = findViewById(R.id.ll_mapView_close);
        tvAddress.setText(city + " " + town);
        geocoderSearch = new GeocodeSearch(this);
        geocoderSearch.setOnGeocodeSearchListener(this);
        GeocodeQuery geocodeQuery = new GeocodeQuery(address, city);
        geocoderSearch.getFromLocationNameAsyn(geocodeQuery);
        registerListener();
    }

    @Override
    protected TTMapVideoPresenterImpl createPresenter() {
        return null;
    }

    public static void start(Activity context, String address, String city, String town) {
        Intent starter = new Intent(context, MapViewActivity.class);
        starter.putExtra(ADDRESS, address);
        starter.putExtra(CITY, city);
        starter.putExtra(TOWN, town);
        context.startActivityForResult(starter, MapVideoActivity.MAP_RESLUT_CODE);
        context.overridePendingTransition(R.anim.anim_top_in, 0);
    }

    private void initMap(double latitude, double longitude) {
        if (aMap == null) {
            aMap = mapView.getMap();
        }
//        aMap.setMapType(AMap.MAP_TYPE_NORMAL);// 地图模式
        if ((latitude == 0.0 && longitude == 0.0) || latitude == longitude) {
            MyLocationStyle myLocationStyle = new MyLocationStyle();//初始化定位蓝点样式类myLocationStyle.myLocationType(MyLocationStyle.LOCATION_TYPE_LOCATION_ROTATE);//连续定位、且将视角移动到地图中心点，定位点依照设备方向旋转，并且会跟随设备移动。（1秒1次定位）如果不设置myLocationType，默认也会执行此种模式。
            myLocationStyle.myLocationType(MyLocationStyle.LOCATION_TYPE_LOCATE);//只定位一次。且将视角移动到地图中心点。
            myLocationStyle.myLocationIcon(BitmapDescriptorFactory.fromBitmap(BitmapFactory.decodeResource(getResources(), R.mipmap.icon_map_location)));
            aMap.setMyLocationStyle(myLocationStyle);//设置定位蓝点的Style
            aMap.getUiSettings().setMyLocationButtonEnabled(true);//设置默认定位按钮是否显示，非必需设置。
            aMap.setMyLocationEnabled(true);//   设置为true表示启动显示定位蓝点，false表示隐藏定
            aMap.setOnMyLocationChangeListener(this);
//            myLocationStyle.anchor(0.0f,1.0f);
        } else {
            LatLng latLng = new LatLng(latitude, longitude);
            CameraUpdate mCameraUpdate = CameraUpdateFactory.newCameraPosition(new CameraPosition(latLng, 12, 30, 0));
            aMap.moveCamera(mCameraUpdate);
            MarkerOptions snippet = new MarkerOptions();
            snippet.position(latLng);
            snippet.title(city + " " + town);
            snippet.icon(BitmapDescriptorFactory.fromBitmap(BitmapFactory.decodeResource(getResources(), R.mipmap.icon_map_location)));
            snippet.setFlat(false);
            Marker marker = aMap.addMarker(snippet);
            marker.showInfoWindow();
        }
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
    }

    @Override
    protected int getLayoutId() {
        return R.layout.activity_map_view;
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
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        mapView.onSaveInstanceState(outState);
    }

    private boolean tvIsTouch;

    @Override
    protected void registerListener() {
        ivBack.setOnClickListener(this);
        tvClose.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                tvIsTouch = true;
                return false;
            }
        });
        llTouchClose.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if (tvIsTouch) {
                    finishAct();
                } else {
                    mGestureDetector.onTouchEvent(event);
                }
                return true;
            }
        });
        mGestureDetector = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
//                if (Math.abs(velocityY) < 100) {
//                    // System.out.println("手指移动的太慢了");
//                    return true;
//                }
                // 手势向下 down
//                if ((e2.getRawY() - e1.getRawY()) > 200) {
//                    return true;
//                }
                // 手势向上 up
                if ((e1.getRawY() - e2.getRawY()) > 100) {
                    finishAct();
                    return true;
                }
                return super.onFling(e1, e2, velocityX, velocityY);
            }
        });
    }

    @Override
    public void onClick(View v) {
        int viewId = v.getId();
        if (viewId == R.id.iv_mapView) {
            finishAct();
        } else if (viewId == R.id.tv_mapViewClose) {
            finishAct();
        }
    }

    public void finishAct() {
        finish();
        overridePendingTransition(0, R.anim.anim_top_out);
    }

    @Override
    public void onMyLocationChange(Location location) {
//        if (null != location.getExtras()) {
//            tvAddress.setText((String) location.getExtras().get("desc"));
//        }
    }

    @Override
    public void onRegeocodeSearched(RegeocodeResult regeocodeResult, int i) {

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
