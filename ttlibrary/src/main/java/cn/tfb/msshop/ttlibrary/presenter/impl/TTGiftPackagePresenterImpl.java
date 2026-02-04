package cn.tfb.msshop.ttlibrary.presenter.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.GiftPackageInfo;
import cn.tfb.msshop.ttlibrary.net.entity.ListEntity;
import cn.tfb.msshop.ttlibrary.net.listener.IMyResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.view.ITTGifPackageView;

/**
 * @author XiangBill
 * @date 2019-9-21
 * @description 我的信息P 层
 * @params
 */

public class TTGiftPackagePresenterImpl extends MyBasePresenterImpl<ITTGifPackageView> {

    public TTGiftPackagePresenterImpl(ITTGifPackageView view) {
        super(view);
    }

    public void getPackageProduct(int type, boolean isMore, boolean isLoading) {
        updatePageNo(isMore);
        Map params = new HashMap();
        params.put("authorId", TTConfig.getUserId());
        params.put("type", type);
        params.put("pageNo", pageNo);
        params.put("pageSize", pageSize);
        NetWorkRequest.getPackageProduct(getView().getContext(), params, isMore, isLoading, new IMyResponseListener<GiftPackageInfo>() {
            @Override
            public void onSuccess(GiftPackageInfo giftPackageInfo, boolean isMore) {
                PromptHelper.dismissLoadingDialog();
                if (getView() == null) return;
                getView().getPackageProduct(giftPackageInfo, isMore);
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                if (isMore) revertPageNo();
                PromptHelper.dismissLoadingDialog();
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
            }
        });
    }

    public void getShopWinningList(boolean isMore, boolean isLoading){
        updatePageNo(isMore);
        Map params = new HashMap();
        params.put("pageNo", pageNo);
        params.put("pageSize", 10);
        NetWorkRequest.getShopWinningList(getView().getContext(), params, isMore, isLoading, new IMyResponseListener<List<GiftPackageInfo.GiftPackageInfoItem>>() {
            @Override
            public void onSuccess(List<GiftPackageInfo.GiftPackageInfoItem> giftPackageInfos, boolean isMore) {
                PromptHelper.dismissLoadingDialog();
                if (getView() == null) return;
                if (giftPackageInfos == null || giftPackageInfos.size()<1){
                    if (isMore){
                        revertPageNo();
                    }
                }
                getView().getShopWinningList(giftPackageInfos, isMore);
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                PromptHelper.dismissLoadingDialog();
                if (isMore) revertPageNo();
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
                getView().getShopWinningListFail(isMore);
            }
        });

    }


    @Override
    public void onDestroy() {
        super.onDestroy();
    }
}
