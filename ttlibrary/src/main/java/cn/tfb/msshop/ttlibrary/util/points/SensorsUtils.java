package cn.tfb.msshop.ttlibrary.util.points;

import android.util.Log;

import com.sensorsdata.analytics.android.sdk.SensorsDataAPI;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.UUID;

import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.util.LocationUtil;
import cn.tfb.msshop.ttlibrary.util.SharePreferenceManager;
import cn.tfb.msshop.ttlibrary.util.points.entity.BaseSensorsDataBean;

/**
 * @author AJY
 * @date 2019/7/24
 * @description
 */
public class SensorsUtils {
    /**
     * 视频曝光埋点
     */
    public static void videoExposureData(int[] videoIds){

        try {
            JSONObject properties = new JSONObject();
            properties.put("userId",TTConfig.getUserId());
            properties.put("uuid",SharePreferenceManager.getInstance().getUUID());
            if (LocationUtil.getInstance().getLocation() != null) {
                properties.put("latitude", LocationUtil.getInstance().getLocation().getLatitude());
                properties.put("longitude", LocationUtil.getInstance().getLocation().getLongitude());
                properties.put("city", LocationUtil.getInstance().getLocation().getCity());
            }
            JSONArray array = new JSONArray();
            for (int videoId : videoIds) {
                array.put(videoId);
            }
            properties.put("videoId",array);
            SensorsDataAPI.sharedInstance().track("videoExposure", properties);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    public static <T extends BaseSensorsDataBean> void track(T bean){
        try{
            bean.Action_Time = String.valueOf(System.currentTimeMillis());
            String jsonString = GsonUtils.gson().toJson(bean);

            JSONObject json = new JSONObject(jsonString);

            if (bean.Detail_Info == null){
                json.put("Detail_Info","");
            }else{
                json.put("Detail_Info",GsonUtils.gson().toJson(bean.Detail_Info));
            }
            SensorsDataAPI.sharedInstance().track(bean.action, json);
        }catch (Exception e){

        }
    }

}
