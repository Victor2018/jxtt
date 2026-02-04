package cn.tfb.msshop.ttlibrary.presenter;

import com.mvp.base.presenter.BasePresenter;

public interface ITTTopicPresenter extends BasePresenter {

    void searchTopicList(boolean isMore,String topicName);

    void getTopicList(boolean isMore,Integer topicId);

    void getTopicAllList(boolean isMore);

    void checkBlacklist();

    void addTopic(String topicName);
}
