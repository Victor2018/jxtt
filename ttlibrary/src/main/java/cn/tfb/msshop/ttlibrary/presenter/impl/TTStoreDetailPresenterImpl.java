package cn.tfb.msshop.ttlibrary.presenter.impl;

import android.Manifest;
import android.location.Location;

import com.alibaba.fastjson.JSON;
import com.amap.api.location.AMapLocation;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.ShopDetailData;
import cn.tfb.msshop.ttlibrary.entity.TTShopUser;
import cn.tfb.msshop.ttlibrary.entity.TTTownDynamicInfo;
import cn.tfb.msshop.ttlibrary.net.listener.IMyResponseListener;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.util.LocationUtil;
import cn.tfb.msshop.ttlibrary.util.PermissionConstants;
import cn.tfb.msshop.ttlibrary.util.PermissionUtils;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.WebConfig;
import cn.tfb.msshop.ttlibrary.view.ITTStoreDetailView;

public class TTStoreDetailPresenterImpl {

    public int pageSize = 20;
    public int pageNo = 1;


    private ITTStoreDetailView view;

    public TTStoreDetailPresenterImpl(ITTStoreDetailView view){
        this.view = view;
    }

    public void getStoreDetail(String shopId,int shopType){
        final Map map = new HashMap();
        map.put("shopId",shopId);
        map.put("dataType",shopType);
        if (TTConfig.hasLogin()) {
            map.put("userId",TTConfig.getUserId());
            map.put("loginToken",TTConfig.getUserLoginToken());
        }
        Location l = LocationUtil.getInstance().getLocation();
        if (l == null){
            if (PermissionUtils.isGranted(Manifest.permission.ACCESS_FINE_LOCATION)){
                LocationUtil.getInstance().getLocation(new LocationUtil.LocationListener() {
                    @Override
                    public void onLocationSuccess(AMapLocation aMapLocation, boolean isHistory) {
                        if (aMapLocation != null) {
                            map.put("longitude",aMapLocation.getLongitude());
                            map.put("latitude",aMapLocation.getLatitude());
                        }
                        sendGetStoreDetailHttp(map);
                    }

                    @Override
                    public void onLocationDisable(boolean hasHistory) {
                        sendGetStoreDetailHttp(map);
                    }
                });
            }
        }else{
            map.put("longitude",l.getLongitude());
            map.put("latitude",l.getLatitude());
            sendGetStoreDetailHttp(map);
        }
    }


    private void sendGetStoreDetailHttp(Map map){
        if (view.getContext() == null) return;
        NetWorkRequest.getStoreDetail(view.getContext(), map, new IResponseListener<ShopDetailData>() {
            @Override
            public void onSuccess(ShopDetailData data) {
                if (data!=null && view!=null){
                    view.onStoreDetail(data);
                }
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                if (view == null) return;
                PromptHelper.showToast(view.getContext(),retMsg);
                view.onStoreDetailFail();
            }
        });
    }

    public void getCircleDynamicList(int userId,boolean isMore){
        if (view == null) return;
        updatePageNo(isMore);
        Map params = new HashMap();
        params.put("userId",userId);
        params.put("townId",0);
        params.put("pageSize",pageSize);
        params.put("pageNo",pageNo);
        params.put("type",1);
        NetWorkRequest.getHomeTownDynamicList(view.getContext(), params, isMore, new IMyResponseListener<List<TTTownDynamicInfo>>() {
            @Override
            public void onSuccess(List<TTTownDynamicInfo> list, boolean isMore) {
                if (list == null || list.size() == 0) revertPageNo();
                if (view == null) return;
                view.onDynamicList(list,isMore);
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                revertPageNo();
                if (view == null) return;
                PromptHelper.showToast(view.getContext(),retMsg);
                view.onDynamicFail(isMore);
            }
        });
    }

    public void  updatePageNo(boolean isMore){
        if (!isMore) pageNo=1;
        else pageNo ++;
    }

    public void revertPageNo(){
        if (pageNo>1)
            pageNo--;
    }


    public int getPageSize() {
        return pageSize;
    }

    public int getPageNo() {
        return pageNo;
    }

    public void destory() {
        view = null;
    }

}
