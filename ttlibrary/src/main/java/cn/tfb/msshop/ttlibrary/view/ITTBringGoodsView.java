package cn.tfb.msshop.ttlibrary.view;

import com.mvp.base.ui.BaseView;

import cn.tfb.msshop.ttlibrary.entity.BringGoodsVideoCollectInfo;
import cn.tfb.msshop.ttlibrary.entity.GoodsMoneyInfo;
import cn.tfb.msshop.ttlibrary.entity.MyVideoBean;
import cn.tfb.msshop.ttlibrary.entity.MyVideoReq;
import cn.tfb.msshop.ttlibrary.entity.TTTakeGoodEntity;
import cn.tfb.msshop.ttlibrary.entity.VideoLibListInfo;

public interface ITTBringGoodsView extends BaseView {

    void getCollectListSuccess(BringGoodsVideoCollectInfo bringGoodsVideoCollectInfo, boolean isMore);

//    void getChoiceListSuccess(BringGoodsVideoCollectInfo bringGoodsVideoCollectInfo, boolean isMore);

    void getMyVideoListSuccess(MyVideoBean myVideoBean, boolean isMore);

    void goodsPublishSuccess();

    void getGoodsInfoSuccess(GoodsMoneyInfo goodsMoneyInfo,boolean isMore);

    void getUserInfoSuccess();

    void checkProductPermissionSuccess(TTTakeGoodEntity entity);
}
