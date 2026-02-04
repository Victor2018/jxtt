package cn.tfb.msshop.ttlibrary.view;

import com.mvp.base.ui.BaseView;

import java.util.List;

import cn.tfb.msshop.ttlibrary.entity.AddressInfo;
import cn.tfb.msshop.ttlibrary.entity.MoreRankingInfo;
import cn.tfb.msshop.ttlibrary.entity.RankingInfo;

public interface ITTRankingListView extends BaseView {

    void setDataListView(RankingInfo rankingInfo, boolean isMore, boolean isLoadSuccess);

    void setMyDataListView(RankingInfo rankingInfo, boolean isMore, boolean isLoadSuccess);
}
