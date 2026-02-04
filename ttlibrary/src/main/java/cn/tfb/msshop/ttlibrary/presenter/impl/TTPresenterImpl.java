package cn.tfb.msshop.ttlibrary.presenter.impl;

import com.mvp.base.presenter.BasePresenterImpl;

import java.util.HashMap;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.presenter.ITTPresneter;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.view.ITTView;

public class TTPresenterImpl extends BasePresenterImpl<ITTView> implements ITTPresneter {



    public TTPresenterImpl(ITTView view) {
        super(view);
    }

    @Override
    public void onResume() {

    }

    @Override
    public void addVideo(String videoURL, String coverURL) {

    }

//    @Override
//    public void addVideo(final String videoURL, final String coverURL) {
//        Map params = new HashMap();
//        params.put("userId", TTConfig.getUserId());
//        params.put("longitude", getView().getParam().longitude);
//        params.put("latitude", getView().getParam().latitude);
//        params.put("videologo", coverURL);
//        params.put("videourl", videoURL);
//        params.put("videoexplain", getView().getParam().fileName);
//        params.put("address", getView().getParam().address);
//        NetWorkRequest.videoPublish(getView().getContext(), params, new IResponseListener() {
//
//            @Override
//            public void onSuccess(Object entity) {
//                if (getView() == null) return;
//                getView().videoPublishSuccess(videoURL, coverURL);
//            }
//
//            @Override
//            public void onFail(String retMsg, String retCode) {
//                if (getView() == null) return;
//                PromptHelper.showToast(getView().getContext(), retMsg);
//                getView().videoPublishFail();
//            }
//        });
//    }
}
