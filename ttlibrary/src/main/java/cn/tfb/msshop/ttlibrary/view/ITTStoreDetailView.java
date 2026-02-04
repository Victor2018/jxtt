package cn.tfb.msshop.ttlibrary.view;

import android.content.Context;

import java.util.List;

import cn.tfb.msshop.ttlibrary.entity.ShopDetailData;
import cn.tfb.msshop.ttlibrary.entity.TTTownDynamicInfo;

public interface ITTStoreDetailView {
    Context getContext();
    void onStoreDetail(ShopDetailData data);
    void onStoreDetailFail();
    void onDynamicList(List<TTTownDynamicInfo> list, boolean isMore);
    void onDynamicFail(boolean isMore);
}
