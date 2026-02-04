package cn.tfb.msshop.ttlibrary.presenter.impl;

import android.text.TextUtils;

import com.mvp.base.presenter.BasePresenterImpl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.entity.MusicEntity;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.presenter.ISelectBgMusicPresenter;
import cn.tfb.msshop.ttlibrary.view.ISelectBgMusicView;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;

/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (2018/12/5)
 */
public class SelectBgMusicPresenterImpl extends BasePresenterImpl<ISelectBgMusicView> implements ISelectBgMusicPresenter {

    public SelectBgMusicPresenterImpl(ISelectBgMusicView view) {
        super(view);
    }

    @Override
    public void getMusicList(String name) {
        Map params = new HashMap();
        if (!TextUtils.isEmpty(name))
            params.put("name", name);
        params.put("pageNo", getView().getPage());
        params.put("pageSize", 30);
//        NetWorkRequest.getMusicList(getView().getContext(), params, new IResponseListener<List<MusicEntity>>() {
//            @Override
//            public void onSuccess(List<MusicEntity> entities) {
//                if (getView() == null) return;
//                getView().getMusicListSuccess(entities);
//            }
//
//            @Override
//            public void onFail(String retMsg, String retCode) {
//                if (getView() == null) return;
//                PromptHelper.showToast(getView().getContext(), retMsg);
//                getView().getMusicListFail();
//            }
//        });
    }

    @Override
    public void onResume() {

    }
}
