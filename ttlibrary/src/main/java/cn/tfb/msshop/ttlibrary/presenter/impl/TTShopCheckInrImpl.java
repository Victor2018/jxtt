package cn.tfb.msshop.ttlibrary.presenter.impl;


import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.ShopDetailData;
import cn.tfb.msshop.ttlibrary.entity.TTShopUser;
import cn.tfb.msshop.ttlibrary.net.listener.IMyResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.view.ITTShopCheckInView;

public class TTShopCheckInrImpl extends MyBasePresenterImpl<ITTShopCheckInView> {

    public TTShopCheckInrImpl(ITTShopCheckInView view) {
        super(view);
    }

    @Override
    public void onResume() {

    }

    public void getMyClockHistoryList(boolean isMore) {
        updatePageNo(isMore);
        Map params = new HashMap();
        params.put("pageNo", pageNo);
        params.put("pageSize", pageSize);
        params.put("userId", TTConfig.getUserId());
        NetWorkRequest.getMyClockHistoryList(getView().getContext(), params, isMore, new IMyResponseListener<List<ShopDetailData>>() {

            @Override
            public void onSuccess(List<ShopDetailData> shopDetailData, boolean isMore) {
                if (getView() == null) return;
                getView().getMyClockHistoryList(shopDetailData, isMore, true);
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                if (isMore) revertPageNo();
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
                getView().getMyClockHistoryList(null, isMore, false);
            }
        });
    }

    public void getClockUsersByShopId(boolean isMore, String startTime, String endTime, String shopId) {
        updatePageNo(isMore);
        Map params = new HashMap();
        params.put("userId", TTConfig.getUserId());
        params.put("userName", TTConfig.getUserName());
        params.put("loginToken", TTConfig.getUserLoginToken());
        params.put("shopId", shopId);
        params.put("t1", startTime);
        params.put("t2", endTime);
        params.put("pageNo", pageNo);
        params.put("pageSize", pageSize);
        NetWorkRequest.getClockUsersByShopId(getView().getContext(), params, isMore, new IMyResponseListener<List<TTShopUser>>() {

            @Override
            public void onSuccess(List<TTShopUser> shopUsers, boolean isMore) {
                if (getView() == null) return;
                getView().getClockUsersByShopId(shopUsers, isMore, true);
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                if (isMore) revertPageNo();
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
                getView().getClockUsersByShopId(null, isMore, false);
            }
        });
    }
}
