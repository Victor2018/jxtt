package cn.tfb.msshop.ttlibrary.view;

import com.mvp.base.ui.BaseView;

import java.util.List;

import cn.tfb.msshop.ttlibrary.entity.RankingInfo;
import cn.tfb.msshop.ttlibrary.entity.ShopDetailData;
import cn.tfb.msshop.ttlibrary.entity.TTShopUser;

public interface ITTShopCheckInView extends BaseView {

    void getMyClockHistoryList(List<ShopDetailData> shopDetailData, boolean isMore, boolean isLoadSuccess);

    void getClockUsersByShopId(List<TTShopUser> shopUsers, boolean isMore, boolean isLoadSuccess);
}
