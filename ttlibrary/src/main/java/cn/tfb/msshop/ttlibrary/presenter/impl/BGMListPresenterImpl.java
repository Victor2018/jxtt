package cn.tfb.msshop.ttlibrary.presenter.impl;

import android.text.TextUtils;

import com.mvp.base.presenter.BasePresenterImpl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.entity.MusicEntity;
import cn.tfb.msshop.ttlibrary.net.listener.IMyResponseListener;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.presenter.IBGMListPresenter;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.view.IBGMListView;

public class BGMListPresenterImpl extends MyBasePresenterImpl<IBGMListView> implements IBGMListPresenter {

    private int pageSize = 30;

    public BGMListPresenterImpl(IBGMListView view) {
        super(view);
    }

    @Override
    public void onResume() {

    }

    @Override
    public void getBgmList(String name,boolean isMore) {
        updatePageNo(isMore);
        Map params = new HashMap();
        if (!TextUtils.isEmpty(name))
            params.put("name", name);
        params.put("pageNo", pageNo);
        params.put("pageSize", pageSize);
        NetWorkRequest.getMusicList(getView().getContext(), params,isMore,new IMyResponseListener<List<MusicEntity>>() {
            @Override
            public void onSuccess(List<MusicEntity> musicEntities, boolean isMore) {
                if (getView() == null) return;
                getView().getMusicListSuccess(musicEntities,isMore);
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
                getView().getMusicListFail(isMore);
            }
        });
    }
}
