package cn.tfb.msshop.ttlibrary.view;

import com.mvp.base.ui.BaseView;

import java.util.List;

import cn.tfb.msshop.ttlibrary.entity.GiftPackageInfo;
import cn.tfb.msshop.ttlibrary.entity.VideoGoodsInfo;

public interface ITTGifPackageView extends BaseView {

    void getPackageProduct(GiftPackageInfo giftPackageInfos, boolean isMore);

    void getShopWinningList(List<GiftPackageInfo.GiftPackageInfoItem> giftPackageInfos, boolean isMore);

    void getShopWinningListFail(boolean isMore);
}
