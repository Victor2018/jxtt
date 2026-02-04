package cn.tfb.msshop.ttlibrary.presenter.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.MusicEntity;
import cn.tfb.msshop.ttlibrary.entity.MusicRootEntity;
import cn.tfb.msshop.ttlibrary.entity.MusicRootPageEntity;
import cn.tfb.msshop.ttlibrary.net.listener.IMyResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.presenter.IBGMNewPresenter;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.view.IBGMNewListView;

public class BGMNewPresenterImpl extends MyBasePresenterImpl<IBGMNewListView> implements IBGMNewPresenter {

    private int pageSize;

    public BGMNewPresenterImpl(IBGMNewListView view, int pageSize) {
        super(view);
        this.pageSize = pageSize;
    }

    public BGMNewPresenterImpl(IBGMNewListView view) {
        super(view);
    }

    @Override
    public void onResume() {

    }

    @Override
    public void getBgmRecommendList(boolean isMore) {
        updatePageNo(isMore);
        Map params = new HashMap();
        params.put("userId", TTConfig.getUserId());
        params.put("pageNo", pageNo);
        params.put("pageSize", pageSize);
        NetWorkRequest.getBgmRecommendList(getView().getContext(), params, isMore, new IMyResponseListener<List<MusicEntity>>() {
            @Override
            public void onSuccess(List<MusicEntity> musicEntities, boolean isMore) {
                if (getView() == null) return;
                getView().getMusicListView(musicEntities, isMore);
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                if (isMore) revertPageNo();
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
                getView().getMusicListView(null, isMore);
            }
        });
    }

    @Override
    public void getBgmList() {
        Map params = new HashMap();
        MusicRootPageEntity rec = new MusicRootPageEntity(1, 3);
        MusicRootPageEntity hot = new MusicRootPageEntity(1, 3);
        MusicRootPageEntity other = new MusicRootPageEntity(1, 3, -1);
        params.put("userId", TTConfig.getUserId());
        params.put("rec", rec);
//        params.put("hot", hot);
        params.put("other", other);
        NetWorkRequest.getBgmList(getView().getContext(), params, false, new IMyResponseListener<MusicRootEntity>() {
            @Override
            public void onSuccess(MusicRootEntity musicRootEntity, boolean isMore) {
                if (getView() == null) return;
                getView().getBgmRootListView(musicRootEntity);
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
                getView().getBgmRootListView(null);
            }
        });
    }

    @Override
    public void getBgmTabList(int listSts, boolean isMore, boolean isLoading) {
        updatePageNo(isMore);
        Map params = new HashMap();
        params.put("userId", TTConfig.getUserId());
        params.put("pageNo", pageNo);
        params.put("pageSize", 100);
        params.put("listSts", listSts);
        NetWorkRequest.getBgmTabList(getView().getContext(), params, isMore, isLoading, new IMyResponseListener<List<MusicEntity>>() {
            @Override
            public void onSuccess(List<MusicEntity> musicEntities, boolean isMore) {
                if (getView() == null) return;
                getView().getMusicListView(musicEntities, isMore);
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
                getView().getMusicListView(null, isMore);
            }
        });
    }

    @Override
    public void getSearchBgmList(String name, boolean isMore) {
        updatePageNo(isMore);
        Map params = new HashMap();
        params.put("userId", TTConfig.getUserId());
        params.put("pageNo", pageNo);
        params.put("pageSize", pageSize);
        params.put("name", name);
        NetWorkRequest.getBgmSearchList(getView().getContext(), params, isMore, new IMyResponseListener<List<MusicEntity>>() {
            @Override
            public void onSuccess(List<MusicEntity> musicEntities, boolean isMore) {
                if (getView() == null) return;
                getView().getMusicReulstListView(musicEntities, isMore);
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
                getView().getMusicReulstListView(null, isMore);
            }
        });
    }

    public void getSearchFavorites(int collectId, int musicId, final String opType, final int position, final int searchType) {
        Map params = new HashMap();
        params.put("userId", TTConfig.getUserId());
        if (collectId != 0) {
            params.put("collectId", collectId);
        }
        params.put("musicId", musicId);
        params.put("opType", opType);
        NetWorkRequest.getSearchFavorites(getView().getContext(), params, false, new IMyResponseListener<MusicEntity>() {
            @Override
            public void onSuccess(MusicEntity musicEntity, boolean isMore) {
                if (getView() == null) return;
                getView().getMusicFavorites(musicEntity, position, opType,searchType);
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
                getView().getMusicFavorites(null, position, opType,searchType);
            }
        });
    }

}
