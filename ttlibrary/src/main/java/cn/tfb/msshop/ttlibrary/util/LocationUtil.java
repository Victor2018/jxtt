package cn.tfb.msshop.ttlibrary.util;

import android.content.Context;
import android.location.LocationManager;
import android.util.Log;

import com.amap.api.location.AMapLocation;
import com.amap.api.location.AMapLocationClient;
import com.amap.api.location.AMapLocationClientOption;
import com.amap.api.location.AMapLocationListener;
import com.amap.api.services.core.LatLonPoint;
import com.amap.api.services.geocoder.GeocodeResult;
import com.amap.api.services.geocoder.GeocodeSearch;
import com.amap.api.services.geocoder.RegeocodeQuery;
import com.amap.api.services.geocoder.RegeocodeResult;

import java.lang.ref.SoftReference;
import java.util.ArrayList;
import java.util.List;

import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.TTConstant;
import cn.tfb.msshop.ttlibrary.constants.Constants;
import cn.tfb.msshop.ttlibrary.net.netWork.TTNetWork;

/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (17/7/30)
 */
public class LocationUtil {

    private Context mContext;
    //声明AMapLocationClient类对象
    private AMapLocationClient mLocationClient = null;
    //声明AMapLocationClientOption对象
    private AMapLocationClientOption mLocationOption = null;
    public static SoftReference<LocationUtil> sLocationUtil;

    private List<LocationListener> listeners = new ArrayList<>();

    private AMapLocation aMapLocation; //最后获取的位置信息;

    private long lastLocationTime; //最后获取位置时间

    private boolean hasHistory;
    private GeocodeSearch geocoderSearch;

    public void setLocationListener(LocationListener locationListener) {
        if (!this.listeners.contains(locationListener))
        this.listeners.add(locationListener);
    }

    public void removeLocationListener(LocationListener locationListener){
        this.listeners.remove(locationListener);
    }

    public static synchronized LocationUtil getInstance() {
        Context context = TTConfig.getApplication();
        if (sLocationUtil == null) {
            if (context == null) {
                throw new IllegalArgumentException("context is null!");
            }
            sLocationUtil = new SoftReference<>(new LocationUtil(context));
        }
        return sLocationUtil.get();
    }

    public LocationUtil(Context context) {
        this.mContext = context;
        //初始化定位
        mLocationClient = new AMapLocationClient(context);
        //设置定位回调监听
        mLocationClient.setLocationListener(mLocationListener);
        //初始化AMapLocationClientOption对象
        mLocationOption = new AMapLocationClientOption();
        //设置定位模式为AMapLocationMode.Hight_Accuracy，高精度模式。
        mLocationOption.setLocationMode(AMapLocationClientOption.AMapLocationMode.Hight_Accuracy);
        //设置定位模式为AMapLocationMode.Battery_Saving，低功耗模式。
//        mLocationOption.setLocationMode(AMapLocationClientOption.AMapLocationMode.Battery_Saving);
        mLocationOption.setLocationCacheEnable(true);
        mLocationOption.setHttpTimeOut(60*1000L);
        //获取一次定位结果：
        //该方法默认为false。
        mLocationOption.setOnceLocation(true);
        //获取最近3s内精度最高的一次定位结果：
        //设置setOnceLocationLatest(boolean b)接口为true，启动定位时SDK会返回最近3s内精度最高的一次定位结果。如果设置其为true，setOnceLocation(boolean b)接口也会被设置为true，反之不会，默认为false。
        mLocationOption.setOnceLocationLatest(true);
        //设置是否返回地址信息（默认返回地址信息）
        mLocationOption.setNeedAddress(true);
        //设置是否允许模拟位置,默认为true，允许模拟位置
        mLocationOption.setMockEnable(TTConfig.netType != TTConstant.NetType.RELEASE);
        //给定位客户端对象设置定位参数
        mLocationClient.setLocationOption(mLocationOption);
    }

    public void getLocation(LocationListener locationListener){
        setLocationListener(locationListener);
        if (aMapLocation!=null){
            for (LocationListener listener : listeners) {
                listener.onLocationSuccess(aMapLocation,true);
            }
            if (System.currentTimeMillis()-lastLocationTime>30*60*1000){
                startLocation();
            }
        }else{
            startLocation();
        }
    }

    public void startLocation() {
        if (isOPen(TTConfig.getApplication())) {
            //启动定位
            mLocationClient.startLocation();
        }else{
            Log.e("locationListener","未开启定位服务");
            for (LocationListener listener : listeners) {
                listener.onLocationDisable(aMapLocation!=null);
            }
        }
    }

    public AMapLocation getLocation(){
        return aMapLocation;
    }

    //声明定位回调监听器
    AMapLocationListener mLocationListener = new AMapLocationListener() {
        @Override
        public void onLocationChanged(AMapLocation aMapLocation) {
            if (aMapLocation == null) return;
            Log.e("locationListener",aMapLocation.toString());
            if (aMapLocation.getErrorCode() == 0) {
                LocationUtil.this.aMapLocation = aMapLocation;
                Constants.LocationConstants.sLatitude = aMapLocation.getLatitude();
                Constants.LocationConstants.sLongitude = aMapLocation.getLongitude();
                Constants.LocationConstants.sCity = aMapLocation.getCity();
                TTConfig.saveLocation(aMapLocation);
                lastLocationTime = System.currentTimeMillis();
                for (LocationListener listener : listeners) {
                    listener.onLocationSuccess(aMapLocation, false);
                }
            }else{
                Log.e("locationListener","定位失败："+aMapLocation.getErrorInfo());
            }
        }
    };

    public interface LocationListener {
        void onLocationSuccess(AMapLocation aMapLocation,boolean isHistory);//定位成功
        void onLocationDisable(boolean hasHistory);//未开启定位服务
    }

    public static String getDistance(int distance) {

        if (distance > 1000) {
            return (distance / 1000) + "KM";
        }
        return distance + "M";
    }

    /**
     * 判断GPS是否开启，GPS或者AGPS开启一个就认为是开启的
     *
     * @param
     * @return true 表示开启
     */
    public static final boolean isOPen(final Context context) {
        LocationManager locationManager
                = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
        // 通过GPS卫星定位，定位级别可以精确到街（通过24颗卫星定位，在室外和空旷的地方定位准确、速度快）
        boolean gps = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
        // 通过WLAN或移动网络(3G/2G)确定的位置（也称作AGPS，辅助GPS定位。主要用于在室内或遮盖物（建筑群或茂密的深林等）密集的地方定位）
        boolean network = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER);
        if (gps || network) {
            return true;
        }
        return false;
    }
}
