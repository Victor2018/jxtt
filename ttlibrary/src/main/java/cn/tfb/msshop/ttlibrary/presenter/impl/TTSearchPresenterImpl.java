package cn.tfb.msshop.ttlibrary.presenter.impl;

import java.util.HashMap;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.SearchHotInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchInfo;
import cn.tfb.msshop.ttlibrary.entity.SearchReusltInfo;
import cn.tfb.msshop.ttlibrary.net.entity.ListEntity;
import cn.tfb.msshop.ttlibrary.net.listener.IMyResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.presenter.ITTSearchPresenter;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.view.ITTSearchView;

public class TTSearchPresenterImpl extends MyBasePresenterImpl<ITTSearchView> implements ITTSearchPresenter {

    public TTSearchPresenterImpl(ITTSearchView view) {
        super(view);
    }

    @Override
    public void getSearchAllList(boolean isMore) {
        updatePageNo(isMore);
        Map params = new HashMap();
        params.put("pageNo", 1);
        params.put("pageSize", 2);
        params.put("pageNoTo", 1);
        params.put("pageSizeTo", 3);
        params.put("pageNoThree", pageNo);
        params.put("pageSizeThree", pageSize);
        params.put("userId", TTConfig.getUserId());
        NetWorkRequest.searchList(getView().getContext(), params, isMore, new IMyResponseListener<SearchInfo>() {

            @Override
            public void onSuccess(SearchInfo searchInfos, boolean isMore) {
                if (getView() == null) return;
                getView().getSearchSuccess(searchInfos, isMore);
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                PromptHelper.dismissLoadingDialog();
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
                getView().getSearchSuccess(null, isMore);
            }
        });
    }

    @Override
    public void getSearchHotList(boolean isMore) {
        Map params = new HashMap();
        params.put("pageNo", 1);
        params.put("pageSize", 8);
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

    public static final int allType = 1;
    public static final int userType = 2;
    public static final int videoType = 3;
    public static final int searchType = 4;
    public static final int searchTopic = 5;

    @Override
    public void getSearchReulstList(boolean isMore, final String content, int type) {
        updatePageNo(isMore);
        Map params = new HashMap();
        //默認全部
        if (type == allType) {
            params.put("pageNo", 1);//用户页码
            params.put("pageSize", 2);//用户每页显示条数
            params.put("pageNoTo", 1);//話題页码
            params.put("pageSizeTo",  2);//話題每页显示条数
            params.put("pageNoThree", pageNo);//视频页码
            params.put("pageSizeThree", pageSize);//视频每页显示条数
        } else if (type == userType) { //用戶
            params.put("pageNo", pageNo);//用户页码
            params.put("pageSize", pageSize);//用户每页显示条数
        } else if (type == videoType) {//視頻
            params.put("pageNoThree", pageNo);//视频页码
            params.put("pageSizeThree", pageSize);//视频每页显示条数
        } else if (type == searchType) {//搜索联动
            params.put("pageNo", 1);//用户页码
            params.put("pageSize", 12);//用户每页显示条数
            params.put("pageNoThree", 1);//视频页码
            params.put("pageSizeThree", 12);//视频每页显示条数
        } else if (type == searchTopic) {
            params.put("pageNoTo", pageNo);//話題页码
            params.put("pageSizeTo",  pageSize);//話題每页显示条数
        }
        params.put("content", content);//输入搜索内容
        params.put("userId", TTConfig.getUserId());
        NetWorkRequest.searchReulstList(getView().getContext(), params, isMore, new IMyResponseListener<SearchReusltInfo>() {

            @Override
            public void onSuccess(SearchReusltInfo searchHotInfos, boolean isMore) {
                if (getView() == null) return;
                getView().getSearchReulstSuccess(searchHotInfos, isMore, content);
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                PromptHelper.dismissLoadingDialog();
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
                getView().getSearchReulstSuccess(null, isMore, content);
            }
        });
    }
}
