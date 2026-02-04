package cn.tfb.msshop.ttlibrary.presenter.impl;

import java.util.HashMap;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.VideoLibInfo;
import cn.tfb.msshop.ttlibrary.entity.VideoLibListInfo;
import cn.tfb.msshop.ttlibrary.net.listener.IMyResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.presenter.ITTVideoLibPresenter;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.view.ITTVideoLibView;

public class TTVideoLibPresenterImpl extends MyBasePresenterImpl<ITTVideoLibView> implements ITTVideoLibPresenter {

    public TTVideoLibPresenterImpl(ITTVideoLibView view) {
        super(view);
    }

    @Override
    public void postVideoDeleteWatermark(String url) {
        Map params = new HashMap();
        params.put("url", url);
        NetWorkRequest.postVideoDeleteWatermark(getView().getContext(), params, new IMyResponseListener<VideoLibInfo>() {

            @Override
            public void onSuccess(VideoLibInfo videoLibInfo, boolean isMore) {
                PromptHelper.dismissLoadingDialog();
                if (getView() == null) return;
                getView().videoWatermarkSuccess(videoLibInfo.getVideo_url());
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                PromptHelper.dismissLoadingDialog();
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
                getView().videoWatermarkSuccess(null);
            }
        });
    }

    @Override
    public void postVideoLibList(boolean isMore) {
        Map params = new HashMap();
        params.put("pageNo", pageNo);
        params.put("pageSize", 60);
        params.put("userId", TTConfig.getUserId());
        NetWorkRequest.postVideoLibList(getView().getContext(), params, new IMyResponseListener<VideoLibListInfo>() {

            @Override
            public void onSuccess(VideoLibListInfo videoLibInfo, boolean isMore) {
                PromptHelper.dismissLoadingDialog();
                if (getView() == null) return;
                getView().videoLibListSuccess(videoLibInfo, isMore);
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                PromptHelper.dismissLoadingDialog();
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
                getView().videoLibListSuccess(null, isMore);
            }
        });
    }

    @Override
    public void postVideoLibTabList(int tagsId, boolean isMore) {
        Map params = new HashMap();
        params.put("pageNo", pageNo);
        params.put("pageSize", 60);
        params.put("tagsId", tagsId);
        params.put("userId", TTConfig.getUserId());
        NetWorkRequest.postVideoLibTabList(getView().getContext(), params, isMore, new IMyResponseListener<VideoLibListInfo>() {

            @Override
            public void onSuccess(VideoLibListInfo videoLibInfo, boolean isMore) {
                PromptHelper.dismissLoadingDialog();
                if (getView() == null) return;
                getView().videoLibTabListSuccess(videoLibInfo, isMore);
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                PromptHelper.dismissLoadingDialog();
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
                getView().videoLibTabListSuccess(null, isMore);
            }
        });
    }
}
