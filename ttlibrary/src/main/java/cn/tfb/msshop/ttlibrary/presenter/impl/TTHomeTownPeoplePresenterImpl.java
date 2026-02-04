package cn.tfb.msshop.ttlibrary.presenter.impl;

import com.amap.api.location.AMapLocation;
import com.mvp.base.presenter.BasePresenterImpl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.HometownCircleData;
import cn.tfb.msshop.ttlibrary.entity.TTTownDynamicInfo;
import cn.tfb.msshop.ttlibrary.net.listener.IMyResponseListener;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.util.LocationUtil;
import cn.tfb.msshop.ttlibrary.view.ITTHomeTownPeopleView;

/**
 * @author AJY
 * @date 2019/11/15
 * @description
 */
public class TTHomeTownPeoplePresenterImpl extends MyBasePresenterImpl<ITTHomeTownPeopleView> {
    public TTHomeTownPeoplePresenterImpl(ITTHomeTownPeopleView view) {
        super(view);
    }

    @Override
    public void onResume() {

    }

    public void getCirclePeopleList(){
        Map params = new HashMap();
        params.put("userId",TTConfig.getUserId());
        params.put("type","ALL");
        params.put("loginToken",TTConfig.getUserLoginToken());
        AMapLocation location = LocationUtil.getInstance().getLocation();
        if (location !=null){
            params.put("longitude",location.getLongitude());
            params.put("latitude",location.getLatitude());
        }
        NetWorkRequest.getHomeTownLatelyUserList(getView().getContext(), params, new IResponseListener<HometownCircleData>() {
            @Override
            public void onSuccess(HometownCircleData hometownCircleData) {
                if (getView()==null)return;
                getView().onPeopleList(hometownCircleData);
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                if (getView() == null) return;
                getView().toast(retMsg);
                getView().onPeopleFail();
            }
        });
    }

    public void getCircleDynamicList(boolean isMore){
        updatePageNo(isMore);
        Map params = new HashMap();
        params.put("userId",TTConfig.getUserId());
        params.put("townId",TTConfig.getUserHomeTown().townId);
        params.put("pageSize",pageSize);
        params.put("pageNo",pageNo);
        params.put("type",0);
        NetWorkRequest.getHomeTownDynamicList(getView().getContext(), params, isMore, new IMyResponseListener<List<TTTownDynamicInfo>>() {
            @Override
            public void onSuccess(List<TTTownDynamicInfo> list, boolean isMore) {
                if (list == null || list.size() == 0) revertPageNo();
                if (getView() == null) return;
                getView().onDynamicList(list,isMore);
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                revertPageNo();
                if (getView() == null) return;
                getView().toast(retMsg);
                getView().onDynamicFail(isMore);
            }
        });
    }


}
