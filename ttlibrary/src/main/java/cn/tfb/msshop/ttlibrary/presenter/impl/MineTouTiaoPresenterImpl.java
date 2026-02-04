package cn.tfb.msshop.ttlibrary.presenter.impl;

import com.mvp.base.presenter.BasePresenterImpl;
import com.mvp.base.util.DataConversionUtil;

import java.util.HashMap;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.MineVideoEntity;
import cn.tfb.msshop.ttlibrary.presenter.IMineTouTiaoPresenter;
import cn.tfb.msshop.ttlibrary.view.IMineTouTiaoView;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;

/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (2018/11/23)
 */
public class MineTouTiaoPresenterImpl extends BasePresenterImpl<IMineTouTiaoView> implements IMineTouTiaoPresenter {

    public MineTouTiaoPresenterImpl(IMineTouTiaoView view) {
        super(view);
    }

    @Override
    public void getMySearchList() {
        Map params = new HashMap();
        params.put("pageNo", getView().getPage());
        params.put("pageSize", 10);
        params.put("userId", DataConversionUtil.valueOfString(TTConfig.getUserId()));
//        NetWorkRequest.getMySearchList(getView().getContext(), params, new IResponseListener<MineVideoEntity>() {
//            @Override
//            public void onSuccess(MineVideoEntity entity) {
//                if (getView() == null) return;
//                getView().getMySearchListSuccess(entity);
//            }
//
//            @Override
//            public void onFail(String retMsg, String retCode) {
//                if (getView() == null) return;
////                PromptHelper.showToast(getView().getContext(), retMsg);
//                getView().getMySearchListListFail();
//            }
//        });
    }

    @Override
    public void videoDelete(int videoId) {
        Map map = new HashMap();
        map.put("videoId", videoId);
        NetWorkRequest.videoDelete(getView().getContext(), map, new IResponseListener() {
            @Override
            public void onSuccess(Object o) {
                if (getView() == null) return;
                getView().videoDeleteSuccess();
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
            }
        });
    }

    @Override
    public void onResume() {

    }
}
