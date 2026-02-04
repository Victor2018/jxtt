package cn.tfb.msshop.ttlibrary.presenter;

import com.mvp.base.presenter.BasePresenter;

public interface ITTBringGoodsPresenter extends BasePresenter {

    void getCollectList(final int type, boolean isMore);

    void getMyVideoList(boolean isMore, boolean isLoading);

    void getGoodsData(boolean isMore, boolean isLoading);

    void goodsPublish(int videoId, int videoUserId, int carryUserId, int relResTyp,
                      long relResId, String relResShortTitle, String relResTitle,
                      String relResUrl, String relMainPic, int type);
}
