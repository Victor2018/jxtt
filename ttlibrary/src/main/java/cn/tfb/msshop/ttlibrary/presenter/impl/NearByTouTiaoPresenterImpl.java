package cn.tfb.msshop.ttlibrary.presenter.impl;

import com.mvp.base.presenter.BasePresenterImpl;
import com.mvp.base.util.DataConversionUtil;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.net.entity.ListEntity;
import cn.tfb.msshop.ttlibrary.net.listener.IMyResponseListener;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.presenter.INearByTouTiaoPresenter;
import cn.tfb.msshop.ttlibrary.view.INearbyTouTiaoView;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;

/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (2018/11/23)
 */
public class NearByTouTiaoPresenterImpl extends MyBasePresenterImpl<INearbyTouTiaoView> implements INearByTouTiaoPresenter {

    public NearByTouTiaoPresenterImpl(INearbyTouTiaoView view) {
        super(view);
        pageSize = 10;
    }

    @Override
    public void getNearbyHeadlineVideoList(boolean isMore) {
        updatePageNo(isMore);
        Map params = new HashMap();
        params.put("pageNo", pageNo);
        params.put("pageSize", pageSize);
        params.put("latitude", getView().getLat());
        params.put("longitude", getView().getLon());
        params.put("userId", DataConversionUtil.valueOfString(TTConfig.getUserId()));
        params.put("issueTime",getView().getFirstVideoTime(isMore));
        NetWorkRequest.getNearbyHeadlineVideoList(getView().getContext(), params, isMore,new IMyResponseListener<ListEntity<TTVideoInfo>>() {
            @Override
            public void onSuccess(ListEntity<TTVideoInfo> ttVideoInfos,boolean isMore) {
                if (getView() == null) return;
                getView().getNearbyHeadlineVideoListSuccess(ttVideoInfos.data,isMore);
            }

            @Override
            public void onFail(String retMsg, String retCode,boolean isMore) {
                if (getView() == null) return;
                if (isMore)
                    revertPageNo();
//                PromptHelper.showToast(getView().getContext(), retMsg);
                getView().getNearbyHeadlineVideoListFail(isMore);
            }
        });
    }

    @Override
    public void onResume() {

    }
}
