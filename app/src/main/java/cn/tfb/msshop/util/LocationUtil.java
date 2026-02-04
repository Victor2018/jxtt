package cn.tfb.msshop.util;

import android.content.Context;
import android.location.LocationManager;
import android.util.Log;

import com.amap.api.location.AMapLocation;
import com.amap.api.location.AMapLocationClient;
import com.amap.api.location.AMapLocationClientOption;
import com.amap.api.location.AMapLocationListener;

import java.lang.ref.SoftReference;

import cn.tfb.msshop.app.MallApplication;
import cn.tfb.msshop.constants.Constants;
import cn.tfb.msshop.util.cache.AppDataCache;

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
    private LocationListener locationListener;

    public void setLocationListener(LocationListener locationListener) {
        this.locationListener = locationListener;
    }

    public static synchronized LocationUtil getInstance() {
        Context context = MallApplication.getInstance();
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
        //获取一次定位结果：
        //该方法默认为false。
        mLocationOption.setOnceLocation(true);
        //获取最近3s内精度最高的一次定位结果：
        //设置setOnceLocationLatest(boolean b)接口为true，启动定位时SDK会返回最近3s内精度最高的一次定位结果。如果设置其为true，setOnceLocation(boolean b)接口也会被设置为true，反之不会，默认为false。
        mLocationOption.setOnceLocationLatest(true);
        //设置是否返回地址信息（默认返回地址信息）
        mLocationOption.setNeedAddress(true);
        //设置是否允许模拟位置,默认为true，允许模拟位置
        mLocationOption.setMockEnable(true);
        //给定位客户端对象设置定位参数
        mLocationClient.setLocationOption(mLocationOption);
    }

    public void startLocation() {
        //启动定位
        mLocationClient.startLocation();
    }

    //声明定位回调监听器
    AMapLocationListener mLocationListener = new AMapLocationListener() {
        @Override
        public void onLocationChanged(AMapLocation aMapLocation) {
            Log.i("","aMapLocation(" + aMapLocation.getLatitude() + "," + aMapLocation.getLongitude() + ")");
            Constants.LocationConstants.sLatitude = aMapLocation.getLatitude();
            Constants.LocationConstants.sLongitude = aMapLocation.getLongitude();
            Constants.LocationConstants.sCity = aMapLocation.getCity();
            AppDataCache.getInstance().putString(Constants.LocationConstants.LATITUDE, aMapLocation.getLatitude() + "");
            AppDataCache.getInstance().putString(Constants.LocationConstants.LONGITUDE, aMapLocation.getLongitude() + "");
            AppDataCache.getInstance().putString(Constants.LocationConstants.LOCATION, aMapLocation.getAoiName());
            AppDataCache.getInstance().putString(Constants.LocationConstants.CITY, aMapLocation.getCity());
            if (locationListener != null) {
                locationListener.onLocationSuccess(aMapLocation);
            }
        }
    };

    public interface LocationListener {
        void onLocationSuccess(AMapLocation aMapLocation);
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
