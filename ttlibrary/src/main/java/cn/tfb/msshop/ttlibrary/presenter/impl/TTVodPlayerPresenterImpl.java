package cn.tfb.msshop.ttlibrary.presenter.impl;

import com.mvp.base.presenter.BasePresenterImpl;

import java.util.HashMap;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.VideoShareInfoEntity;
import cn.tfb.msshop.ttlibrary.presenter.ITTVodPlayerPresenter;
import cn.tfb.msshop.ttlibrary.view.ITTVodPlayerView;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;

/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (2018/11/26)
 */
public class TTVodPlayerPresenterImpl extends BasePresenterImpl<ITTVodPlayerView> implements ITTVodPlayerPresenter {

    public TTVodPlayerPresenterImpl(ITTVodPlayerView view) {
        super(view);
    }

    @Override
    public void addVideoLike(String videoId, String type) {
        Map params = new HashMap();
        params.put("userId", TTConfig.getUserId());
        params.put("videoId", videoId);
        params.put("videoFrom", type);
        NetWorkRequest.addVideoLike(getView().getContext(), params, new IResponseListener() {
            @Override
            public void onSuccess(Object o) {
                if (getView() == null) return;
                getView().addVideoLikeSuccess();
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
            }
        });
    }

    @Override
    public void getVideoShareInfo(String videoId) {
        Map params = new HashMap();
        params.put("videoId", videoId);
        params.put("userId",TTConfig.getUserId());
        NetWorkRequest.getVideoShareInfo(getView().getContext(), params, new IResponseListener<VideoShareInfoEntity>() {
            @Override
            public void onSuccess(VideoShareInfoEntity entity) {
                if (getView() == null) return;
                getView().getVideoShareInfoSuccess(entity);
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
            }
        });
    }

    @Override
    public void videoShareStatistics(String videoId) {
        Map params = new HashMap();
        params.put("videoId", videoId);
        NetWorkRequest.videoShareStatistics(getView().getContext(), params, new IResponseListener() {
            @Override
            public void onSuccess(Object o) {
            }

            @Override
            public void onFail(String retMsg, String retCode) {
            }
        });
    }

    @Override
    public void videoDetailStatistics(String ids) {
        Map params = new HashMap();
        params.put("userId", TTConfig.getUserId());
        params.put("videoId", ids);
        NetWorkRequest.videoDetailStatistics(getView().getContext(), params, new IResponseListener() {
            @Override
            public void onSuccess(Object o) {

            }

            @Override
            public void onFail(String retMsg, String retCode) {
            }
        });
    }

    @Override
    public void onResume() {

    }
}
