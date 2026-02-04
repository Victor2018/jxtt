package cn.tfb.msshop.ttlibrary.view;

import com.mvp.base.ui.BaseView;

import java.util.List;

import cn.tfb.msshop.ttlibrary.entity.MusicEntity;
import cn.tfb.msshop.ttlibrary.entity.MusicRootEntity;

public interface IBGMNewListView extends BaseView {

    void getMusicListView(List<MusicEntity> list, boolean isMore);

    void getMusicReulstListView(List<MusicEntity> list, boolean isMore);

    void getBgmRootListView(MusicRootEntity musicRootEntity);

    void getMusicFavorites(MusicEntity musicEntity, int position, String opType,int searchType);

}
