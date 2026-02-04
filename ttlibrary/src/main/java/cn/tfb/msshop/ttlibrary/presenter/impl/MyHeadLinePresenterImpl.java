package cn.tfb.msshop.ttlibrary.presenter.impl;

import android.text.TextUtils;

import com.mvp.base.util.DataConversionUtil;

import java.util.HashMap;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.AddressInfo;
import cn.tfb.msshop.ttlibrary.entity.MineVideoEntity;
import cn.tfb.msshop.ttlibrary.entity.TTUserAccount;
import cn.tfb.msshop.ttlibrary.net.listener.IMyResponseListener;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.presenter.IMyHeadLinePersenter;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.view.IMyHeadLineView;

public class MyHeadLinePresenterImpl extends MyBasePresenterImpl<IMyHeadLineView> implements IMyHeadLinePersenter {
    int pageSize = 10;

    public MyHeadLinePresenterImpl(IMyHeadLineView view) {
        super(view);
    }

    @Override
    public void getHomeAddress() {
        NetWorkRequest.getHomeAddress(getView().getContext(),false, new IResponseListener<AddressInfo>() {
            @Override
            public void onSuccess(AddressInfo entity) {
                if (getView() == null) {
                    return;
                }
                getView().getHomeAddressSuccess(entity);
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                if (getView() == null) {
                    return;
                }
                getView().getHomeAddressFailed(retMsg);
            }
        });
    }

    @Override
    public void getMyVideo(boolean isMore,boolean showDialog) {
        updatePageNo(isMore);
        Map params = new HashMap();
        params.put("pageNo", pageNo);
        params.put("pageSize", pageSize);
        params.put("userId", DataConversionUtil.valueOfString(TTConfig.getUserId()));
        NetWorkRequest.getMySearchList(getView().getContext(), params,showDialog,isMore, new IMyResponseListener<MineVideoEntity>() {
            @Override
            public void onSuccess(MineVideoEntity entity,boolean isMore) {
                if (getView() == null) return;
                getView().getMyVideoSuccess(entity,isMore);
            }

            @Override
            public void onFail(String retMsg, String retCode,boolean isMore) {
                if (getView() == null) return;
                if (isMore)
                    revertPageNo();
                PromptHelper.showToast(getView().getContext(), retMsg);
                getView().getMyVideoFail(isMore);
            }
        });
    }

    @Override
    public void delVideo(final int videoId) {
        Map map = new HashMap();
        map.put("videoId", videoId);
        NetWorkRequest.videoDelete(getView().getContext(), map, new MyDelResponseListener(videoId) {

            @Override
            void onSuccess(Object o, int id) {
                if (getView() == null) return;
                getView().delVideoSuccess(id);
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
            }
        });
    }

    public void getMyStatus(){
        Map params = new HashMap();
        params.put("userId",TTConfig.getUserId());
        if (TTConfig.getUserHomeTown().townId != 0) {
            params.put("townId", TTConfig.getUserHomeTown().townId);
        }
        if (TTConfig.getUserHomeTown().areaId != 0) {
            params.put("areaId", TTConfig.getUserHomeTown().areaId);
        }
        if (TTConfig.getUserHomeTown().cityId != 0) {
            params.put("cityId",TTConfig.getUserHomeTown().cityId);
        }
        if (TTConfig.getUserHomeTown().provinceId !=0){
            params.put("provinceId",TTConfig.getUserHomeTown().provinceId);
        }
        NetWorkRequest.getHasStation(getView().getContext(), params, new IResponseListener() {
            @Override
            public void onSuccess(Object o) {
                if (getView() == null) return;
                if (!TextUtils.isEmpty(o.toString()))
                    getView().getHasStation(o.toString());
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(),retMsg);
            }
        });
    }

    @Override
    public void checkBlacklist() {
        Map params = new HashMap();
        params.put("userId", TTConfig.getUserId());
        params.put("mbphn",TTConfig.getUserName());
        NetWorkRequest.checkBlacklist(getView().getContext(), params, false, new IResponseListener<TTUserAccount>() {

            @Override
            public void onSuccess(TTUserAccount entity) {
                if (getView() == null) return;
                getView().checkBlacklistSuccess(entity);
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
            }
        });
    }

    @Override
    public void onResume() {

    }

    abstract class MyDelResponseListener<T> implements IResponseListener<T>{
        private int id;

        public MyDelResponseListener(int id){
            this.id = id;
        }

        @Override
        public void onSuccess(T t) {
            onSuccess(t,id);
        }

        abstract void onSuccess(T t,int id);

    }
}
