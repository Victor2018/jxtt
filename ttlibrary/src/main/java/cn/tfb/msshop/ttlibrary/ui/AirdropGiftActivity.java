package cn.tfb.msshop.ttlibrary.ui;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Point;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.support.annotation.NonNull;
import android.support.v4.app.ActivityCompat;
import android.support.v4.content.ContextCompat;
import android.text.InputFilter;
import android.text.Spanned;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewStub;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.alibaba.fastjson.JSON;
import com.amap.api.location.AMapLocation;
import com.amap.api.maps.AMap;
import com.amap.api.maps.AMapUtils;
import com.amap.api.maps.CameraUpdate;
import com.amap.api.maps.CameraUpdateFactory;
import com.amap.api.location.CoordinateConverter;
import com.amap.api.maps.MapView;
import com.amap.api.maps.Projection;
import com.amap.api.maps.UiSettings;
import com.amap.api.maps.model.BitmapDescriptor;
import com.amap.api.maps.model.BitmapDescriptorFactory;
import com.amap.api.maps.model.CameraPosition;
import com.amap.api.maps.model.CircleOptions;
import com.amap.api.maps.model.CustomMapStyleOptions;
import com.amap.api.maps.model.LatLng;
import com.amap.api.maps.model.Marker;
import com.amap.api.maps.model.MarkerOptions;
import com.amap.api.services.core.LatLonPoint;
import com.amap.api.services.geocoder.GeocodeResult;
import com.amap.api.services.geocoder.GeocodeSearch;
import com.amap.api.services.geocoder.RegeocodeAddress;
import com.amap.api.services.geocoder.RegeocodeQuery;
import com.amap.api.services.geocoder.RegeocodeResult;
import com.bumptech.glide.Glide;
import com.mvp.base.activity.ActivityManager;
import com.mvp.base.presenter.BasePresenter;
import com.mvp.base.util.DataConversionUtil;

import java.io.File;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import cn.tfb.msshop.ttlibrary.R;
import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.base.TTBaseActivity;
import cn.tfb.msshop.ttlibrary.constants.BroadcastAction;
import cn.tfb.msshop.ttlibrary.entity.AirdropGiftParm;
import cn.tfb.msshop.ttlibrary.entity.BaseReq;
import cn.tfb.msshop.ttlibrary.entity.DefaultGiftAdInfo;
import cn.tfb.msshop.ttlibrary.entity.DefaultGiftAdInfoParm;
import cn.tfb.msshop.ttlibrary.entity.DefaultGiftAdInfoReq;
import cn.tfb.msshop.ttlibrary.entity.GrantGiftParm;
import cn.tfb.msshop.ttlibrary.entity.UnclaimedGiftInfo;
import cn.tfb.msshop.ttlibrary.presenter.impl.DefaultGiftAdInfoPresenterImpl;
import cn.tfb.msshop.ttlibrary.presenter.impl.GrantGiftPresenterImpl;
import cn.tfb.msshop.ttlibrary.ui.dialog.DateTimePickerDlg;
import cn.tfb.msshop.ttlibrary.util.AMapStyleHelper;
import cn.tfb.msshop.ttlibrary.util.AndroidBug54971Workaround;
import cn.tfb.msshop.ttlibrary.util.ConfigLocal;
import cn.tfb.msshop.ttlibrary.util.Constant;
import cn.tfb.msshop.ttlibrary.util.DateUtil;
import cn.tfb.msshop.ttlibrary.util.GiftAnimManage;
import cn.tfb.msshop.ttlibrary.util.LocationUtil;
import cn.tfb.msshop.ttlibrary.util.LocationUtils;
import cn.tfb.msshop.ttlibrary.util.Loger;
import cn.tfb.msshop.ttlibrary.util.MainHandler;
import cn.tfb.msshop.ttlibrary.util.StatusBarUtil;
import cn.tfb.msshop.ttlibrary.util.TTVideoActUtils;
import cn.tfb.msshop.ttlibrary.util.ToastUtils;
import cn.tfb.msshop.ttlibrary.util.WebConfig;
import cn.tfb.msshop.ttlibrary.util.cos.COSManager;
import cn.tfb.msshop.ttlibrary.util.points.SensorsUtils;
import cn.tfb.msshop.ttlibrary.util.points.entity.PGiftInfo;
import cn.tfb.msshop.ttlibrary.util.points.entity.PSendGiftDataBean;
import cn.tfb.msshop.ttlibrary.util.square.MapUtils;
import cn.tfb.msshop.ttlibrary.view.DefaultGiftAdInfoView;
import cn.tfb.msshop.ttlibrary.view.GrantGiftView;
import cn.tfb.msshop.ttlibrary.widget.CircleBorderImageView;
import cn.tfb.msshop.ttlibrary.widget.LoadingDialog;

import static cn.tfb.msshop.ttlibrary.ui.MyPageSelectPicActivity.SELECT_PIC_KEY;

public class AirdropGiftActivity extends TTBaseActivity<BasePresenter> implements View.OnClickListener,
        AMap.OnMarkerClickListener,AMap.OnMapLoadedListener, AMap.OnCameraChangeListener,
        AMap.OnMapClickListener,AMapStyleHelper.OnSaveStyleDataListener, GrantGiftView<BaseReq>,
        GeocodeSearch.OnGeocodeSearchListener, DefaultGiftAdInfoView<DefaultGiftAdInfoReq> {
    private String TAG = "AirdropGiftActivity";
    private static final int ACCESS_WRITE_EXTERNAL_STORAGE_CODE = 0x302;
    private static final int GIFG_GIVIING_REQUEST_CODE = 99;
    private static final int AD_LOGO_REQUEST_CODE = 66;
    private static final int FALLDOWN_PIC_REQUEST_CODE = 33;
    private static final int ACCESS_FINE_LOCATION_CODE = 0x601;
    private static final String LONGITUDE_KEY = "LONGITUDE_KEY";
    private static final String LATITUDE_KEY = "LATITUDE_KEY";
    private static final String LEVEL_KEY = "LEVEL_KEY";

    private ImageView mIvClose,mIvLocation;
    private MapView mMvSquare;
    private TextView mTvAirdrop;
    private ImageView mIvAirdropGiftNotify;
    private TextView mTvAirdropNow;
    private TextView mTvOrderAirdrop;
    private TextView mTvTime;
    private CircleBorderImageView mCIvAdLogo;
    private ImageView mIvFallDownPic;
    private LinearLayout mLlAdLogo,mLlFallDownPic;
    private EditText mEtAdSlogan;
    private ImageView mIvZoomIn,mIvZoomOut;
    private AMap aMap;
    private AMapStyleHelper mAMapStyleHelper;
    private String stylePath;
    private int scalePerPixel = 5000;//地图比例尺5公里
    private float level = 3.5f; //地图的当前的缩放级别
    private float intentLevel = 0f; //地图的当前的缩放级别
    private AirdropGiftParm mAirdropGiftParm;
    private GeocodeSearch geocoderSearch;

    private GrantGiftPresenterImpl grantGiftPresenter;
    private DefaultGiftAdInfoPresenterImpl defaultGiftAdInfoPresenter;
    private LoadingDialog mLoadingDialog;

    public double longitude = -1.0;
    public double latitude = -1.0;

    private String giftUrl;
    private String giftId;
    private String type;// 0-直接送礼 1-组团抢礼
    private double giftPackMoney;
    private int sendUserId;
    private String giftPic;//礼品主图
    private String giftTitle;//礼品标题
    private int groupNum;//组团人数 == 0 直接赠送，否则是组团抽手气
    private String reciveObject;//0-送给所有用户 1-送给未注册的用户 2-送给指定的用户 3-送给未领取过点购礼品的用户

    private String giftAddr;
    private String giftFullAddr;
    private DefaultGiftAdInfo mDefaultGiftAdInfo;

    private String selectedAdLogoUrl;//从相册选择的图片路径
    private String selectedFallDownPicUrl;//从相册选择的图片路径

    private String selectedTimeString;
    private String selectedTimeDate;

    private PGiftInfo pSendGiftInfo;

    @Override
    protected int getLayoutId() {
        return R.layout.activity_airdrop_gift;
    }

    public static void intentStart(Activity act) {
        if (act == null) return;
        Intent intent = new Intent(act, AirdropGiftActivity.class);
        act.startActivity(intent);
        act.overridePendingTransition(R.anim.push_up_in, R.anim.push_up_out);
    }
    public static void intentStart(Activity act,double longitude,double latitude,float level) {
        Loger.e("AirdropGiftActivity","longitude = " + longitude);
        Loger.e("AirdropGiftActivity","latitude = " + latitude);
        if (act == null) return;
        Intent intent = new Intent(act, AirdropGiftActivity.class);
        intent.putExtra(LONGITUDE_KEY,longitude);
        intent.putExtra(LATITUDE_KEY,latitude);
        intent.putExtra(LEVEL_KEY,level);
        act.startActivity(intent);
        act.overridePendingTransition(R.anim.push_up_in, R.anim.push_up_out);
    }

    public static void intentStart(Context context, String airdropGiftParm) {
        Loger.e("AirdropGiftActivity","airdropGiftParm = " + airdropGiftParm);
        if (context == null) return;
        Intent intent = new Intent(context, AirdropGiftActivity.class);
        intent.putExtra(Constant.AIRDROP_DATA_KEY,airdropGiftParm);
        context.startActivity(intent);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        initialize(savedInstanceState);
        initDatas(getIntent());
    }

    private void initialize (Bundle savedInstanceState) {
        TTVideoActUtils.addTTActivity(this);
        StatusBarUtil.translucentStatusBar(this,true,true);
        //重新计算view留出虚拟按键显示区域
        AndroidBug54971Workaround.assistActivity(findViewById(android.R.id.content));

        mAMapStyleHelper = new AMapStyleHelper(this,this);

        grantGiftPresenter = new GrantGiftPresenterImpl(this);
        defaultGiftAdInfoPresenter = new DefaultGiftAdInfoPresenterImpl(this);

        mLoadingDialog = new LoadingDialog(this);

        mIvClose = findViewById(R.id.iv_close);
        mMvSquare = findViewById(R.id.mv_square);
        mTvAirdrop = findViewById(R.id.tv_airdrop);
        mIvLocation = findViewById(R.id.iv_location);
        mTvOrderAirdrop = findViewById(R.id.tv_order_airdrop);
        mTvTime = findViewById(R.id.tv_time);
        mCIvAdLogo = findViewById(R.id.civ_ad_logo);
        mIvFallDownPic = findViewById(R.id.iv_fall_down_pic);
        mEtAdSlogan = findViewById(R.id.et_ad_slogan);
        mTvAirdropNow = findViewById(R.id.tv_airdrop_now);
        mLlAdLogo = findViewById(R.id.ll_ad_logo);
        mLlFallDownPic = findViewById(R.id.ll_fall_down_pic);
        mIvZoomIn = findViewById(R.id.iv_zoom_in);
        mIvZoomOut = findViewById(R.id.iv_zoom_out);

        mMvSquare.onCreate(savedInstanceState); // 此方法必须重写
        aMap = mMvSquare.getMap();
        aMap.setOnMapClickListener(this);//设置amap点击事件
        aMap.setOnMapLoadedListener(this);// 设置amap加载成功事件监听器
        aMap.setOnMarkerClickListener(this);// 设置点击marker事件监听器
        aMap.setOnCameraChangeListener(this);// 设置自定义InfoWindow样式
        aMap.setMapType(AMap.MAP_TYPE_NORMAL);//默认模式
        UiSettings uiSettings = aMap.getUiSettings();
        uiSettings.setZoomControlsEnabled(false);//隐藏地图缩放控件
        uiSettings.setRotateGesturesEnabled(false);//这个方法设置了地图是否允许通过手势来旋转
        uiSettings.setTiltGesturesEnabled(false);

        geocoderSearch = new GeocodeSearch(this);
        geocoderSearch.setOnGeocodeSearchListener(this);

        mIvClose.setOnClickListener(this);
        mTvAirdrop.setOnClickListener(this);
        mIvLocation.setOnClickListener(this);
        mTvOrderAirdrop.setOnClickListener(this);
//        mTvTime.setOnClickListener(this);
        mTvAirdropNow.setOnClickListener(this);
        mLlAdLogo.setOnClickListener(this);
        mLlFallDownPic.setOnClickListener(this);
        mIvZoomIn.setOnClickListener(this);
        mIvZoomOut.setOnClickListener(this);

        mEtAdSlogan.setFilters(new InputFilter[]{new InputFilter.LengthFilter(16), inputFilter});

        needAirdropGiftNotify();//引导页
        pSendGiftInfo = new PGiftInfo();
    }

    private void initDatas (Intent intent) {
        if (intent == null) return;
        latitude = intent.getDoubleExtra(LATITUDE_KEY,-1.0);
        longitude = intent.getDoubleExtra(LONGITUDE_KEY,-1.0);
        intentLevel = intent.getFloatExtra(LEVEL_KEY,0);

        String airdropGiftJson = getIntent().getStringExtra(Constant.AIRDROP_DATA_KEY);
        mAirdropGiftParm = JSON.parseObject(airdropGiftJson,AirdropGiftParm.class);

        mTvAirdropNow.setVisibility(mAirdropGiftParm == null ? View.VISIBLE : View.INVISIBLE);
        mTvOrderAirdrop.setVisibility(mAirdropGiftParm == null ? View.VISIBLE : View.INVISIBLE);

        sendDefaultGiftAdInfoRequest();

        if (!hasPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
            String[] permission = new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE};
            requestPermission(permission,ACCESS_WRITE_EXTERNAL_STORAGE_CODE);
            return;
        }
        mAMapStyleHelper.sendRequest(Constant.Action.SAVE_STYLE_DATA_REQUEST);

        if (!LocationUtils.isGpsServiceOpen(mActivity)) {
            LocationUtils.openGpsService(mActivity);
            return;
        }

        if (!hasPermission(Manifest.permission.ACCESS_FINE_LOCATION)) {
            String[] permission = new String[]{Manifest.permission.ACCESS_FINE_LOCATION};
            requestPermission(permission,ACCESS_FINE_LOCATION_CODE);
            return;
        }
    }

    private void sendDefaultGiftAdInfoRequest () {
        if (isFinishing()) return;
        if (defaultGiftAdInfoPresenter == null) return;
        DefaultGiftAdInfoParm parm = new DefaultGiftAdInfoParm();
        parm.userId = TTConfig.getUserId();

        defaultGiftAdInfoPresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.DEFAULT_GIFT_AD_INFO_URL),
                WebConfig.getHttpHeaderParm(this), JSON.toJSONString(parm));
    }

    private void showDefaultGiftAdInfo (DefaultGiftAdInfoReq data,String msg) {
        if (data == null) {
            return;
        }
        if (data.result == null) {
            return;
        }
        mDefaultGiftAdInfo = data.result;

        Glide.with(this).load(data.result.adLogoUrl).into(mCIvAdLogo);
        Glide.with(this).load(data.result.fallDownPicUrl).into(mIvFallDownPic);
        mEtAdSlogan.setText(data.result.adSlogan);
        mEtAdSlogan.setSelection(mEtAdSlogan.getText().length());
    }

    protected void needAirdropGiftNotify() {
        String userId = TTConfig.getUserId();
        boolean result = ConfigLocal.needAirdropGiftGuide(this,userId);
        if (result) {
            ViewStub stub = (ViewStub) findViewById(R.id.stub_airdrop_gift_notify);
            if (stub != null) {
                FrameLayout fl = (FrameLayout) stub.inflate();
                mIvAirdropGiftNotify = fl.findViewById(R.id.iv_airdrop_gift_stub);
                mIvAirdropGiftNotify.setImageResource(R.mipmap.img_stub_airdrop_gift);
                FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) mIvAirdropGiftNotify.getLayoutParams();
//                lp.leftMargin = ResUtils.getDimenPixRes(isPlay ? R.dimen.px_36 : R.dimen.px_26);
                mIvAirdropGiftNotify.setLayoutParams(lp);
                initAirdropGiftNotifyListener(fl);
                ConfigLocal.updateAirdropGiftGuide(this,userId, false);
            }
        }
    }

    private void initAirdropGiftNotifyListener(final View view) {
        if (view == null) return;
        view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                view.setVisibility(View.GONE);
            }
        });
    }

    /**
     * 设置地图中心点击缩放比例
     */
    private void setMapCenterLevel () {
        Loger.e(TAG,"setMapCenterLevel()......");
        LatLng centerMarker = new LatLng(36.620622, 104.298443);
        //设置中心点和缩放比例
        if (longitude != -1.0 && latitude != -1.0) {
            centerMarker = new LatLng(latitude,longitude);
            level = intentLevel;
            aMap.moveCamera(CameraUpdateFactory.changeLatLng(centerMarker));
            aMap.moveCamera(CameraUpdateFactory.zoomTo(level));
            return;
        }

        //level = 10.4f;
        level = MapUtils.scale2Zoom(scalePerPixel);

        if (LocationUtils.isGpsServiceOpen(this) && hasPermission(Manifest.permission.ACCESS_FINE_LOCATION)) {
            if (LocationUtils.getInstance(this).getLocation() != null) {
//                centerMarker = new LatLng(LocationUtils.getInstance(this).getLocation().getLatitude(),
//                        LocationUtils.getInstance(this).getLocation().getLongitude());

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
                    aMap.moveCamera(CameraUpdateFactory.changeLatLng(latLng));
                    aMap.moveCamera(CameraUpdateFactory.zoomTo(level));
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
                                
                                aMap.moveCamera(CameraUpdateFactory.changeLatLng(latLng));
                                aMap.moveCamera(CameraUpdateFactory.zoomTo(level));
                            }
                        }

                        @Override
                        public void onLocationDisable(boolean hasHistory) {

                        }
                    });
                }
            }

        }
    }

    private void addCircleMakerInScreenCenter () {
        if (aMap == null) return;
        aMap.clear();

        LatLng latLng = aMap.getCameraPosition().target;
        Point screenPosition = aMap.getProjection().toScreenLocation(latLng);
        View view = LayoutInflater.from(mContext).inflate(R.layout.map_airdrop_cell,null);
//        ImageView mIvAirdropGift = view.findViewById(R.id.iv_airdrop_gift);
//        mIvAirdropGift.setVisibility(circleVisible ? View.VISIBLE : View.GONE);

        MarkerOptions markerOptions = new MarkerOptions();
        BitmapDescriptor bitmapDescriptor = BitmapDescriptorFactory.fromView(view);
        markerOptions.anchor(0.5f, 0.5f)
                .icon(bitmapDescriptor);

        Marker screenMarker = aMap.addMarker(markerOptions);
        //设置Marker在屏幕上,不跟随地图移动
        screenMarker.setPositionByPixels(screenPosition.x,screenPosition.y);
    }

    /**
     * 在屏幕中心添加一个Marker
     */
    private void addMarkerInScreenCenter() {
        LatLng latLng = aMap.getCameraPosition().target;
        Point screenPosition = aMap.getProjection().toScreenLocation(latLng);
        Marker screenMarker = aMap.addMarker(new MarkerOptions()
                .anchor(0.5f,0.5f)
                .icon(BitmapDescriptorFactory.fromResource(R.mipmap.ic_aridrop_loc)));
        //设置Marker在屏幕上,不跟随地图移动
        screenMarker.setPositionByPixels(screenPosition.x,screenPosition.y);
    }

    private void drawCircle () {
        CircleOptions circleOptions = new CircleOptions();
        circleOptions.center(getMapCenterPoint());
        circleOptions.radius(100000);
        circleOptions.strokeWidth(8);
        circleOptions.strokeColor(Color.argb(0, 0, 0, 0));
        circleOptions.fillColor(Color.argb(50, 255, 92, 56));
        aMap.addCircle(circleOptions);
    }

    private void sendGrantGiftRequest () {
        if (grantGiftPresenter == null) return;

        int checkTime = DateUtil.compareDate(selectedTimeDate,DateUtil.getTodayByFormat("yyyyMMddHHmmss"));
        Loger.e(TAG,"checkTime = " + checkTime);
        if (checkTime == -1) {
            ToastUtils.show(this,"时间已过时，请重新选择时间！");
            return;
        }

        GrantGiftParm parm = new GrantGiftParm();
        parm.userId = DataConversionUtil.valueOfString(TTConfig.getUserId());
        parm.radius = String.format("%.2f",(calculatingRadius() / 1000f));
        LatLng latLng = getMapCenterPoint();
        if (latLng != null) {
            parm.latitude = latLng.latitude;
            parm.longitude = latLng.longitude;
        }

        parm.gift_type = "1".equals(type) ? 3 : 1;
        parm.giftUrl = giftUrl;
        parm.gift_ids = giftId;
        parm.gift_total_amt = giftPackMoney;
        parm.gift_address = giftAddr;
        parm.gift_full_address = giftFullAddr;

        parm.groupNum = groupNum;
        parm.recipient_type = reciveObject;
        parm.gift_name = giftTitle;
        parm.gift_pic_url = giftPic;
        parm.effective_time = selectedTimeDate;
        if (mDefaultGiftAdInfo != null) {
            parm.ad_logo_url = mDefaultGiftAdInfo.adLogoUrl;
            parm.fall_down_pic_url = mDefaultGiftAdInfo.fallDownPicUrl;
            parm.ad_slogan = mDefaultGiftAdInfo.adSlogan;
        }

        if (!TextUtils.isEmpty(selectedAdLogoUrl)) {
            parm.ad_logo_url = selectedAdLogoUrl;
        }
        if (!TextUtils.isEmpty(selectedFallDownPicUrl)) {
            parm.fall_down_pic_url = selectedFallDownPicUrl;
        }

        String adSlogan = mEtAdSlogan.getText().toString();
        if (!TextUtils.isEmpty(adSlogan)) {
            parm.ad_slogan = adSlogan;
        }

        //如果是商城调用投放礼包
        if (mAirdropGiftParm != null) {
            parm.gift_type = mAirdropGiftParm.type == 1 ? 3 : 1;
            parm.giftUrl = mAirdropGiftParm.giftUrl;
            parm.gift_ids = mAirdropGiftParm.giftId;
            parm.gift_total_amt = mAirdropGiftParm.giftPackMoney;
            parm.groupNum = mAirdropGiftParm.groupNum;
            parm.recipient_type = mAirdropGiftParm.reciveObject;
            parm.gift_name = mAirdropGiftParm.giftTitle;
            parm.gift_pic_url = mAirdropGiftParm.giftPic;
        }

        grantGiftPresenter.sendRequest(WebConfig.getRequestUrl(WebConfig.GRANT_GIFT_URL),
                WebConfig.getHttpHeaderParm(this), JSON.toJSONString(parm));
        if (mLoadingDialog != null) {
            mLoadingDialog.show();
        }
    }

    private void getAddressByLatlng() {
        //逆地理编码查询条件：逆地理编码查询的地理坐标点、查询范围、坐标类型。
        LatLng latLng = getMapCenterPoint();
        LatLonPoint latLonPoint = new LatLonPoint(latLng.latitude, latLng.longitude);
        RegeocodeQuery query = new RegeocodeQuery(latLonPoint, 500f, GeocodeSearch.AMAP);
        //异步查询
        if (geocoderSearch != null) {
            geocoderSearch.getFromLocationAsyn(query);
        }
    }

    private void showDateTimePickerDlg () {
        DateTimePickerDlg dateTimePickerDlg = new DateTimePickerDlg(this);
        dateTimePickerDlg.setOnDateSelectListener(new DateTimePickerDlg.OnDateSelectListener() {
            @Override
            public void OnDateSelect(String dateTimeText,String date) {
                mTvTime.setText(dateTimeText);
                selectedTimeString = dateTimeText;
                selectedTimeDate = date;
                Drawable drawable = getResources().getDrawable(R.mipmap.ic_airdrop_gift_arrow_time_right);
                drawable.setBounds(0,0,drawable.getMinimumWidth(),drawable.getMinimumHeight());
                mTvTime.setCompoundDrawables(null, null, drawable, null);
            }
        });
        dateTimePickerDlg.show();
    }

    @Override
    public void onClick(View v) {
        super.onClick(v);
        int id = v.getId();
        if (id == R.id.iv_close) {
            finish();
        } else if (id == R.id.tv_airdrop) {
            if (!isInChina(getMapCenterPoint())) {
                ToastUtils.show(this,R.string.airdrop_gift_error);
                return;
            }
            if (!TTConfig.hasLogin()) {
                TTConfig.noUserLoginDo(this);
                return;
            }
            if (!LocationUtils.isGpsServiceOpen(this)) {
                LocationUtils.openGpsService(this);
                return;
            }

            if (!hasPermission(Manifest.permission.ACCESS_FINE_LOCATION)) {
                String[] permissions = {Manifest.permission.ACCESS_FINE_LOCATION};
                ActivityCompat.requestPermissions(this, permissions, ACCESS_FINE_LOCATION_CODE);
                return;
            }
            if (TextUtils.isEmpty(mEtAdSlogan.getText())){
                ToastUtils.show(this,R.string.airdrop_gift_error_slogan_empty);
                return;
            }
            String giftTime = "";
            if (!TextUtils.isEmpty(selectedTimeDate)) {
                giftTime = DateUtil.transDate(selectedTimeDate,"yyyyMMddHHmmss","yyyy-MM-dd HH:mm:ss");
            }
            Loger.e(TAG,"giftTime = " + giftTime);
            if (mAirdropGiftParm != null) {
                getAddressByLatlng();
                return;
            }
            TTConfig.goGiftLibrary(this,2,0,giftTime,GIFG_GIVIING_REQUEST_CODE);
        } else if (id == R.id.iv_location) {
            moveToLocation();
        } else if (id == R.id.tv_airdrop_now) {
            mTvTime.setOnClickListener(null);
            mTvTime.setText("");
            mTvTime.setCompoundDrawables(null, null, null, null);
            mTvOrderAirdrop.setBackground(null);
            mTvAirdropNow.setBackgroundResource(R.drawable.bg_aridrop_gift_text);
        } else if (id == R.id.tv_order_airdrop) {
            if (!TextUtils.isEmpty(selectedTimeString)){
                mTvTime.setText(selectedTimeString);
                Drawable drawable = getResources().getDrawable(R.mipmap.ic_airdrop_gift_arrow_time_right);
                drawable.setBounds(0,0,drawable.getMinimumWidth(),drawable.getMinimumHeight());
                mTvTime.setCompoundDrawables(null, null, drawable, null);
            }
            mTvOrderAirdrop.setBackgroundResource(R.drawable.bg_aridrop_gift_text);
            mTvAirdropNow.setBackground(null);
            mTvTime.setOnClickListener(this);
            showDateTimePickerDlg();
        } else if (id == R.id.tv_time) {
            showDateTimePickerDlg();
        } else if (id == R.id.ll_ad_logo) {
            MyPageSelectPicActivity.intentStart(this,true,AD_LOGO_REQUEST_CODE);
        } else if (id == R.id.ll_fall_down_pic) {
            MyPageSelectPicActivity.intentStartSquareCrop(this,FALLDOWN_PIC_REQUEST_CODE);
        } else if (id == R.id.iv_zoom_in) {
            changeCamera(CameraUpdateFactory.zoomIn(),true);
        } else if (id == R.id.iv_zoom_out) {
            changeCamera(CameraUpdateFactory.zoomOut(),true);
        }
    }

    @Override
    public void OnSaveStyleData() {
        stylePath = Environment.getExternalStoragePublicDirectory("custom_config").getPath() + "/style.data";
        setMapCustomStyle();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

            if (resultCode == RESULT_OK && data != null) {
                if (requestCode == GIFG_GIVIING_REQUEST_CODE) {
                    giftUrl = data.getStringExtra("returnData");
                    giftId = data.getStringExtra("returnGiftIds");
                    type = data.getStringExtra("type");
                    giftPackMoney = data.getDoubleExtra("giftPackMoney",0.0);
                    sendUserId = data.getIntExtra("sendUserId",0);

                    giftPic = data.getStringExtra("giftPic");
                    giftTitle = data.getStringExtra("giftTitle");
                    groupNum = data.getIntExtra("groupNum",0);
                    reciveObject = data.getStringExtra("reciveObject");

                    Log.e(TAG,"giftUrl = " + giftUrl);
                    Log.e(TAG,"giftId = " + giftId);
                    Log.e(TAG,"type = " + type);
                    Log.e(TAG,"giftPackMoney = " + giftPackMoney);
                    Log.e(TAG,"sendUserId = " + sendUserId);
                    Log.e(TAG,"giftPic = " + giftPic);
                    Log.e(TAG,"giftTitle = " + giftTitle);
                    Log.e(TAG,"groupNum = " + groupNum);
                    Log.e(TAG,"reciveObject = " + reciveObject);

                    getAddressByLatlng();
                } else if (requestCode == AD_LOGO_REQUEST_CODE) {
                    List<String> picList = data.getStringArrayListExtra(SELECT_PIC_KEY);
                    if (picList != null && picList.size() > 0) {
                        uploadPic(picList.get(0),true);
                    }
                } else if (requestCode == FALLDOWN_PIC_REQUEST_CODE) {
                    List<String> picList = data.getStringArrayListExtra(SELECT_PIC_KEY);
                    if (picList != null && picList.size() > 0) {
                        uploadPic(picList.get(0),false);
                    }
                }
            }
    }

    @Override
    protected void onResume() {
        super.onResume();
        mMvSquare.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        mMvSquare.onPause();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        TTVideoActUtils.removeActivity(this);
        LocationUtils.getInstance(this).removeLocationUpdatesListener();
        if (aMap!=null) {
            aMap.clear();
        }
        mMvSquare.onDestroy();
        if (mAMapStyleHelper != null) {
            mAMapStyleHelper.onDestroy();
            mAMapStyleHelper = null;
        }
        if (grantGiftPresenter != null) {
            grantGiftPresenter.detachView();
            grantGiftPresenter = null;
        }
        if (defaultGiftAdInfoPresenter != null) {
            defaultGiftAdInfoPresenter.detachView();
            defaultGiftAdInfoPresenter = null;
        }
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

    /**
     * 权限检测
     * @param permission
     * @return
     */
    private boolean hasPermission (String permission) {
        if (TextUtils.isEmpty(permission)) return false;

        boolean hasPermission = true;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(this, permission)
                    != PackageManager.PERMISSION_GRANTED) {
                hasPermission = false;
            }
        }
        return hasPermission;
    }

    private void requestPermission (String[] permissions,int requestCode) {
        ActivityCompat.requestPermissions(this, permissions, requestCode);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == ACCESS_WRITE_EXTERNAL_STORAGE_CODE) {
            if (hasPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
                initDatas(getIntent());
            }
        } else if (requestCode == ACCESS_FINE_LOCATION_CODE) {
            setMapCenterLevel();
        }
    }

    @Override
    public void onCameraChange(CameraPosition cameraPosition) {

    }

    @Override
    public void onCameraChangeFinish(CameraPosition cameraPosition) {
        Log.e(TAG,"onCameraChangeFinish()......cameraPosition.zoom = " + cameraPosition.zoom);
//        float distance = calculatingRadius();
//        Log.e(TAG,"onCameraChangeFinish()......distance = " + distance);
    }

    @Override
    public void onMapLoaded() {
        Log.e(TAG,"onMapLoaded()......");
        setMapCustomStyle ();

        setMapCenterLevel();

        addCircleMakerInScreenCenter();
    }

    /**
     * 获取屏幕四个角的经纬度坐标(同getVisiblePoint方法获取结果一致)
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

        } else  if (type == 1) {//右上角
            x = (int) (mMvSquare.getX() + (right - left));
            y = (int) (mMvSquare.getY());
        } else  if (type == 2) {//左下角
            x = (int) (mMvSquare.getX());
            y = (int) (mMvSquare.getY() + (bottom - top));
        } else  if (type == 3) {//右下角
            x = (int) (mMvSquare.getX() +(right - left));
            y = (int) (mMvSquare.getY() + (bottom - top));
        }

        Projection projection = aMap.getProjection();
        LatLng pt = projection.fromScreenLocation(new Point(x, y));
        Log.e(TAG,type + "-getMapPoint()-latitude = " + pt.latitude);
        Log.e(TAG,type + "-getMapPoint()-longitude = " + pt.longitude);

        return pt;
    }

    /**
     * by moos on 2017/09/05
     * func:获取屏幕中心的经纬度坐标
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
        Log.e(TAG,"getMapCenterPoint()-pt.latitude = " + pt.latitude);
        Log.e(TAG,"getMapCenterPoint()-pt.longitude = " + pt.longitude);
        return pt;
    }

    /**
     * 设置自定义地图样式
     */
    private void setMapCustomStyle () {
        if (TextUtils.isEmpty(stylePath)) {
            Log.e(TAG,"setMapCustomStyle-stylePath = " + stylePath);
            return;
        }
        File file = new File(stylePath);
        if (file.exists()) {
            Log.e(TAG,"setMapCustomStyle-stylePath = " + stylePath);
            if (aMap != null) {
                CustomMapStyleOptions options = new CustomMapStyleOptions();
                options.setEnable(true);
                options.setStyleDataPath(stylePath);
                aMap.setCustomMapStyle(options);
            } else {
                Log.e(TAG,"setMapCustomStyle-aMap == null");
            }
        } else {
            Log.e(TAG,"setMapCustomStyle-style.data not in sdcard");
        }
    }

    @Override
    public void onMapClick(LatLng latLng) {
        if (aMap == null) return;
        if (!isInChina(latLng)) {
            ToastUtils.show(this,R.string.airdrop_gift_error);
            return;
        }
        aMap.animateCamera(CameraUpdateFactory.changeLatLng(latLng));
//        addCircleMakerInScreenCenter();
    }

    /**
     * 计算投放礼品圆形半径
     * @return distance 单位：米
     */
    private float calculatingRadius () {
        float distance = 0.0f;
        if (mMvSquare == null) return distance;
        int top = mMvSquare.getTop();
        int bottom = mMvSquare.getBottom();
        int x = (int) (mMvSquare.getX()) + (int) getResources().getDimension(R.dimen.dp_40);
        int y = (int) (mMvSquare.getY() + (bottom - top) / 2);//屏幕中心点y坐标
        Projection projection = aMap.getProjection();
        LatLng startLatLng = projection.fromScreenLocation(new Point(x, y));
        LatLng endLatLng = getMapCenterPoint();
        distance = AMapUtils.calculateLineDistance(startLatLng,endLatLng);//计算圆半径在地图上的距离

        return distance;
    }

    /**
     * @param latLng
     * @return 返回true代表当前位置在大陆、港澳地区，反之不在。
     */
    private boolean isInChina (LatLng latLng) {
        if (latLng == null) return false;
        CoordinateConverter converter  = new CoordinateConverter(this);
        //返回true代表当前位置在大陆、港澳地区，反之不在。
        boolean isAMapDataAvailable = converter.isAMapDataAvailable(latLng.latitude,latLng.longitude);
        //第一个参数为纬度，第二个为经度，纬度和经度均为高德坐标系。
        Log.e(TAG,"isInChina()-isAMapDataAvailable =" + isAMapDataAvailable);
        return isAMapDataAvailable;
    }

    /**
     * 根据动画按钮状态，调用函数animateCamera或moveCamera来改变可视区域
     */
    private void changeCamera(CameraUpdate update, boolean animated) {
        if (animated) {
            aMap.animateCamera(update, 500, null);
        } else {
            aMap.moveCamera(update);
        }
    }

    @Override
    public void OnGrantGift(BaseReq data, String msg) {
        if (isFinishing()) return;
        if (mLoadingDialog != null) {
            mLoadingDialog.dismiss();
        }
        if (data == null) {
            ToastUtils.show(this,msg);
            return;
        }
        if (pSendGiftInfo!=null) {
            Log.e("埋点","发送礼包埋点");
            pSendGiftInfo.Gift_Id = giftId;
            pSendGiftInfo.Gift_Type = groupNum>0?2:1;
            SensorsUtils.track(new PSendGiftDataBean(pSendGiftInfo));
        }

        UnclaimedGiftInfo info = new UnclaimedGiftInfo();
        info.fromUserId = TTConfig.getUserIdInt();
        info.giftAddress = giftAddr;
        info.plainRunTimes = 1;
        info.giftTotalAmt = giftPackMoney;
        if (TTConfig.userAccount != null) {
            info.logo = TTConfig.userAccount.getUserLog();
            info.nickName = TTConfig.userAccount.getUsername();
        }

        if (mDefaultGiftAdInfo != null) {
            info.logo = mDefaultGiftAdInfo.adLogoUrl;
            info.fallDownPicUrl = mDefaultGiftAdInfo.fallDownPicUrl;
            info.nickName = mDefaultGiftAdInfo.adSlogan;
        }

        if (!TextUtils.isEmpty(selectedAdLogoUrl)) {
            info.logo = selectedAdLogoUrl;
        }
        if (!TextUtils.isEmpty(selectedFallDownPicUrl)) {
            info.fallDownPicUrl = selectedFallDownPicUrl;
        }

        String adSlogan = mEtAdSlogan.getText().toString();
        if (!TextUtils.isEmpty(adSlogan)) {
           info.nickName = adSlogan;
        }

        String time = mTvTime.getText().toString();


        if (!TextUtils.isEmpty(time)) {
            ToastUtils.show(mActivity,"送礼成功，会根据您的投放时间进行投放");
            finish();
            return;
        }
        Bundle bundle = new Bundle();
        bundle.putInt(Constant.INTENT_ACTION_KEY,Constant.Action.AIRDROP_GIFT_SUCCESS);
        bundle.putString(Constant.GIFT_TYPE_KEY,type);
        bundle.putString(Constant.GIFT_ID_KEY,giftId);
        bundle.putString(Constant.GIFT_URL_KEY,giftUrl);
        bundle.putSerializable(Constant.AIRDROP_GIFT_DATA_KEY,info);
//        DataObservable.getInstance().setData(bundle);

        sendGrantGiftSuccessBroadcast(bundle);

        finish();
    }

    /**
     * @param bundle
     * 发送礼包发送成功广播
     */
    private void sendGrantGiftSuccessBroadcast (Bundle bundle) {
        Intent intent = new Intent(BroadcastAction.ACTION_SWITCH_TT_SQUARE);
        intent.putExtras(bundle);
        sendBroadcast(intent);
        try {
            Class mainActivity = Class.forName("cn.tfb.msshop.ui.main.MainActivity");
            ActivityManager.getActivityManager().finishAllActivityExceptOne(mainActivity);
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
            TTVideoActUtils.exitAll();
        }
    }

    @Override
    public boolean onMarkerClick(Marker marker) {
        return false;
    }

    @Override
    public void onRegeocodeSearched(RegeocodeResult regeocodeResult, int i) {
        Log.e(TAG,"onRegeocodeSearched-i = " + i);
        if (i == 1000) {
            if (regeocodeResult != null) {
                RegeocodeAddress regeocodeAddress = regeocodeResult.getRegeocodeAddress();
                Log.e(TAG,"regeocodeAddress.getCountry() = " + regeocodeAddress.getCountry());
                Log.e(TAG,"regeocodeAddress.getProvince() = " + regeocodeAddress.getProvince());
                Log.e(TAG,"regeocodeAddress.getCity() = " + regeocodeAddress.getCity());
                giftAddr = regeocodeAddress.getCity();
                giftFullAddr = regeocodeAddress.getCountry() + regeocodeAddress.getProvince() + regeocodeAddress.getCity();
                if (pSendGiftInfo!=null)
                pSendGiftInfo.setGiftLocation(regeocodeAddress,getMapCenterPoint());
            }
        }
        Log.e(TAG,"giftAddr" + giftAddr);
        if (TextUtils.isEmpty(giftAddr)) {
            giftAddr = "未知区域";
        }
        sendGrantGiftRequest();
    }

    @Override
    public void onGeocodeSearched(GeocodeResult geocodeResult, int i) {
        Log.e(TAG,"onGeocodeSearched-i = " + i);
    }

    private void moveToLocation() {
        if (isFinishing()) return;
        if (aMap == null) return;

        if (!hasPermission(Manifest.permission.ACCESS_FINE_LOCATION)) {
            String[] permission = new String[]{Manifest.permission.ACCESS_FINE_LOCATION};
            requestPermission(permission,ACCESS_FINE_LOCATION_CODE);
            return;
        }

        if (LocationUtils.isGpsServiceOpen(this) && hasPermission(Manifest.permission.ACCESS_FINE_LOCATION)) {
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
                aMap.moveCamera(CameraUpdateFactory.zoomTo(MapUtils.scale2Zoom(scalePerPixel)));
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
                            aMap.moveCamera(CameraUpdateFactory.zoomTo(MapUtils.scale2Zoom(scalePerPixel)));
                        }
                    }

                    @Override
                    public void onLocationDisable(boolean hasHistory) {

                    }
                });
            }
        }
    }

    @Override
    public void OnDefaultGiftAdInfo(DefaultGiftAdInfoReq data, String msg) {
        if (isFinishing()) return;
        showDefaultGiftAdInfo(data,msg);
    }

    /**
     * 上传个人主页背景图片到腾讯COS
     *
     * @param imgPath
     */
    private void uploadPic(final String imgPath, final boolean isAdLogo) {
        Loger.e(TAG, "uploadPic()-imgPath = " + imgPath);
        COSManager.getInstance().upload(COSManager.Type.IMAGE, imgPath, true, new COSManager.COSUploadListener() {

            @Override
            public void onProgress(int progress) {
            }

            @Override
            public void onUploadResult(boolean isSuccess, String msg, final String filePath) {
                Loger.e(TAG, "uploadPic()-onUploadResult-isSuccess = " + isSuccess);
                Loger.e(TAG, "uploadPic()-onUploadResult-msg = " + msg);
                Loger.e(TAG, "uploadPic()-onUploadResult-filePath = " + filePath);
                if (!isSuccess || TextUtils.isEmpty(filePath)) {
                    ToastUtils.show(mContext, msg);
                    return;
                }
                MainHandler.runMainThread(new Runnable() {
                    @Override
                    public void run() {
                        if (isAdLogo) {
                            Loger.e(TAG, "uploadPic()-load-mCIvAdLogo");
                            selectedAdLogoUrl = filePath;
                        } else {
                            Loger.e(TAG, "uploadPic()-load-mIvFallDownPic");
                            selectedFallDownPicUrl = filePath;
                        }
                        Glide.with(mActivity).load(filePath).into(isAdLogo ? mCIvAdLogo : mIvFallDownPic);
                    }
                });

            }
        });
    }

    InputFilter inputFilter = new InputFilter() {
        Pattern emoji = Pattern.compile("[\ud83c\udc00-\ud83c\udfff]|[\ud83d\udc00-\ud83d\udfff]|[\u2600-\u27ff]",
                Pattern.UNICODE_CASE | Pattern.CASE_INSENSITIVE);

        @Override
        public CharSequence filter(CharSequence source, int start, int end, Spanned dest, int dstart, int dend) {
            Matcher emojiMatcher = emoji.matcher(source);
            if (emojiMatcher.find()) {
                ToastUtils.show(mActivity,"不支持输入表情");
                return "";
            }
            return null;
        }
    };

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        initDatas(intent);
    }
}
