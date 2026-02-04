package cn.tfb.msshop.ttlibrary.presenter.impl;

import com.mvp.base.presenter.BasePresenterImpl;
import com.mvp.base.util.DataConversionUtil;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.presenter.ITTSearchResultPresenter;
import cn.tfb.msshop.ttlibrary.view.ITTSearchResultView;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;

/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (2018/11/28)
 */
public class TTSearchResultPresenterImpl extends BasePresenterImpl<ITTSearchResultView> implements ITTSearchResultPresenter {

    public TTSearchResultPresenterImpl(ITTSearchResultView view) {
        super(view);
    }

    @Override
    public void getSearchList() {
        Map params = new HashMap();
        params.put("videoExplain", getView().getSearchKey());
        params.put("pageNo", getView().getPage());
        params.put("pageSize", 10);
        params.put("userId", DataConversionUtil.valueOfString(TTConfig.getUserId()));
//        NetWorkRequest.getSearchList(getView().getContext(), params, new IResponseListener<List<TTVideoInfo>>() {
//            @Override
//            public void onSuccess(List<TTVideoInfo> list) {
//                if (getView() == null) return;
//                getView().getSearchListSuccess(list);
//            }
//
//            @Override
//            public void onFail(String retMsg, String retCode) {
//                if (getView() == null) return;
//                getView().getSearchListFail();
//            }
//        });
    }

    @Override
    public void onResume() {

    }
}
