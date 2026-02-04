package cn.tfb.msshop.ttlibrary.presenter;

import com.mvp.base.presenter.BasePresenter;

/**
 * <p>desc</p>
 *
 * @author chenqingguang
 * @version 1.0 (2018/11/26)
 */
public interface ITTPublishPresenter extends BasePresenter {

    void checkBlacklist();
    void createSignature();

    void saveVideo(int id);

    void loadVideo();

    void clearData();

    void addTopic(String topicName);

    void pushLevelGuide();
}
