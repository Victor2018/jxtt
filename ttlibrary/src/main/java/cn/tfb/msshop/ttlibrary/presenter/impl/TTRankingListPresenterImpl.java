package cn.tfb.msshop.ttlibrary.presenter.impl;


import java.util.HashMap;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.RankingInfo;
import cn.tfb.msshop.ttlibrary.net.listener.IMyResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.presenter.ITTRankingListPresenter;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.view.ITTRankingListView;

public class TTRankingListPresenterImpl extends MyBasePresenterImpl<ITTRankingListView> implements ITTRankingListPresenter {

    public TTRankingListPresenterImpl(ITTRankingListView view) {
        super(view);
    }

    @Override
    public void onResume() {

    }

    @Override
    public void getDataList(boolean isMore) {
        updatePageNo(isMore);
        Map params = new HashMap();
        params.put("pageNo", pageNo);
        params.put("pageSize", pageSize);
        params.put("userId", TTConfig.getUserId());
        NetWorkRequest.rankingList(getView().getContext(), params, isMore, new IMyResponseListener<RankingInfo>() {

            @Override
            public void onSuccess(RankingInfo rankingInfo, boolean isMore) {
                if (getView() == null) return;
                getView().setDataListView(rankingInfo, isMore,true);
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
                getView().setDataListView(null, isMore, false);
            }
        });
    }

    public void getMyDataList(boolean isMore) {
        updatePageNo(isMore);
        Map params = new HashMap();
        params.put("pageNo", pageNo);
        params.put("pageSize", pageSize);
        params.put("userId", TTConfig.getUserId());
        NetWorkRequest.rankingListMy(getView().getContext(), params, isMore, new IMyResponseListener<RankingInfo>() {

            @Override
            public void onSuccess(RankingInfo rankingInfo, boolean isMore) {
                if (getView() == null) return;
                getView().setMyDataListView(rankingInfo, isMore,true);
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                if (isMore) revertPageNo();
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
                getView().setMyDataListView(null, isMore, false);
            }
        });
    }
}
