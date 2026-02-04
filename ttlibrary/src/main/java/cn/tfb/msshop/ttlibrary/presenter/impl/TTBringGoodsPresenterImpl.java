package cn.tfb.msshop.ttlibrary.presenter.impl;

import android.content.Context;
import android.support.v4.app.FragmentManager;
import android.text.TextUtils;

import com.mvp.base.util.DataConversionUtil;

import java.util.HashMap;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.BringGoodsVideoCollectInfo;
import cn.tfb.msshop.ttlibrary.entity.GoodsMoneyInfo;
import cn.tfb.msshop.ttlibrary.entity.MyVideoBean;
import cn.tfb.msshop.ttlibrary.entity.MyVideoReq;
import cn.tfb.msshop.ttlibrary.entity.TTTakeGoodEntity;
import cn.tfb.msshop.ttlibrary.entity.TTUserAccount;
import cn.tfb.msshop.ttlibrary.entity.TTVideoInfo;
import cn.tfb.msshop.ttlibrary.entity.VideoLibInfo;
import cn.tfb.msshop.ttlibrary.entity.VideoLibListInfo;
import cn.tfb.msshop.ttlibrary.net.listener.IMyResponseListener;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.presenter.ITTBringGoodsPresenter;
import cn.tfb.msshop.ttlibrary.presenter.ITTVideoLibPresenter;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.util.WebConfig;
import cn.tfb.msshop.ttlibrary.view.ITTBringGoodsView;
import cn.tfb.msshop.ttlibrary.view.ITTVideoLibView;

public class TTBringGoodsPresenterImpl extends MyBasePresenterImpl<ITTBringGoodsView> {

    public TTBringGoodsPresenterImpl(ITTBringGoodsView view) {
        super(view);
    }

    /**
     * @param type 1-本人主页 2-带货查询
     */

    public void getCollectList(final int type, boolean isMore) {
        updatePageNo(isMore);
        Map params = new HashMap();
        params.put("userId", TTConfig.getUserId());
        params.put("pageNo", pageNo);
        params.put("pageSize", pageSize);
        params.put("type", type);
        NetWorkRequest.getBringGoodsVideoCollect(getView().getContext(), params, isMore, new IMyResponseListener<BringGoodsVideoCollectInfo>() {

            @Override
            public void onSuccess(BringGoodsVideoCollectInfo bringGoodsVideoCollectInfo, boolean isMore) {
                PromptHelper.dismissLoadingDialog();
                if (getView() == null) return;
                getView().getCollectListSuccess(bringGoodsVideoCollectInfo, isMore);
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                revertPageNo();
                PromptHelper.dismissLoadingDialog();
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
                getView().getCollectListSuccess(null, isMore);
            }
        });
    }

    public void getChoiceList(boolean isMore) {
        updatePageNo(isMore);
        Map params = new HashMap();
        params.put("userId", TTConfig.getUserId());
        params.put("pageNo", pageNo);
        params.put("pageSize", pageSize);
        NetWorkRequest.getBringGoodsVideoChoice(getView().getContext(), params, isMore, new IMyResponseListener<BringGoodsVideoCollectInfo>() {

            @Override
            public void onSuccess(BringGoodsVideoCollectInfo bringGoodsVideoCollectInfo, boolean isMore) {
                PromptHelper.dismissLoadingDialog();
                if (getView() == null) return;
                getView().getCollectListSuccess(bringGoodsVideoCollectInfo, isMore);
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                revertPageNo();
                PromptHelper.dismissLoadingDialog();
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
                getView().getCollectListSuccess(null, isMore);
            }
        });
    }

    public void getMyVideoList(boolean isMore, boolean isLoading) {
        updatePageNo(isMore);
        Map params = new HashMap();
        params.put("userId", TTConfig.getUserId());
        params.put("pageNo", pageNo);
        params.put("pageSize", pageSize);
        params.put("type", 3);
        NetWorkRequest.getMyVideoList(getView().getContext(), params, isMore, pageNo == 1, new IMyResponseListener<MyVideoBean>() {

            @Override
            public void onSuccess(MyVideoBean myVideoBean, boolean isMore) {
                PromptHelper.dismissLoadingDialog();
                if (getView() == null) return;
                getView().getMyVideoListSuccess(myVideoBean, isMore);
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                revertPageNo();
                PromptHelper.dismissLoadingDialog();
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
                getView().getMyVideoListSuccess(null, isMore);
            }
        });
    }

    public void getGoodsData(boolean isMore, boolean isLoading, TTVideoInfo videoItem) {
        Map params = new HashMap();
        params.put("authorName", TTConfig.getUserPhone());
        params.put("userId", TTConfig.getUserId());
        params.put("loginToken", TTConfig.getUserLoginToken());
        if (videoItem != null) {
            if (videoItem.getRelResTyp() == 3) {
                params.put("resId", videoItem.getRelResId());
                params.put("skuId", -1);
            } else if (videoItem.getRelResTyp() == 2) {
                params.put("resId", videoItem.getRelProductId());
                params.put("skuId", videoItem.getRelResId());
            } else {
                params.put("resId", -1);
                params.put("skuId", -1);
            }
            params.put("videoId", videoItem.getId());
        }
        params.put("pageNo", 1);
        params.put("pageSize", pageSize);
        NetWorkRequest.getGoodsInfo(getView().getContext(), params, isMore, isLoading, new IMyResponseListener<GoodsMoneyInfo>() {

            @Override
            public void onSuccess(GoodsMoneyInfo goodsMoneyInfo, boolean isMore) {
                PromptHelper.dismissLoadingDialog();
                if (getView() == null) return;
                getView().getGoodsInfoSuccess(goodsMoneyInfo, isMore);
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                PromptHelper.dismissLoadingDialog();
                if (getView() == null) return;
                getView().getGoodsInfoSuccess(null, isMore);
            }
        });
    }

    public void goodsPublish(int videoId, int videoUserId, int carryUserId, int relResTyp, long relResId,
                             String relResShortTitle, String relResTitle, String relResUrl, String relMainPic,
                             int type) {
        Map params = new HashMap();
        params.put("videoId", videoId);
        params.put("videoUserId", videoUserId);
        params.put("carryUserId", carryUserId);
        params.put("relResTyp", type);
        params.put("relResId", relResId);
        if (relResShortTitle == null || TextUtils.isEmpty(relResShortTitle)) {
            if (relResTitle != null) {
                if (relResTitle.length() >= 10) {
                    relResShortTitle = relResTitle.substring(0, 9);
                } else {
                    relResShortTitle = relResTitle;
                }
            }
        }
        if (relResShortTitle != null && relResShortTitle.length() > 10) {
            relResShortTitle = relResShortTitle.substring(0, 9);
        }
        params.put("relResShortTitle", relResShortTitle);
        params.put("relResTitle", relResTitle);
        params.put("relResUrl", relResUrl);
        params.put("relMainPic", relMainPic);
        NetWorkRequest.goodsPublish(getView().getContext(), params, new IResponseListener() {

            @Override
            public void onSuccess(Object o) {
                PromptHelper.dismissLoadingDialog();
                if (getView() == null) return;
                getView().goodsPublishSuccess();
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                PromptHelper.dismissLoadingDialog();
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
            }
        });
    }

    public void checkBlacklist(final Context context, boolean isShow) {
        Map params = new HashMap();
        params.put("userId", TTConfig.getUserId());
        params.put("mbphn", TTConfig.getUserName());
        NetWorkRequest.checkBlacklist(context, params, isShow, new IResponseListener<TTUserAccount>() {
            @Override
            public void onSuccess(TTUserAccount entity) {
                if (entity == null) {
                    PromptHelper.showToast(context, "网络异常，请稍后再试。");
                    return;
                }
                TTConfig.userAccount = entity;
                TTConfig.setUserHomeTown(entity.getHeadlineHomeAddress());
                TTConfig.setHomeNumber(entity.getHometownNum());
//                checkData(context,fragmentManager);
                if (getView() != null) {
                    getView().getUserInfoSuccess();
                }
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                PromptHelper.showToast(context, retMsg);
            }
        });
    }


    public void isNeedMoreVideo(int videoId) {
        Map params = new HashMap();
        params.put("userId", TTConfig.getUserId());
        params.put("type", 0);//0 表示已发布的视频
        params.put("videoId", videoId);
        NetWorkRequest.isNeedMoreVideo(getView().getContext(), params, new IResponseListener<TTTakeGoodEntity>() {
            @Override
            public void onSuccess(TTTakeGoodEntity entity) {
                if (getView() == null) return;
                getView().checkProductPermissionSuccess(entity);
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                if (getView() == null) return;
                getView().toast(retMsg);
            }
        });
    }

}
