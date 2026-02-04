package cn.tfb.msshop.ttlibrary.presenter.impl;

import com.mvp.base.presenter.BasePresenterImpl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.ProductInfo;
import cn.tfb.msshop.ttlibrary.entity.ServiceInfo;
import cn.tfb.msshop.ttlibrary.net.entity.ListEntity;
import cn.tfb.msshop.ttlibrary.net.listener.IMyResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.view.ITTAddProductView;

/**
 * @author AJY
 * @date 2019/10/18
 * @description
 */
public class TTAddProductPresenterImpl extends MyBasePresenterImpl<ITTAddProductView> {

    public TTAddProductPresenterImpl(ITTAddProductView view) {
        super(view);
    }


    public void getHotList(boolean isMore) {
        updatePageNo(isMore);
        Map map = new HashMap();
        map.put("userId", TTConfig.getUserId());
        map.put("pageNo", pageNo);
        map.put("pageSize", pageSize);
        NetWorkRequest.getProductHotList(getView().getContext(), map, isMore, new IMyResponseListener<ListEntity<ProductInfo>>() {
            @Override
            public void onSuccess(ListEntity<ProductInfo> productInfoListEntity, boolean isMore) {
                if (getView() != null)
                    getView().getProductListSuccess(productInfoListEntity.data, isMore);
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
                getView().getProductListFail(retMsg, isMore);
            }
        });
    }

    public void getCollectList(boolean isMore) {
        updatePageNo(isMore);
        Map map = new HashMap();
        map.put("userId", TTConfig.getUserId());
        map.put("authorName", TTConfig.getUserName());
        map.put("loginToken", TTConfig.getUserLoginToken());
        map.put("pageNo", pageNo);
        map.put("pageSize", pageSize);
        NetWorkRequest.getProductCollectList(getView().getContext(), map, isMore, new IMyResponseListener<List<ProductInfo>>() {
            @Override
            public void onSuccess(List<ProductInfo> productInfoListEntity, boolean isMore) {
                if (getView() != null)
                    getView().getProductListSuccess(productInfoListEntity, isMore);
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
                getView().getProductListFail(retMsg, isMore);
            }
        });
    }


    public void getServiceList(boolean isMore) {
        updatePageNo(isMore);
        Map map = new HashMap();
        map.put("userId", TTConfig.getUserId());
        map.put("type", 1);
        map.put("pageNo", pageNo);
        map.put("pageSize", pageSize);
        NetWorkRequest.getProductServiceist(getView().getContext(), map, isMore, new IMyResponseListener<ListEntity<ServiceInfo>>() {

            @Override
            public void onSuccess(ListEntity<ServiceInfo> serviceInfoListEntity, boolean isMore) {
                if (getView() != null)
                    getView().getServiceListSuccess(serviceInfoListEntity, isMore);
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
                getView().getServiceListFail(retMsg, isMore);
            }
        });
    }
}
