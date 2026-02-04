package cn.tfb.msshop.ttlibrary.view;

import com.mvp.base.ui.BaseView;

import java.util.List;

import cn.tfb.msshop.ttlibrary.entity.AddressInfo;
import cn.tfb.msshop.ttlibrary.entity.TTUserAccount;
import cn.tfb.msshop.ttlibrary.entity.TopicInfo;
import cn.tfb.msshop.ttlibrary.entity.TopicItemInfo;

public interface ITTTopicView extends BaseView {

    void setSearchTopicListView(List<TopicInfo> topicInfos,boolean isMore,boolean isLoadSuccess);

    void setTopicAllListView(List<TopicInfo> topicInfos, boolean isMore);

    void setTopicListView(TopicInfo topicInfo, boolean isMore);

    void addTopicView(Integer topicId);

    void checkBlacklistSuccess(TTUserAccount entity);

    void checkBlacklistFail();
}
