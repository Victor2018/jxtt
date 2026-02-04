package cn.tfb.msshop.ttlibrary.presenter.impl;

import java.util.HashMap;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.MyImagesData;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.entity.VideoShareInfoEntity;
import cn.tfb.msshop.ttlibrary.net.entity.ListEntity;
import cn.tfb.msshop.ttlibrary.net.listener.IMyResponseListener;
import cn.tfb.msshop.ttlibrary.net.listener.IdResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.presenter.ITTMapVideoPresenter;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.view.ITTMapVideoView;

public class TTMapVideoPresenterImpl extends MyBasePresenterImpl<ITTMapVideoView> implements ITTMapVideoPresenter {

    public TTMapVideoPresenterImpl(ITTMapVideoView view) {
        super(view);
    }

    @Override
    public void getMapVideoAllList(boolean isMore, boolean isLoading, int type, double longitude, double latitude, String address, int streetId) {
        updatePageNo(isMore);
        Map params = new HashMap();
        params.put("pageNo", pageNo);
        params.put("pageSize", pageSize);
        params.put("userId", TTConfig.getUserId());
        params.put("type", type);
        params.put("longitude", longitude);
        params.put("latitude", latitude);
        //s 可以匹配空格、制表符、换页符等空白字符的其中任意一个
        params.put("address", address.replaceAll(" +", ""));
        params.put("streetId", streetId);
        NetWorkRequest.mapVideoList(getView().getContext(), params, isMore, isLoading, new IMyResponseListener<ListEntity<TTVideoInfo>>() {
            @Override
            public void onSuccess(ListEntity<TTVideoInfo> listEntity, boolean isMore) {
                if (getView() == null) return;
                getView().getMapVideoListSuccess(listEntity, isMore);
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                if (isMore) revertPageNo();
                PromptHelper.dismissLoadingDialog();
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
                getView().getMapVideoListSuccess(null, isMore);
            }
        });
    }

    public void getMapImgAllList(boolean isMore, boolean isLoading, double longitude, double latitude, String address, int streetId) {
        updatePageNo(isMore);
        Map params = new HashMap();
        params.put("userId", TTConfig.getUserId());
        params.put("pageNo", pageNo);
        params.put("pageSize", pageSize);
        params.put("longitude", longitude);
        params.put("latitude", latitude);
        //s 可以匹配空格、制表符、换页符等空白字符的其中任意一个
        params.put("address", address.replaceAll(" +", ""));
        params.put("streetId", streetId);
        NetWorkRequest.mapImgList(getView().getContext(), params, isMore, isLoading, new IMyResponseListener<MyImagesData>() {
            @Override
            public void onSuccess(MyImagesData myImagesData, boolean isMore) {
                if (getView() == null) return;
                getView().getMapImgListSuccess(myImagesData, isMore);
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                if (isMore) revertPageNo();
                PromptHelper.dismissLoadingDialog();
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
                getView().getMapImgListSuccess(null, isMore);
            }
        });
    }

    @Override
    public void shareMapVideoWechat(String address) {
        Map params = new HashMap();
        params.put("address", address);
        params.put("userId", TTConfig.getUserId());
        NetWorkRequest.mapVideoShareWechat(getView().getContext(), params, new IdResponseListener<VideoShareInfoEntity>() {
            @Override
            public void onSuccess(VideoShareInfoEntity videoShareInfoEntity, int position) {
                if (getView() == null) return;
                getView().getMapShareVideoSuccess(videoShareInfoEntity);
            }

            @Override
            public void onFail(String retMsg, String retCode, int position) {
                PromptHelper.dismissLoadingDialog();
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
                getView().getMapShareVideoSuccess(null);
            }
        });
    }

    @Override
    public void shareMapVideoOther(String address) {
        Map params = new HashMap();
        params.put("address", address);
        params.put("userId", TTConfig.getUserId());
        NetWorkRequest.mapVideoShareOther(getView().getContext(), params, new IdResponseListener<VideoShareInfoEntity>() {
            @Override
            public void onSuccess(VideoShareInfoEntity videoShareInfoEntity, int position) {
                if (getView() == null) return;
                getView().getMapShareVideoSuccess(videoShareInfoEntity);
            }

            @Override
            public void onFail(String retMsg, String retCode, int position) {
                PromptHelper.dismissLoadingDialog();
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
                getView().getMapShareVideoSuccess(null);
            }
        });
    }
}
