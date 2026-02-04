package cn.tfb.msshop.ttlibrary.presenter.impl;

import com.mvp.base.presenter.BasePresenterImpl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.TTShopLabelInfo;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.view.ITTShopLabelSetView;

/**
 * @author AJY
 * @date 2019/10/21
 * @description
 */
public class TTShopLabelSetPresenterImpl extends BasePresenterImpl<ITTShopLabelSetView> {
    public TTShopLabelSetPresenterImpl(ITTShopLabelSetView view) {
        super(view);
    }

    @Override
    public void onResume() {

    }

    public void getLabelList(){
        Map map = new HashMap();
        map.put("shopId",TTConfig.userAccount.getOffLineshopId());
        NetWorkRequest.getShopLabelList(getView().getContext(), map, new IResponseListener<List<TTShopLabelInfo>>() {
            @Override
            public void onSuccess(List<TTShopLabelInfo> ttShopLabelInfos) {
                if (getView()==null) return;
                getView().getShopLabelListSuccess(ttShopLabelInfos);
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                if (getView()==null) return;
                PromptHelper.showToast(getView().getContext(),retMsg);
                getView().getShopLabelListFail();
            }
        });
    }

    public void saveLabel(String labelIds){
        Map map = new HashMap();
        map.put("shopId",TTConfig.userAccount.getOffLineshopId());
        map.put("labelIds",labelIds);
        NetWorkRequest.saveShopLabel(getView().getContext(), map, new IResponseListener() {
            @Override
            public void onSuccess(Object object) {
                if (getView()==null) return;
                getView().saveShopLabelSuccess();
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                if (getView()==null) return;
                getView().toast(retMsg);
            }
        });
    }
}
