package cn.tfb.msshop.ttlibrary.presenter.impl;

import com.mvp.base.presenter.BasePresenterImpl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.ScorerInfo;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.net.listener.IdResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.net.netWork.TTNetWork;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.view.ITTScorerView;

public class TTScorerPresenterImpl extends BasePresenterImpl<ITTScorerView> {

    public TTScorerPresenterImpl(ITTScorerView view) {
        super(view);
    }

    @Override
    public void onResume() {

    }


    public void getScorerList(boolean isRefresh){
        Map params = new HashMap();
        params.put("userId",TTConfig.getUserId());
        NetWorkRequest.getStationList(getView().getContext(), params, !isRefresh,new IResponseListener<List<ScorerInfo>>() {

            @Override
            public void onSuccess(List<ScorerInfo> list) {
                if (getView() == null) return;
                getView().getRegistrarListSuccess(list);
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(),retMsg);
                getView().getRegistrarListError();
            }
        });
    }

    public void delRegistrar(int id){
        Map params = new HashMap();
        params.put("id",id);
        NetWorkRequest.delRegistrar(getView().getContext(), params,id, new IdResponseListener() {
            @Override
            public void onSuccess(Object o, int position) {
                //删除成功
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(),"删除成功");
                getView().delRegistrarSuccess(position);
            }

            @Override
            public void onFail(String retMsg, String retCode, int position) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(),retMsg);
            }
        });
    }
}
