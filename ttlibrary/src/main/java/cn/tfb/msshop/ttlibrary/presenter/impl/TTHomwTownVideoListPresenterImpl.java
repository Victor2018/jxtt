package cn.tfb.msshop.ttlibrary.presenter.impl;

import com.mvp.base.presenter.BasePresenterImpl;

import java.util.HashMap;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.net.entity.ListEntity;
import cn.tfb.msshop.ttlibrary.net.listener.IMyResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.presenter.ITTHomeTownListPresenter;
import cn.tfb.msshop.ttlibrary.view.ITTHomeTownVideoListView;

/**
 * @author AJY
 * @date 2019/3/22
 * @description
 */
public class TTHomwTownVideoListPresenterImpl extends MyBasePresenterImpl<ITTHomeTownVideoListView> implements ITTHomeTownListPresenter {

    int type;

    public TTHomwTownVideoListPresenterImpl(ITTHomeTownVideoListView view, int type) {
        super(view);
        this.type = type;
        pageSize = 10;
    }

    @Override
    public void onResume() {

    }

    public void getHomeTownList(boolean isMore,String time){
        updatePageNo(isMore);
        Map params = new HashMap();
        params.put("pageNo", pageNo);
        params.put("pageSize", pageSize);
        params.put("userId", TTConfig.getUserId());
        params.put("issueTime",time);
        params.put("type",type);

//        NetWorkRequest.getHeadlineVideoList(getView().getContext(), params, isMore, new IMyResponseListener<ListEntity<TTVideoInfo>>() {
//            @Override
//            public void onSuccess(ListEntity<TTVideoInfo> listEntity, boolean isMore) {
//                if (getView() == null) return;
//                getView().getHomeTownVideoListSuccess(listEntity.data,isMore);
//            }
//
//            @Override
//            public void onFail(String retMsg, String retCode, boolean isMore) {
//                if (isMore) revertPageNo();
//                if (getView() == null) return;
//                if (!"1003".equals(retCode)) {
////                    ToastUtils.show(retMsg);
//                }
//                getView().getHomeTownVideoListFail(retCode,isMore);
//            }
//        });
    }

}
