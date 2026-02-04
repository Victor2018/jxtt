package cn.tfb.msshop.ttlibrary.presenter.impl;

import com.mvp.base.util.DataConversionUtil;
import com.tencent.cos.xml.utils.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cn.tfb.msshop.ttlibrary.TTConfig;
import cn.tfb.msshop.ttlibrary.entity.TTUserAccount;
import cn.tfb.msshop.ttlibrary.entity.TopicInfo;
import cn.tfb.msshop.ttlibrary.net.listener.IMyResponseListener;
import cn.tfb.msshop.ttlibrary.net.listener.IResponseListener;
import cn.tfb.msshop.ttlibrary.net.netWork.NetWorkRequest;
import cn.tfb.msshop.ttlibrary.presenter.ITTTopicPresenter;
import cn.tfb.msshop.ttlibrary.util.PromptHelper;
import cn.tfb.msshop.ttlibrary.view.ITTTopicView;

public class TTTopicPresenterImpl extends MyBasePresenterImpl<ITTTopicView> implements ITTTopicPresenter {

    public TTTopicPresenterImpl(ITTTopicView view) {
        super(view);
    }

    @Override
    public void onResume() {

    }


    @Override
    public void searchTopicList(final boolean isMore, String topicName) {
        updatePageNo(isMore);
        Map params = new HashMap();
        params.put("pageNo", pageNo);
        params.put("pageSize", pageSize);
        if (null != topicName && !StringUtils.isEmpty(topicName)) {
            params.put("topicName", topicName);
        }
        NetWorkRequest.searchTopicList(getView().getContext(), params, isMore, new IMyResponseListener<List<TopicInfo>>() {

            @Override
            public void onSuccess(List<TopicInfo> s, boolean isMore) {
                if (getView() == null) return;
                getView().setSearchTopicListView(s, isMore, true);
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                PromptHelper.showToast(getView().getContext(), retMsg);
                getView().setSearchTopicListView(null, isMore, false);
            }

        });
    }

    @Override
    public void getTopicList(boolean isMore, Integer topicId) {
        updatePageNo(isMore);
        Map params = new HashMap();
        params.put("pageNo", pageNo);
        params.put("pageSize", pageSize);
        params.put("topicId", topicId);
        NetWorkRequest.topicList(getView().getContext(), params, isMore, new IMyResponseListener<TopicInfo>() {

            @Override
            public void onSuccess(TopicInfo topicInfo, boolean isMore) {
                if (getView() == null) return;
                getView().setTopicListView(topicInfo, isMore);
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
            }

        });
    }

    @Override
    public void getTopicAllList(boolean isMore) {
        updatePageNo(isMore);
        Map params = new HashMap();
        params.put("pageNoTo", pageNo);
        params.put("pageSizeTo", pageSize);

        params.put("pageNo", 1);
        params.put("pageSize", 6);
        NetWorkRequest.topicAllList(getView().getContext(), params, isMore, new IMyResponseListener<List<TopicInfo>>() {

            @Override
            public void onSuccess(List<TopicInfo> topicInfos, boolean isMore) {
                if (getView() == null) return;
                getView().setTopicAllListView(topicInfos, isMore);
            }

            @Override
            public void onFail(String retMsg, String retCode, boolean isMore) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
                getView().setTopicAllListView(null, isMore);
            }
        });
    }

    @Override
    public void checkBlacklist() {
        Map params = new HashMap();
        params.put("userId", TTConfig.getUserId());
        params.put("mbphn", TTConfig.getUserName());
        NetWorkRequest.checkBlacklist(getView().getContext(), params, false, new IResponseListener<TTUserAccount>() {

            @Override
            public void onSuccess(TTUserAccount entity) {
                if (getView() == null) return;
                getView().checkBlacklistSuccess(entity);
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
                getView().checkBlacklistFail();
            }
        });
    }

    @Override
    public void addTopic(String topicName) {
        Map params = new HashMap();
        params.put("topicName", topicName);
        params.put("userName", DataConversionUtil.valueOfString(TTConfig.getUserName()));
        params.put("userId", DataConversionUtil.valueOfString(TTConfig.getUserId()));
        NetWorkRequest.addTopic(getView().getContext(), params, new IResponseListener<Integer>() {

            @Override
            public void onSuccess(Integer topicId) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), "添加成功!");
                getView().addTopicView(topicId);
            }

            @Override
            public void onFail(String retMsg, String retCode) {
                if (getView() == null) return;
                PromptHelper.showToast(getView().getContext(), retMsg);
            }
        });
    }
}
