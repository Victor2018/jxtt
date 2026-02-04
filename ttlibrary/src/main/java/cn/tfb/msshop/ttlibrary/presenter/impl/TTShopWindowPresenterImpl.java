package cn.tfb.msshop.ttlibrary.presenter.impl;

import com.mvp.base.presenter.BasePresenterImpl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.TTShopWindowInfo;
import cn.tfb.msshop.ttlibrary.entity.TTShopWindowProductInfo;
import cn.tfb.msshop.ttlibrary.net.entity.ListEntity;
import cn.tfb.msshop.ttlibrary.net.listener.IMyResponseListener;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.view.ITTShopWindowView;

/**
 * @author AJY
 * @date 2019/11/13
 * @description
 */
public class TTShopWindowPresenterImpl extends MyBasePresenterImpl<ITTShopWindowView> {

    public TTShopWindowPresenterImpl(ITTShopWindowView view) {
        super(view);
    }

    @Override
    public void onResume() {

    }

    public void getShopWindowInfo(String userId,boolean isShowDialog){
        Map map = new HashMap();
        map.put("userId",userId);
        NetWorkRequest.getUserShopWindowInfo(getView().getContext(), map, isShowDialog, new IResponseListener<TTShopWindowInfo>() {
            @Override
            public void onSuccess(TTShopWindowInfo ttShopWindowInfo) {
                if (getView() == null) return;
                getView().onShopWindowInfo(ttShopWindowInfo);

            }

            @Override
            public void onFail(String retMsg, String retCode) {
                if (getView() == null) return;
                getView().toast(retMsg);
                getView().onShopWindowInfoFail();
            }
        });
    }


    public void getShopWindowProductList(String userId,boolean isMore){
        updatePageNo(isMore);
        Map map = new HashMap();
        map.put("userId",userId);
        map.put("type",userId.equals(TTConfig.getUserId())?1:2);
//        map.put("userId","3092544");
//        map.put("type",2);
        map.put("pageNo",pageNo);
        map.put("pageSize",pageSize);

        NetWorkRequest.getUserShopWindowProductList(getView().getContext(), map, isMore,new IMyResponseListener<ListEntity<TTShopWindowProductInfo>>() {
            @Override
            public void onSuccess(ListEntity<TTShopWindowProductInfo> entity, boolean isMore) {
                if (entity == null || entity.data == null || entity.data.size()<1){
                    revertPageNo();
                }
                if (getView() == null) return;
                getView().onProductList(entity,isMore);
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                revertPageNo();
                if (getView() == null) return;
                getView().onProductListFail(isMore);
            }
        });
    }

    public void modifyShopWindowName(String name){
        Map map = new HashMap();
        map.put("userId",TTConfig.getUserId());
        map.put("windowNickName",name);
        NetWorkRequest.modifyShopWindowName(getView().getContext(), map, new IResponseListener() {
            @Override
            public void onSuccess(Object object) {
                if (getView() == null) return;
                getView().onModifyName();
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                if (getView() == null) return;
                getView().toast(retMsg);
                getView().onModifyNameFail();
            }
        });
    }

    public void delProduct(String ids){
        Map map = new HashMap();
        map.put("userId",TTConfig.getUserId());
        map.put("ids",ids);
        NetWorkRequest.shopWindowDelProduct(getView().getContext(), map, new IResponseListener() {
            @Override
            public void onSuccess(Object object) {
                if (getView()==null) return;
                getView().onDelProduct();
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                if (getView()==null) return;
                getView().toast(retMsg);
            }
        });
    }

    public void addProduct(final TTShopWindowProductInfo info){
        Map map = new HashMap();
        map.put("userId",TTConfig.getUserId());
        map.put("mproId",info.mproId);
        map.put("relResId",info.relResId);
        map.put("relResTyp",info.relResTyp);
        NetWorkRequest.shopWindowAddProduct(getView().getContext(), map, new IResponseListener<Integer>() {
            @Override
            public void onSuccess(Integer integer) {
                info.id = integer;
                if (getView()==null) return;
                getView().onAddProduct(info);
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                if (getView()==null) return;
                getView().toast(retMsg);
            }
        });
    }
}
