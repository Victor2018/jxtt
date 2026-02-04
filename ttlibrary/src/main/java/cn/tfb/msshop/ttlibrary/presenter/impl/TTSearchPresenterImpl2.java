package cn.tfb.msshop.ttlibrary.presenter.impl;

import android.content.res.AssetFileDescriptor;
import android.text.TextUtils;

import org.greenrobot.eventbus.EventBus;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.ProductInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchHotInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchShopOpenInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchUserResultInfo;
import cn.tfb.msshop.ttlibrary.net.entity.ListEntity;
import cn.tfb.msshop.ttlibrary.net.listener.IMyResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.ui.SearchResultActivity;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.view.ITTSearchView2;

public class TTSearchPresenterImpl2 extends MyBasePresenterImpl<ITTSearchView2> {

    public static final int allType = 1;//综合
    public static final int userType = 2;//用户
    public static final int videoType = 3;//视频
    public static final int shopType = 4;//店铺
    public static final int searchGoods = 5;//商品
    public static final int searchTopic = 6;//話題
    public static final int shopOpenType = 7;//店铺（通过营业类型）
    public static final int voiceType = 1;//语音转内容搜索
    public static final int contentType = 0;//内容搜索

    public static final int SEARCH_TYPE = 100;

    public TTSearchPresenterImpl2(ITTSearchView2 view) {
        super(view);
    }

    public void getSearchAllList2(boolean isMore, int queryMode) {
        Map params = new HashMap();
        params.put("loginToken", TTConfig.getUserLoginToken());
        params.put("userId", TTConfig.getUserId());
        params.put("queryMode", queryMode);//1:广场，2:家乡头条
        NetWorkRequest.searchList2(getView().getContext(), params, isMore, new IMyResponseListener<SearchInfo>() {

            @Override
            public void onSuccess(SearchInfo searchInfos, boolean isMore) {
                if (getView() == null) return;
                getView().getSearchSuccess(searchInfos, isMore);
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                PromptHelper.dismissLoadingDialog();
                revertPageNo();
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
                getView().getSearchSuccess(null, isMore);
            }
        });
    }

    public void getSearchReulstList(boolean isMore, boolean isLoading, int queryType, final String content, final int voiceFlg, int queryMode) {
        updatePageNo(isMore);
        Map params = new HashMap();
        params.put("queryType", queryType);//1：综合，2：用户，3：视频，4:店铺,不可为空
        params.put("pageNo", pageNo);
        params.put("pageSize", pageSize);
//        if (!TextUtils.isEmpty(content) && !content.equals(SearchResultActivity.SEARCH_VIDEO_MORE)) {
        params.put("content", content);
//        }
        params.put("userId", TTConfig.getUserId());
        params.put("loginToken", TTConfig.getUserLoginToken());
        params.put("voiceFlg", voiceFlg <= -1 ? 0 : voiceFlg);//是否是语音输入,1:语音转文字输入，0:非语音转文字（如手写，打字）
        params.put("queryMode", queryMode);//请求模式:1:广场，2:家乡头条
        NetWorkRequest.searchReulstList2(getView().getContext(), params, isMore, isLoading, new IMyResponseListener<SearchInfo>() {

            @Override
            public void onSuccess(SearchInfo searchHotInfos, boolean isMore) {
                if (getView() == null) return;
//                if (voiceFlg == voiceType) {
//                    EventBus.getDefault().post(new CommentEvent(SEARCH_TYPE, content));
//                }
                getView().getSearchReulstSuccess(searchHotInfos, isMore, content);
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                PromptHelper.dismissLoadingDialog();
                if (getView() == null) return;
//                if (voiceFlg == voiceType) {
//                    EventBus.getDefault().post(new CommentEvent(SEARCH_TYPE, content));
//                }
                PromptHelper.showToast(getView().getContext(), retMsg);
                getView().getSearchReulstSuccess(null, isMore, content);
            }
        });
    }

    public void getSearchHotList(boolean isMore, int category) {
        Map params = new HashMap();
        params.put("pageNo", 1);
        params.put("pageSize", 8);
        params.put("category", category);
        NetWorkRequest.searchHotList(getView().getContext(), params, isMore, new IMyResponseListener<ListEntity<SearchHotInfo>>() {

            @Override
            public void onSuccess(ListEntity<SearchHotInfo> searchHotInfos, boolean isMore) {
                if (getView() == null) return;
                getView().getSearchHotSuccess(searchHotInfos, isMore);
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                PromptHelper.dismissLoadingDialog();
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
                getView().getSearchHotSuccess(null, isMore);
            }
        });
    }

    public void findUserInSquare(String userId) {
        Map params = new HashMap();
        params.put("userId", userId);
        NetWorkRequest.findUserInSquare(getView().getContext(), params, new IMyResponseListener<List<SearchUserResultInfo>>() {

            @Override
            public void onSuccess(List<SearchUserResultInfo> userResultInfo, boolean isMore) {
                if (getView() == null) return;
                getView().getFindUserInSquareSuccess(userResultInfo);
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                PromptHelper.dismissLoadingDialog();
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
                getView().getFindUserInSquareSuccess(null);
            }
        });
    }

    public void getHotProductList(boolean isMore, boolean isMoreProduct) {
        updatePageNo(isMore);
        Map map = new HashMap();
        map.put("userId", TTConfig.getUserId());
        map.put("pageNo", pageNo);
        map.put("pageSize", isMoreProduct ? pageSize : 3);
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
                getView().getProductListSuccess(null, isMore);
            }
        });
    }

    public void matchShopBusinessTypeDesc(boolean isMore, String content, int voiceFlg) {
        Map params = new HashMap();
        params.put("content", content);
        params.put("voiceFlg", voiceFlg);//是否是语音输入,1:语音转文字输入，0:非语音转文字（如手写，打字）
        NetWorkRequest.matchShopBusinessTypeDesc(getView().getContext(), params, isMore, new IMyResponseListener<SearchShopOpenInfo>() {

            @Override
            public void onSuccess(SearchShopOpenInfo searchShopOpenInfo, boolean isMore) {
                if (getView() == null) return;
                getView().getShopTypeDescSuccess(searchShopOpenInfo, isMore);
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                PromptHelper.dismissLoadingDialog();
                revertPageNo();
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
                getView().getShopTypeDescSuccess(null, isMore);
            }
        });
    }
}
